package com.example.data.repository

import com.example.data.curriculum.CurriculumRegistry
import com.example.data.curriculum.pyQuestAchievements
import com.example.data.curriculum.pyQuestDailyQuests
import com.example.data.curriculum.pyQuestPlayChallenges
import com.example.data.local.AchievementEntity
import com.example.data.local.AssessmentHistoryEntity
import com.example.data.local.DailyQuestStateEntity
import com.example.data.local.GameProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.PracticeAnswerEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.PyQuestDao
import com.example.data.local.StreakDayEntity
import com.example.data.local.UserSettings
import com.example.data.local.XpLedgerEntity
import com.example.data.model.DailyQuestDef
import com.example.data.model.DailyQuestType
import com.example.data.model.NavTab
import com.example.data.model.PlayGameMode
import com.example.data.model.calculateLevelInfo
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AssessmentSubmitResult(
    val passed: Boolean,
    val score: Int,
    val total: Int,
    val xpAwarded: Int,
    val newlyUnlockedLessonTitle: String?,
    val leveledUp: Boolean,
    val newAchievements: List<String>,
)

class PyQuestRepository(
    private val dao: PyQuestDao,
    private val prefs: PreferencesManager,
) {
    val profileFlow: Flow<PlayerProfileEntity?> = dao.observeProfile()
    val lessonProgressFlow: Flow<List<LessonProgressEntity>> = dao.observeLessonProgress()
    val practiceAnswersFlow: Flow<List<PracticeAnswerEntity>> = dao.observePracticeAnswers()
    val assessmentHistoryFlow: Flow<List<AssessmentHistoryEntity>> = dao.observeAssessmentHistory()
    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val gameProgressFlow: Flow<List<GameProgressEntity>> = dao.observeGameProgress()
    val streakDaysFlow: Flow<List<StreakDayEntity>> = dao.observeStreakDays()
    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
    val lastActiveTabFlow: Flow<NavTab> = prefs.lastActiveTabFlow

    fun todayIso(): String = formatDate(Date())

    fun todayQuestDef(): DailyQuestDef {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return pyQuestDailyQuests[dayOfYear % pyQuestDailyQuests.size]
    }

    fun observeTodayQuest(): Flow<DailyQuestStateEntity?> = dao.observeDailyQuest(todayIso())

    suspend fun completeOnboarding(nickname: String, avatarId: String) {
        val cleanName = nickname.trim().ifBlank { "Coder" }
        val profile = PlayerProfileEntity(
            id = 1,
            nickname = cleanName,
            avatarId = avatarId,
            onboardingCompleted = true,
            totalXp = 0,
            currentStreak = 0,
            longestStreak = 0,
            lastActiveDate = "",
        )
        dao.saveProfile(profile)
        // Ensure first lesson is unlocked initially
        val firstId = CurriculumRegistry.firstLessonId
        val firstLesson = CurriculumRegistry.getLesson(firstId)
        if (firstLesson != null) {
            dao.upsertLessonProgress(
                LessonProgressEntity(
                    lessonId = firstId,
                    chapterId = firstLesson.chapterId,
                    isUnlocked = true,
                ),
            )
        }
        // Initialize today's daily quest
        ensureTodayQuest()
    }

    suspend fun updateProfile(nickname: String, avatarId: String) {
        val current = dao.getProfile() ?: return
        val cleanName = nickname.trim().ifBlank { current.nickname }
        dao.saveProfile(current.copy(nickname = cleanName, avatarId = avatarId))
    }

    suspend fun recordPracticeAnswer(
        lessonId: String,
        exerciseId: String,
        isCorrect: Boolean,
    ): Int {
        // Track accuracy
        val profile = dao.getProfile()
        if (profile != null) {
            dao.saveProfile(
                profile.copy(
                    totalAnswers = profile.totalAnswers + 1,
                    correctAnswers = profile.correctAnswers + if (isCorrect) 1 else 0,
                ),
            )
        }
        // Save answer state
        val existing = dao.getPracticeAnswer(exerciseId)
        var xpAwarded = 0
        val alreadyXpAwarded = existing?.xpAwarded == true
        if (isCorrect && !alreadyXpAwarded) {
            xpAwarded = awardUniqueXp(
                rewardKey = "practice_$exerciseId",
                amount = 5,
                source = "practice",
            )
        }
        dao.upsertPracticeAnswer(
            PracticeAnswerEntity(
                exerciseId = exerciseId,
                lessonId = lessonId,
                isCorrect = isCorrect || (existing?.isCorrect == true),
                xpAwarded = alreadyXpAwarded || xpAwarded > 0,
            ),
        )
        recordDailyActivity(xpAwarded)
        advanceDailyQuest(DailyQuestType.ANSWER_QUESTIONS, 1)
        if (xpAwarded > 0) {
            advanceDailyQuest(DailyQuestType.EARN_XP, xpAwarded)
        }
        return xpAwarded
    }

    suspend fun markPracticeSessionFinished(lessonId: String, correctCount: Int) {
        val lesson = CurriculumRegistry.getLesson(lessonId) ?: return
        val existing = dao.getLessonProgress(lessonId)
        dao.upsertLessonProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                chapterId = lesson.chapterId,
                isUnlocked = existing?.isUnlocked ?: (lessonId == CurriculumRegistry.firstLessonId),
                isUnlockedBySkip = existing?.isUnlockedBySkip ?: false,
                isCompleted = existing?.isCompleted ?: false,
                practiceCompleted = true, // Note: does NOT unlock next lesson!
                practiceBestScore = maxOf(existing?.practiceBestScore ?: 0, correctCount),
                bestAssessmentScore = existing?.bestAssessmentScore ?: 0,
                completedAt = existing?.completedAt,
            ),
        )
        evaluateAchievements()
    }

    suspend fun submitAssessment(
        lessonId: String,
        score: Int,
        totalQuestions: Int,
        isSkipAhead: Boolean,
    ): AssessmentSubmitResult {
        val passThreshold = Math.ceil(totalQuestions * 0.8).toInt().coerceAtLeast(1)
        val passed = score >= passThreshold

        val beforeProfile = dao.getProfile()
        val beforeLevel = calculateLevelInfo(beforeProfile?.totalXp ?: 0).level

        // Update accuracy
        if (beforeProfile != null) {
            dao.saveProfile(
                beforeProfile.copy(
                    totalAnswers = beforeProfile.totalAnswers + totalQuestions,
                    correctAnswers = beforeProfile.correctAnswers + score,
                ),
            )
        }

        dao.insertAssessmentHistory(
            AssessmentHistoryEntity(
                lessonId = lessonId,
                isSkipAhead = isSkipAhead,
                score = score,
                totalQuestions = totalQuestions,
                passed = passed,
            ),
        )

        var xpAwarded = 0
        var unlockedTitle: String? = null
        val targetLesson = CurriculumRegistry.getLesson(lessonId)

        if (passed && targetLesson != null) {
            if (isSkipAhead) {
                // Skip-ahead rules: unlock target lesson ONLY; do NOT mark completed, do NOT award XP.
                val existing = dao.getLessonProgress(lessonId)
                dao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = lessonId,
                        chapterId = targetLesson.chapterId,
                        isUnlocked = true,
                        isUnlockedBySkip = existing?.isCompleted != true,
                        isCompleted = existing?.isCompleted ?: false,
                        practiceCompleted = existing?.practiceCompleted ?: false,
                        practiceBestScore = existing?.practiceBestScore ?: 0,
                        bestAssessmentScore = existing?.bestAssessmentScore ?: 0,
                        completedAt = existing?.completedAt,
                    ),
                )
                unlockedTitle = targetLesson.title
            } else {
                // Normal lesson completion: award 25 XP once, mark completed, unlock next lesson!
                xpAwarded = awardUniqueXp(
                    rewardKey = "lesson_complete_$lessonId",
                    amount = 25,
                    source = "lesson",
                )
                val existing = dao.getLessonProgress(lessonId)
                dao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = lessonId,
                        chapterId = targetLesson.chapterId,
                        isUnlocked = true,
                        isUnlockedBySkip = false,
                        isCompleted = true,
                        practiceCompleted = existing?.practiceCompleted ?: false,
                        practiceBestScore = existing?.practiceBestScore ?: 0,
                        bestAssessmentScore = maxOf(existing?.bestAssessmentScore ?: 0, score),
                        completedAt = existing?.completedAt ?: System.currentTimeMillis(),
                    ),
                )
                val nextLesson = CurriculumRegistry.getNextLesson(lessonId)
                if (nextLesson != null) {
                    val nextExisting = dao.getLessonProgress(nextLesson.id)
                    dao.upsertLessonProgress(
                        LessonProgressEntity(
                            lessonId = nextLesson.id,
                            chapterId = nextLesson.chapterId,
                            isUnlocked = true,
                            isUnlockedBySkip = nextExisting?.isUnlockedBySkip ?: false,
                            isCompleted = nextExisting?.isCompleted ?: false,
                            practiceCompleted = nextExisting?.practiceCompleted ?: false,
                            practiceBestScore = nextExisting?.practiceBestScore ?: 0,
                            bestAssessmentScore = nextExisting?.bestAssessmentScore ?: 0,
                            completedAt = nextExisting?.completedAt,
                        ),
                    )
                    unlockedTitle = nextLesson.title
                }
                advanceDailyQuest(DailyQuestType.COMPLETE_LESSON, 1)
                if (xpAwarded > 0) {
                    advanceDailyQuest(DailyQuestType.EARN_XP, xpAwarded)
                }
            }
        }

        advanceDailyQuest(DailyQuestType.ANSWER_QUESTIONS, totalQuestions)
        recordDailyActivity(xpAwarded)
        val newAchievements = evaluateAchievements()
        val afterProfile = dao.getProfile()
        val afterLevel = calculateLevelInfo(afterProfile?.totalXp ?: 0).level

        return AssessmentSubmitResult(
            passed = passed,
            score = score,
            total = totalQuestions,
            xpAwarded = xpAwarded,
            newlyUnlockedLessonTitle = unlockedTitle,
            leveledUp = afterLevel > beforeLevel,
            newAchievements = newAchievements,
        )
    }

    suspend fun completePlayChallenge(
        challengeId: String,
        mode: PlayGameMode,
        isCorrect: Boolean,
        xpReward: Int,
    ): Pair<Int, List<String>> {
        val profile = dao.getProfile()
        if (profile != null) {
            dao.saveProfile(
                profile.copy(
                    totalAnswers = profile.totalAnswers + 1,
                    correctAnswers = profile.correctAnswers + if (isCorrect) 1 else 0,
                ),
            )
        }
        var earnedXp = 0
        if (isCorrect) {
            val existing = dao.getGameProgress(challengeId)
            dao.upsertGameProgress(
                GameProgressEntity(
                    challengeId = challengeId,
                    modeId = mode.id,
                    completed = true,
                    bestScore = maxOf(existing?.bestScore ?: 0, 1),
                    completedAt = existing?.completedAt ?: System.currentTimeMillis(),
                ),
            )
            earnedXp = awardUniqueXp(
                rewardKey = "game_$challengeId",
                amount = xpReward,
                source = "game",
            )
            if (mode == PlayGameMode.DEBUG) {
                advanceDailyQuest(DailyQuestType.COMPLETE_DEBUG, 1)
            }
            if (earnedXp > 0) {
                advanceDailyQuest(DailyQuestType.EARN_XP, earnedXp)
            }
        }
        advanceDailyQuest(DailyQuestType.ANSWER_QUESTIONS, 1)
        recordDailyActivity(earnedXp)
        val unlockedAch = evaluateAchievements()
        return earnedXp to unlockedAch
    }

    private suspend fun awardUniqueXp(rewardKey: String, amount: Int, source: String): Int {
        if (amount <= 0) return 0
        val inserted = dao.insertXpLedger(
            XpLedgerEntity(
                rewardKey = rewardKey,
                amount = amount,
                source = source,
            ),
        )
        if (inserted == -1L) return 0 // Already awarded! Prevent duplicate XP.
        val total = dao.sumLedgerXp()
        val profile = dao.getProfile()
        if (profile != null) {
            dao.saveProfile(profile.copy(totalXp = total))
        }
        return amount
    }

    private suspend fun recordDailyActivity(xpGain: Int) {
        val today = todayIso()
        val existingDay = dao.getStreakDay(today)
        dao.upsertStreakDay(
            StreakDayEntity(
                dateIso = today,
                xpEarned = (existingDay?.xpEarned ?: 0) + xpGain,
                activitiesCount = (existingDay?.activitiesCount ?: 0) + 1,
            ),
        )
        val profile = dao.getProfile() ?: return
        val last = profile.lastActiveDate
        val newStreak = when {
            last == today -> profile.currentStreak.coerceAtLeast(1)
            last == yesterdayIso() -> profile.currentStreak + 1
            else -> 1
        }
        dao.saveProfile(
            profile.copy(
                currentStreak = newStreak,
                longestStreak = maxOf(profile.longestStreak, newStreak),
                lastActiveDate = today,
            ),
        )
    }

    private suspend fun ensureTodayQuest(): DailyQuestStateEntity {
        val today = todayIso()
        val existing = dao.getDailyQuest(today)
        if (existing != null) return existing
        val def = todayQuestDef()
        val created = DailyQuestStateEntity(dateIso = today, questId = def.id, progress = 0, completed = false)
        dao.upsertDailyQuest(created)
        return created
    }

    private suspend fun advanceDailyQuest(type: DailyQuestType, delta: Int) {
        if (delta <= 0) return
        val def = todayQuestDef()
        if (def.type != type) return
        val current = ensureTodayQuest()
        if (current.completed) return
        val nextProgress = (current.progress + delta).coerceAtMost(def.targetCount)
        val done = nextProgress >= def.targetCount
        dao.upsertDailyQuest(current.copy(progress = nextProgress, completed = done))
        if (done) {
            awardUniqueXp(
                rewardKey = "daily_${todayIso()}_${def.id}",
                amount = def.xpReward,
                source = "daily_quest",
            )
        }
    }

    private suspend fun evaluateAchievements(): List<String> {
        val profile = dao.getProfile() ?: return emptyList()
        val unlockedNow = mutableListOf<String>()
        val completedLessons = mutableSetOf<String>()
        CurriculumRegistry.allLessons.forEach { lesson ->
            if (dao.getLessonProgress(lesson.id)?.isCompleted == true) {
                completedLessons.add(lesson.id)
            }
        }
        val completedCount = completedLessons.size
        val debugCompletedCount = pyQuestPlayChallenges
            .filter { it.mode == PlayGameMode.DEBUG }
            .count { dao.getGameProgress(it.id)?.completed == true }
        val flaskCompleted = CurriculumRegistry.getChapter(15)?.lessons?.any { it.id in completedLessons } == true

        val checks = mapOf(
            "first_steps" to (completedCount >= 1),
            "python_explorer" to (completedCount >= 5),
            "debugging_rookie" to (debugCompletedCount >= 1),
            "bug_hunter" to (debugCompletedCount >= 3),
            "streak_master" to (profile.currentStreak >= 3),
            "python_intermediate" to (completedCount >= 15),
            "python_advanced" to (completedCount >= 25),
            "flask_explorer" to flaskCompleted,
            "python_master" to (completedCount >= CurriculumRegistry.allLessons.size),
        )

        for (def in pyQuestAchievements) {
            if (checks[def.id] == true) {
                val inserted = dao.insertAchievement(
                    AchievementEntity(achievementId = def.id, unlockedAt = System.currentTimeMillis()),
                )
                if (inserted != -1L) {
                    awardUniqueXp("ach_${def.id}", def.xpReward, "achievement")
                    unlockedNow.add(def.name)
                }
            }
        }
        return unlockedNow
    }

    suspend fun setSoundEffects(enabled: Boolean) = prefs.setSoundEffects(enabled)
    suspend fun setBackgroundMusic(enabled: Boolean) = prefs.setBackgroundMusic(enabled)
    suspend fun setNotifications(enabled: Boolean) = prefs.setNotifications(enabled)
    suspend fun setDailyReminders(enabled: Boolean) = prefs.setDailyReminders(enabled)
    suspend fun setLastActiveTab(tab: NavTab) = prefs.setLastActiveTab(tab)

    suspend fun resetAllData() {
        dao.clearProfile()
        dao.clearLessonProgress()
        dao.clearPracticeAnswers()
        dao.clearAssessmentHistory()
        dao.clearAchievements()
        dao.clearGameProgress()
        dao.clearStreakDays()
        dao.clearDailyQuest()
        dao.clearXpLedger()
        prefs.resetPreferences()
    }

    private fun yesterdayIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatDate(cal.time)
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
}

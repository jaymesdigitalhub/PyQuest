package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PyQuestDao {
    // Player Profile
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfile(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: PlayerProfileEntity)

    // Lesson Progress
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    // Practice Answers
    @Query("SELECT * FROM practice_answers")
    fun observePracticeAnswers(): Flow<List<PracticeAnswerEntity>>

    @Query("SELECT * FROM practice_answers WHERE exerciseId = :exerciseId")
    suspend fun getPracticeAnswer(exerciseId: String): PracticeAnswerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPracticeAnswer(answer: PracticeAnswerEntity)

    // Assessment History
    @Query("SELECT * FROM assessment_history ORDER BY attemptedAt DESC")
    fun observeAssessmentHistory(): Flow<List<AssessmentHistoryEntity>>

    @Insert
    suspend fun insertAssessmentHistory(entry: AssessmentHistoryEntity)

    // Achievements
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE achievementId = :id")
    suspend fun getAchievement(id: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(entity: AchievementEntity): Long

    // Game Progress
    @Query("SELECT * FROM game_progress")
    fun observeGameProgress(): Flow<List<GameProgressEntity>>

    @Query("SELECT * FROM game_progress WHERE challengeId = :id")
    suspend fun getGameProgress(id: String): GameProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameProgress(entity: GameProgressEntity)

    // Streak Days
    @Query("SELECT * FROM streak_days ORDER BY dateIso DESC LIMIT 30")
    fun observeStreakDays(): Flow<List<StreakDayEntity>>

    @Query("SELECT * FROM streak_days WHERE dateIso = :dateIso")
    suspend fun getStreakDay(dateIso: String): StreakDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakDay(day: StreakDayEntity)

    // Daily Quest
    @Query("SELECT * FROM daily_quest_state WHERE dateIso = :dateIso")
    fun observeDailyQuest(dateIso: String): Flow<DailyQuestStateEntity?>

    @Query("SELECT * FROM daily_quest_state WHERE dateIso = :dateIso")
    suspend fun getDailyQuest(dateIso: String): DailyQuestStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyQuest(state: DailyQuestStateEntity)

    // XP Ledger (prevents duplicate rewards strictly by unique rewardKey)
    @Query("SELECT * FROM xp_ledger WHERE rewardKey = :key")
    suspend fun getXpLedgerEntry(key: String): XpLedgerEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertXpLedger(entry: XpLedgerEntity): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM xp_ledger")
    suspend fun sumLedgerXp(): Int

    // Reset all local data
    @Query("DELETE FROM player_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM practice_answers")
    suspend fun clearPracticeAnswers()

    @Query("DELETE FROM assessment_history")
    suspend fun clearAssessmentHistory()

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    @Query("DELETE FROM game_progress")
    suspend fun clearGameProgress()

    @Query("DELETE FROM streak_days")
    suspend fun clearStreakDays()

    @Query("DELETE FROM daily_quest_state")
    suspend fun clearDailyQuest()

    @Query("DELETE FROM xp_ledger")
    suspend fun clearXpLedger()
}

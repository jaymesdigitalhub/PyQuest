package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SoundManager
import com.example.data.curriculum.CurriculumRegistry
import com.example.data.local.AchievementEntity
import com.example.data.local.DailyQuestStateEntity
import com.example.data.local.GameProgressEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.PracticeAnswerEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.PyQuestDatabase
import com.example.data.local.StreakDayEntity
import com.example.data.local.UserSettings
import com.example.data.model.AssessmentQuestion
import com.example.data.model.DailyQuestDef
import com.example.data.model.Lesson
import com.example.data.model.LessonStatus
import com.example.data.model.NavTab
import com.example.data.model.PlayGameMode
import com.example.data.repository.AssessmentSubmitResult
import com.example.data.repository.PyQuestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class ActiveRoute {
    data object MainTabs : ActiveRoute()
    data class LessonDetail(val lessonId: String) : ActiveRoute()
    data class Practice(val lessonId: String) : ActiveRoute()
    data class Assessment(
        val lessonId: String,
        val isSkipAhead: Boolean,
        val questions: List<AssessmentQuestion>,
    ) : ActiveRoute()
    data class PlaySession(val mode: PlayGameMode, val challengeId: String) : ActiveRoute()
}

data class PyQuestUiState(
    val isLoading: Boolean = true,
    val profile: PlayerProfileEntity? = null,
    val lessonProgress: Map<String, LessonProgressEntity> = emptyMap(),
    val practiceAnswers: Map<String, PracticeAnswerEntity> = emptyMap(),
    val achievements: Map<String, AchievementEntity> = emptyMap(),
    val gameProgress: Map<String, GameProgressEntity> = emptyMap(),
    val streakDays: List<StreakDayEntity> = emptyList(),
    val dailyQuestDef: DailyQuestDef,
    val dailyQuestState: DailyQuestStateEntity? = null,
    val settings: UserSettings = UserSettings(),
    val activeTab: NavTab = NavTab.HOME,
) {
    fun statusFor(lessonId: String): LessonStatus {
        val progress = lessonProgress[lessonId]
        return when {
            progress?.isCompleted == true -> LessonStatus.Completed
            progress?.isUnlockedBySkip == true -> LessonStatus.UnlockedBySkip
            progress?.isUnlocked == true || lessonId == CurriculumRegistry.firstLessonId -> LessonStatus.Available
            else -> LessonStatus.Locked
        }
    }

    val completedLessonsCount: Int
        get() = CurriculumRegistry.allLessons.count { lessonProgress[it.id]?.isCompleted == true }

    val totalLessonsCount: Int
        get() = CurriculumRegistry.allLessons.size

    val overallProgressFraction: Float
        get() = if (totalLessonsCount == 0) 0f else completedLessonsCount.toFloat() / totalLessonsCount.toFloat()

    val learningAccuracyPercent: Int
        get() {
            val total = profile?.totalAnswers ?: 0
            if (total == 0) return 0
            val correct = profile?.correctAnswers ?: 0
            return ((correct.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }

    val completedGamesCount: Int
        get() = gameProgress.values.count { it.completed }
}

private data class ProgressSnapshot(
    val profile: PlayerProfileEntity?,
    val lessons: List<LessonProgressEntity>,
    val practice: List<PracticeAnswerEntity>,
    val achievements: List<AchievementEntity>,
    val games: List<GameProgressEntity>,
)

class PyQuestViewModel(application: Application) : AndroidViewModel(application) {
    private val db = PyQuestDatabase.getInstance(application)
    private val prefs = PreferencesManager(application)
    private val repo = PyQuestRepository(db.dao(), prefs)
    val soundManager = SoundManager()

    private val _splashFinished = MutableStateFlow(false)
    val splashFinished: StateFlow<Boolean> = _splashFinished.asStateFlow()

    private val _route = MutableStateFlow<ActiveRoute>(ActiveRoute.MainTabs)
    val route: StateFlow<ActiveRoute> = _route.asStateFlow()

    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    private val _lockedLessonPrompt = MutableStateFlow<Lesson?>(null)
    val lockedLessonPrompt: StateFlow<Lesson?> = _lockedLessonPrompt.asStateFlow()

    private val _lastAssessmentResult = MutableStateFlow<AssessmentSubmitResult?>(null)
    val lastAssessmentResult: StateFlow<AssessmentSubmitResult?> = _lastAssessmentResult.asStateFlow()

    private val _bannerToast = MutableStateFlow<String?>(null)
    val bannerToast: StateFlow<String?> = _bannerToast.asStateFlow()

    private val progressSnapshotFlow = combine(
        repo.profileFlow,
        repo.lessonProgressFlow,
        repo.practiceAnswersFlow,
        repo.achievementsFlow,
        repo.gameProgressFlow,
    ) { profile, lessons, practice, achievements, games ->
        ProgressSnapshot(profile, lessons, practice, achievements, games)
    }

    val uiState: StateFlow<PyQuestUiState> = combine(
        progressSnapshotFlow,
        repo.streakDaysFlow,
        repo.observeTodayQuest(),
        repo.settingsFlow,
        repo.lastActiveTabFlow,
    ) { snap, streakDays, dailyQuest, settings, lastTab ->
        soundManager.soundEffectsEnabled = settings.soundEffects
        soundManager.setBackgroundMusicEnabled(settings.backgroundMusic)

        PyQuestUiState(
            isLoading = false,
            profile = snap.profile,
            lessonProgress = snap.lessons.associateBy { it.lessonId },
            practiceAnswers = snap.practice.associateBy { it.exerciseId },
            achievements = snap.achievements.associateBy { it.achievementId },
            gameProgress = snap.games.associateBy { it.challengeId },
            streakDays = streakDays,
            dailyQuestDef = repo.todayQuestDef(),
            dailyQuestState = dailyQuest,
            settings = settings,
            activeTab = lastTab,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PyQuestUiState(
            isLoading = true,
            dailyQuestDef = repo.todayQuestDef(),
        ),
    )

    fun finishSplash() {
        _splashFinished.value = true
    }

    fun selectTab(tab: NavTab) {
        _route.value = ActiveRoute.MainTabs
        viewModelScope.launch { repo.setLastActiveTab(tab) }
    }

    fun completeOnboarding(nickname: String, avatarId: String) {
        viewModelScope.launch { repo.completeOnboarding(nickname, avatarId) }
    }

    fun updateProfile(nickname: String, avatarId: String) {
        viewModelScope.launch {
            repo.updateProfile(nickname, avatarId)
            showToast("Profile saved locally!")
        }
    }

    fun openLesson(lesson: Lesson) {
        val status = uiState.value.statusFor(lesson.id)
        if (status is LessonStatus.Locked) {
            _lockedLessonPrompt.value = lesson
        } else {
            _route.value = ActiveRoute.LessonDetail(lesson.id)
        }
    }

    fun dismissLockedPrompt() {
        _lockedLessonPrompt.value = null
    }

    fun startSkipAheadAssessment(lesson: Lesson) {
        _lockedLessonPrompt.value = null
        _lastAssessmentResult.value = null
        val questions = CurriculumRegistry.buildSkipAheadQuestions(lesson)
        _route.value = ActiveRoute.Assessment(
            lessonId = lesson.id,
            isSkipAhead = true,
            questions = questions,
        )
    }

    fun openPractice(lessonId: String) {
        _route.value = ActiveRoute.Practice(lessonId)
    }

    fun openAssessment(lessonId: String) {
        val lesson = CurriculumRegistry.getLesson(lessonId) ?: return
        _lastAssessmentResult.value = null
        val questions = CurriculumRegistry.buildAssessmentQuestions(lesson)
        _route.value = ActiveRoute.Assessment(
            lessonId = lessonId,
            isSkipAhead = false,
            questions = questions,
        )
    }

    fun openPlayChallenge(mode: PlayGameMode, challengeId: String) {
        _route.value = ActiveRoute.PlaySession(mode, challengeId)
    }

    fun navigateBack() {
        when (val current = _route.value) {
            is ActiveRoute.Practice -> _route.value = ActiveRoute.LessonDetail(current.lessonId)
            is ActiveRoute.Assessment -> {
                _lastAssessmentResult.value = null
                if (current.isSkipAhead) {
                    _route.value = ActiveRoute.MainTabs
                } else {
                    _route.value = ActiveRoute.LessonDetail(current.lessonId)
                }
            }
            is ActiveRoute.LessonDetail,
            is ActiveRoute.PlaySession,
            -> _route.value = ActiveRoute.MainTabs
            ActiveRoute.MainTabs -> Unit
        }
    }

    fun returnToRoadmap() {
        _lastAssessmentResult.value = null
        _route.value = ActiveRoute.MainTabs
        viewModelScope.launch { repo.setLastActiveTab(NavTab.LEARN) }
    }

    fun recordPracticeAnswer(lessonId: String, exerciseId: String, isCorrect: Boolean, onXp: (Int) -> Unit = {}) {
        viewModelScope.launch {
            // Note: NO sound for correct answers!
            val xp = repo.recordPracticeAnswer(lessonId, exerciseId, isCorrect)
            onXp(xp)
        }
    }

    fun finishPracticeSession(lessonId: String, correctCount: Int) {
        viewModelScope.launch { repo.markPracticeSessionFinished(lessonId, correctCount) }
    }

    fun submitAssessment(lessonId: String, score: Int, total: Int, isSkipAhead: Boolean) {
        viewModelScope.launch {
            val result = repo.submitAssessment(lessonId, score, total, isSkipAhead)
            _lastAssessmentResult.value = result
            if (result.passed) {
                soundManager.playLevelComplete()
            }
            if (result.newAchievements.isNotEmpty()) {
                soundManager.playAchievementUnlocked()
                showToast("Achievement unlocked: ${result.newAchievements.first()}!")
            }
        }
    }

    fun submitPlayChallenge(mode: PlayGameMode, challengeId: String, isCorrect: Boolean, xpReward: Int, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val (earned, newAch) = repo.completePlayChallenge(challengeId, mode, isCorrect, xpReward)
            if (newAch.isNotEmpty()) {
                soundManager.playAchievementUnlocked()
                showToast("Achievement unlocked: ${newAch.first()}!")
            }
            onResult(earned)
        }
    }

    fun openSettings() { _settingsOpen.value = true }
    fun closeSettings() { _settingsOpen.value = false }

    fun setSoundEffects(enabled: Boolean) { viewModelScope.launch { repo.setSoundEffects(enabled) } }
    fun setBackgroundMusic(enabled: Boolean) { viewModelScope.launch { repo.setBackgroundMusic(enabled) } }
    fun setNotifications(enabled: Boolean) { viewModelScope.launch { repo.setNotifications(enabled) } }
    fun setDailyReminders(enabled: Boolean) { viewModelScope.launch { repo.setDailyReminders(enabled) } }

    fun resetAllData() {
        viewModelScope.launch {
            repo.resetAllData()
            _settingsOpen.value = false
            _route.value = ActiveRoute.MainTabs
            showToast("All local progress has been reset.")
        }
    }

    fun showToast(message: String) {
        _bannerToast.value = message
    }

    fun clearToast() {
        _bannerToast.value = null
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}

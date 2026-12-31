package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String,
    val avatarId: String,
    val onboardingCompleted: Boolean,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDate: String = "",
    val totalAnswers: Int = 0,
    val correctAnswers: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val chapterId: Int,
    val isUnlocked: Boolean = false,
    val isUnlockedBySkip: Boolean = false,
    val isCompleted: Boolean = false,
    val practiceCompleted: Boolean = false,
    val practiceBestScore: Int = 0,
    val bestAssessmentScore: Int = 0,
    val completedAt: Long? = null,
)

@Entity(tableName = "practice_answers")
data class PracticeAnswerEntity(
    @PrimaryKey val exerciseId: String,
    val lessonId: String,
    val isCorrect: Boolean,
    val xpAwarded: Boolean = false,
    val answeredAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "assessment_history")
data class AssessmentHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: String,
    val isSkipAhead: Boolean,
    val score: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val attemptedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAt: Long,
)

@Entity(tableName = "game_progress")
data class GameProgressEntity(
    @PrimaryKey val challengeId: String,
    val modeId: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val completedAt: Long? = null,
)

@Entity(tableName = "streak_days")
data class StreakDayEntity(
    @PrimaryKey val dateIso: String,
    val xpEarned: Int = 0,
    val activitiesCount: Int = 0,
)

@Entity(tableName = "daily_quest_state")
data class DailyQuestStateEntity(
    @PrimaryKey val dateIso: String,
    val questId: String,
    val progress: Int = 0,
    val completed: Boolean = false,
)

@Entity(tableName = "xp_ledger")
data class XpLedgerEntity(
    @PrimaryKey val rewardKey: String,
    val amount: Int,
    val source: String,
    val createdAt: Long = System.currentTimeMillis(),
)

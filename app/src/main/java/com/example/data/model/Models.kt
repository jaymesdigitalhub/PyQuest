package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime

enum class NavTab(val label: String) {
    HOME("Home"),
    LEARN("Learn"),
    PLAY("Play"),
    AWARDS("Awards"),
    PROFILE("Profile"),
}

@Immutable
data class AvatarOption(
    val id: String,
    val label: String,
    val styleGroup: String,
    @param:DrawableRes val drawableRes: Int,
    val accent: Color,
)

val PyQuestAvatars = listOf(
    AvatarOption("masc_1", "Alex", "Classic", R.drawable.img_avatar_masc_1_1798683808494, PyAmber),
    AvatarOption("masc_2", "Marcus", "Classic", R.drawable.img_avatar_masc_2_1798683809651, PyLime),
    AvatarOption("fem_1", "Maya", "Classic", R.drawable.img_avatar_fem_1_1798683810766, PyLavender),
    AvatarOption("fem_2", "Zoe", "Classic", R.drawable.img_avatar_fem_2_1798683810001, PyCoral),
)

fun avatarDrawableForId(id: String): Int =
    PyQuestAvatars.firstOrNull { it.id == id }?.drawableRes ?: PyQuestAvatars.first().drawableRes

@Immutable
data class SubLesson(
    val id: String,
    val title: String,
    val introduction: String,
    val explanation: String,
    val importantPoints: List<String>,
    val codeExample: String,
    val expectedOutput: String,
    val practicalExample: String,
    val commonMistake: String,
    val keyTakeaway: String,
)

enum class PracticeType(val badge: String) {
    FIND_BUG("Find the Bug"),
    CHOOSE_FIX("Choose the Fix"),
    COMPLETE_CODE("Complete Code"),
    REARRANGE("Rearrange Blocks"),
    PREDICT_OUTPUT("Predict Output"),
    FIX_SYNTAX("Fix Syntax"),
    FIX_LOGIC("Fix Logic"),
    IDENTIFY_INVALID("Spot Invalid Code"),
    SELECT_EXPLANATION("Best Explanation"),
}

@Immutable
data class PracticeExercise(
    val id: String,
    val type: PracticeType,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val codeBlocks: List<String> = emptyList(), // For REARRANGE type (in correct order)
    val explanation: String,
)

enum class QuestionType(val label: String) {
    MULTIPLE_CHOICE("Multiple Choice"),
    PREDICT_OUTPUT("Predict Output"),
    COMPLETE_CODE("Complete Code"),
    DEBUGGING("Debugging"),
    CORRECT_SYNTAX("Syntax"),
    CONCEPT("Concept"),
}

@Immutable
data class AssessmentQuestion(
    val id: String,
    val type: QuestionType,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

@Immutable
data class Lesson(
    val id: String,
    val chapterId: Int,
    val orderInChapter: Int,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val subLessons: List<SubLesson>,
    val practiceExercises: List<PracticeExercise>,
    val assessmentBank: List<AssessmentQuestion>,
)

@Immutable
data class Chapter(
    val id: Int,
    val title: String,
    val description: String,
    val accent: Color,
    val lessons: List<Lesson>,
)

enum class PlayGameMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val accent: Color,
) {
    QUIZ("quiz", "Python Quiz", "Rapid-fire concept mastery", PyAmber),
    DEBUG("debug", "Debugging Challenge", "Spot and squash Python bugs", PyCoral),
    OUTPUT("output", "Predict the Output", "Trace code inside your head", PyLime),
    COMPLETE("complete", "Code Completion", "Fill in the missing Python piece", PyLavender),
    SYNTAX("syntax", "Syntax Challenge", "Pick the clean valid syntax", PyAmber),
}

@Immutable
data class PlayChallenge(
    val id: String,
    val mode: PlayGameMode,
    val level: Int,
    val title: String,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val xpReward: Int = 10,
)

@Immutable
data class AchievementDef(
    val id: String,
    val name: String,
    val description: String,
    val requirement: String,
    val xpReward: Int,
    val accent: Color,
)

@Immutable
data class DailyQuestDef(
    val id: String,
    val title: String,
    val description: String,
    val targetCount: Int,
    val xpReward: Int,
    val type: DailyQuestType,
)

enum class DailyQuestType {
    COMPLETE_LESSON,
    ANSWER_QUESTIONS,
    EARN_XP,
    COMPLETE_DEBUG,
}

@Immutable
data class LevelInfo(
    val level: Int,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val xpIntoLevel: Int,
    val xpNeededForNext: Int,
    val progressFraction: Float,
)

fun calculateLevelInfo(totalXp: Int): LevelInfo {
    val safeXp = totalXp.coerceAtLeast(0)
    // Progressive curve: Level 1->2 = 100 XP, each subsequent level adds 50 XP
    var level = 1
    var accumulated = 0
    while (true) {
        val needed = 100 + (level - 1) * 50
        if (safeXp < accumulated + needed) {
            val into = safeXp - accumulated
            return LevelInfo(
                level = level,
                currentLevelXp = accumulated,
                nextLevelXp = accumulated + needed,
                xpIntoLevel = into,
                xpNeededForNext = needed,
                progressFraction = (into.toFloat() / needed.toFloat()).coerceIn(0f, 1f),
            )
        }
        accumulated += needed
        level++
    }
}

sealed class LessonStatus {
    data object Locked : LessonStatus()
    data object Available : LessonStatus()
    data object UnlockedBySkip : LessonStatus()
    data object Completed : LessonStatus()
}

package com.example.data.curriculum

import com.example.data.model.AssessmentQuestion
import com.example.data.model.Chapter
import com.example.data.model.Lesson

object CurriculumRegistry {
    val chapters: List<Chapter> =
        curriculumChapters1To5 + curriculumChapters6To10 + curriculumChapters11To15

    val allLessons: List<Lesson> = chapters.flatMap { it.lessons }

    val firstLessonId: String = allLessons.first().id

    fun getChapter(chapterId: Int): Chapter? = chapters.firstOrNull { it.id == chapterId }

    fun getLesson(lessonId: String): Lesson? = allLessons.firstOrNull { it.id == lessonId }

    fun getNextLesson(currentLessonId: String): Lesson? {
        val index = allLessons.indexOfFirst { it.id == currentLessonId }
        if (index == -1 || index + 1 >= allLessons.size) return null
        return allLessons[index + 1]
    }

    /**
     * Builds a random 5-question assessment attempt from the lesson's question bank.
     */
    fun buildAssessmentQuestions(lesson: Lesson): List<AssessmentQuestion> {
        return lesson.assessmentBank.shuffled().take(5)
    }

    /**
     * Builds a prerequisite Skip-Ahead Knowledge Check for a locked lesson.
     * 5 questions for earlier chapters, scaling up to 8-10 for advanced chapters.
     */
    fun buildSkipAheadQuestions(targetLesson: Lesson): List<AssessmentQuestion> {
        val targetIndex = allLessons.indexOfFirst { it.id == targetLesson.id }
        val priorLessons = if (targetIndex > 0) allLessons.subList(0, targetIndex) else listOf(allLessons.first())
        val pool = priorLessons.flatMap { it.assessmentBank }.distinctBy { it.id }
        val desiredCount = when {
            targetLesson.chapterId >= 12 -> 10
            targetLesson.chapterId >= 8 -> 8
            else -> 5
        }
        return pool.shuffled().take(desiredCount.coerceAtMost(pool.size))
    }
}

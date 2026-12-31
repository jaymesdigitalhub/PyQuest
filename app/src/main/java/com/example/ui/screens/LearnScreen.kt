package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRegistry
import com.example.data.model.Chapter
import com.example.data.model.Lesson
import com.example.data.model.LessonStatus
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PyQuestButton
import com.example.ui.components.SolidProgressBar
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyLockedSurface
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import com.example.viewmodel.PyQuestUiState

@Composable
fun LearnScreen(
    state: PyQuestUiState,
    lockedLessonPrompt: Lesson?,
    onLessonClick: (Lesson) -> Unit,
    onDismissLockedPrompt: () -> Unit,
    onStartSkipAhead: (Lesson) -> Unit,
    bottomPadding: Dp,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                Text(
                    text = "Python Roadmap",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "All 15 chapters • Learn → Practise → Assess (80%) → Unlock",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                DeepNeuCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Curriculum Mastery",
                                style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
                            )
                            Text(
                                text = "${state.completedLessonsCount} / ${state.totalLessonsCount} completed",
                                style = MaterialTheme.typography.labelMedium.copy(color = PyLime),
                            )
                        }
                        SolidProgressBar(
                            progress = state.overallProgressFraction,
                            color = PyLime,
                            height = 10.dp,
                        )
                    }
                }
            }
        }

        items(CurriculumRegistry.chapters, key = { it.id }) { chapter ->
            ChapterRoadmapCard(
                chapter = chapter,
                state = state,
                onLessonClick = onLessonClick,
                modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
            )
        }
    }

    // Locked lesson Skip-Ahead Knowledge Check prompt
    if (lockedLessonPrompt != null) {
        AlertDialog(
            onDismissRequest = onDismissLockedPrompt,
            containerColor = PyCardMain,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PyAmber.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = PyAmber)
                    }
                    Text(
                        text = "Lesson Locked",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "You haven't unlocked \"${lockedLessonPrompt.title}\" yet.",
                        style = MaterialTheme.typography.bodyLarge.copy(color = PyTextMain),
                    )
                    Text(
                        text = "Answer questions to unlock.\nShow us what you already know!",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Passing at 80% unlocks this lesson immediately without marking earlier lessons completed or awarding completion XP.",
                        style = MaterialTheme.typography.labelSmall.copy(color = PyTextMuted),
                    )
                }
            },
            confirmButton = {
                PyQuestButton(
                    text = "Start Assessment",
                    onClick = { onStartSkipAhead(lockedLessonPrompt) },
                    modifier = Modifier.fillMaxWidth().testTag("skip_ahead_start_btn"),
                )
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissLockedPrompt,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Keep Learning in Order", color = PyTextMuted, textAlign = TextAlign.Center)
                }
            },
        )
    }
}

@Composable
private fun ChapterRoadmapCard(
    chapter: Chapter,
    state: PyQuestUiState,
    onLessonClick: (Lesson) -> Unit,
    modifier: Modifier = Modifier,
) {
    val completedInChapter = chapter.lessons.count { state.lessonProgress[it.id]?.isCompleted == true }
    val allDone = completedInChapter == chapter.lessons.size

    DeepNeuCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (allDone) PyLime else chapter.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${chapter.id}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = PyBgSecondary,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                        text = chapter.description,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = "$completedInChapter/${chapter.lessons.size}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (allDone) PyLime else chapter.accent,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                chapter.lessons.forEach { lesson ->
                    val status = state.statusFor(lesson.id)
                    val practiceDone = state.lessonProgress[lesson.id]?.practiceCompleted == true
                    LessonNodeRow(
                        lesson = lesson,
                        status = status,
                        practiceDone = practiceDone,
                        accent = chapter.accent,
                        onClick = { onLessonClick(lesson) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonNodeRow(
    lesson: Lesson,
    status: LessonStatus,
    practiceDone: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    val bg = when (status) {
        LessonStatus.Locked -> PyLockedSurface
        LessonStatus.Completed -> PyBgSecondary
        LessonStatus.UnlockedBySkip, LessonStatus.Available -> PyBgSecondary
    }
    val border = when (status) {
        LessonStatus.Completed -> PyLime.copy(alpha = 0.65f)
        LessonStatus.UnlockedBySkip -> PyAmber.copy(alpha = 0.65f)
        LessonStatus.Available -> accent.copy(alpha = 0.7f)
        LessonStatus.Locked -> PyDivider.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("lesson_${lesson.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                    when (status) {
                        LessonStatus.Completed -> PyLime.copy(alpha = 0.2f)
                        LessonStatus.UnlockedBySkip -> PyAmber.copy(alpha = 0.2f)
                        LessonStatus.Available -> accent.copy(alpha = 0.2f)
                        LessonStatus.Locked -> PyCardMain
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            when (status) {
                LessonStatus.Completed -> Icon(Icons.Rounded.CheckCircle, "Completed", tint = PyLime, modifier = Modifier.size(22.dp))
                LessonStatus.UnlockedBySkip -> Icon(Icons.Rounded.Verified, "Unlocked via Skip Check", tint = PyAmber, modifier = Modifier.size(20.dp))
                LessonStatus.Available -> Icon(Icons.Rounded.PlayArrow, "Start lesson", tint = accent, modifier = Modifier.size(22.dp))
                LessonStatus.Locked -> Icon(Icons.Rounded.Lock, "Locked lesson", tint = PyTextMuted, modifier = Modifier.size(18.dp))
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = lesson.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (status is LessonStatus.Locked) PyTextMuted else PyTextMain,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Text(
                text = when {
                    status is LessonStatus.Completed -> "Completed • Tap to revisit"
                    status is LessonStatus.UnlockedBySkip -> "Unlocked by check • Not completed yet"
                    status is LessonStatus.Locked -> "Locked • Tap for Skip-Ahead check"
                    practiceDone -> "Practice done • Ready for Assessment"
                    else -> "${lesson.estimatedMinutes} min • ${lesson.subLessons.size} topics"
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = when (status) {
                        LessonStatus.Completed -> PyLime
                        LessonStatus.UnlockedBySkip -> PyAmber
                        LessonStatus.Available -> if (practiceDone) PyAmber else PyTextMuted
                        LessonStatus.Locked -> PyCoral.copy(alpha = 0.8f)
                    },
                ),
            )
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRegistry
import com.example.data.model.Lesson
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PyQuestButton
import com.example.ui.components.PythonCodeBlock
import com.example.ui.theme.CodeTextStyle
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted

@Composable
fun LessonDetailScreen(
    lessonId: String,
    isCompleted: Boolean,
    practiceCompleted: Boolean,
    onBack: () -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenAssessment: (String) -> Unit,
) {
    BackHandler { onBack() }
    val lesson: Lesson = CurriculumRegistry.getLesson(lessonId) ?: return
    val chapter = CurriculumRegistry.getChapter(lesson.chapterId)
    var subIndex by remember(lessonId) { mutableIntStateOf(0) }
    val sub = lesson.subLessons[subIndex.coerceIn(0, lesson.subLessons.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PyBgMain)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PyTextMain)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chapter ${lesson.chapterId} • ${chapter?.title.orEmpty()}",
                    style = MaterialTheme.typography.labelSmall.copy(color = chapter?.accent ?: PyAmber),
                )
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Lesson completed",
                    tint = PyLime,
                    modifier = Modifier.padding(end = 12.dp).size(24.dp),
                )
            }
        }

        // Sub-lesson pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            lesson.subLessons.forEachIndexed { idx, item ->
                val active = idx == subIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) PyAmber else PyBgSecondary)
                        .border(1.dp, if (active) PyAmber else PyDivider, RoundedCornerShape(50))
                        .clickable { subIndex = idx }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "${idx + 1}. ${item.title}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (active) PyBgSecondary else PyTextMuted,
                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }

        // Scrollable full educational content (NOTE: scrolling NEVER unlocks lessons!)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = sub.title,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(text = sub.introduction, style = MaterialTheme.typography.bodyLarge.copy(color = PyAmber))
                        Text(text = sub.explanation, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            item {
                DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Important Points",
                            style = MaterialTheme.typography.titleMedium.copy(color = PyLime, fontWeight = FontWeight.Bold),
                        )
                        sub.importantPoints.forEach { point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text("•", style = MaterialTheme.typography.titleMedium.copy(color = PyLime))
                                Text(text = point, style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain))
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PythonCodeBlock(code = sub.codeExample, title = "Example")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PyBgSecondary)
                            .border(1.dp, PyLime.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Terminal, null, tint = PyLime, modifier = Modifier.size(16.dp))
                                Text("EXPECTED OUTPUT", style = MaterialTheme.typography.labelSmall.copy(color = PyLime))
                            }
                            Text(text = sub.expectedOutput, style = CodeTextStyle.copy(color = PyLime))
                        }
                    }
                }
            }

            item {
                LessonNoteCard("Practical Example", sub.practicalExample, PyLavender, Icons.Rounded.AutoAwesome)
            }
            item {
                LessonNoteCard("Common Mistake", sub.commonMistake, PyCoral, Icons.Rounded.WarningAmber)
            }
            item {
                LessonNoteCard("Key Takeaway", sub.keyTakeaway, PyAmber, Icons.Rounded.Lightbulb)
            }

            // Next sub-lesson or Practice & Assessment CTA
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (subIndex < lesson.subLessons.lastIndex) {
                        PyQuestButton(
                            text = "Next Topic (${subIndex + 2}/${lesson.subLessons.size})",
                            onClick = { subIndex++ },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PyQuestButton(
                            text = if (practiceCompleted) "Practice ✓" else "Practice",
                            containerColor = PyLavender,
                            lipColor = Color(0xFF7B54C9),
                            onClick = { onOpenPractice(lesson.id) },
                            modifier = Modifier.weight(1f).testTag("open_practice_btn"),
                        )
                        PyQuestButton(
                            text = "Assessment",
                            containerColor = PyLime,
                            lipColor = Color(0xFF6B9E44),
                            onClick = { onOpenAssessment(lesson.id) },
                            modifier = Modifier.weight(1f).testTag("open_assessment_btn"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Quiz, null, tint = PyTextMuted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "Complete Practice (+5 XP each) & pass Assessment (80%) to unlock next.",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonNoteCard(
    title: String,
    body: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
    DeepNeuCard(
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        borderColor = accent.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge.copy(color = accent))
                Text(text = body, style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain))
            }
        }
    }
}

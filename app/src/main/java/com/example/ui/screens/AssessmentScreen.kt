package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumRegistry
import com.example.data.model.AssessmentQuestion
import com.example.data.repository.AssessmentSubmitResult
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PyQuestButton
import com.example.ui.components.PythonCodeBlock
import com.example.ui.components.SolidProgressBar
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted

@Composable
fun AssessmentScreen(
    lessonId: String,
    isSkipAhead: Boolean,
    questions: List<AssessmentQuestion>,
    submitResult: AssessmentSubmitResult?,
    onBack: () -> Unit,
    onSubmit: (score: Int, total: Int) -> Unit,
    onRetry: () -> Unit,
    onReturnToRoadmap: () -> Unit,
) {
    BackHandler { onBack() }
    val lesson = CurriculumRegistry.getLesson(lessonId) ?: return

    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions, currentIndex) { mutableIntStateOf(-1) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var revealed by remember(questions, currentIndex) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PyBgMain)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("assessment_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = PyTextMain)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSkipAhead) "Skip-Ahead Check" else "Lesson Assessment",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "${lesson.title} • Pass mark: 80%",
                    style = MaterialTheme.typography.labelSmall.copy(color = PyAmber),
                )
            }
        }

        if (submitResult != null) {
            // Results View
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                DeepNeuCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
                    borderColor = if (submitResult.passed) PyLime else PyCoral,
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(if (submitResult.passed) PyLime.copy(alpha = 0.2f) else PyCoral.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = when {
                                    submitResult.passed && isSkipAhead -> Icons.Rounded.LockOpen
                                    submitResult.passed -> Icons.Rounded.EmojiEvents
                                    else -> Icons.Rounded.Cancel
                                },
                                contentDescription = null,
                                tint = if (submitResult.passed) PyLime else PyCoral,
                                modifier = Modifier.size(40.dp),
                            )
                        }

                        val pct = ((submitResult.score.toFloat() / submitResult.total.toFloat()) * 100).toInt()
                        Text(
                            text = if (submitResult.passed) {
                                if (isSkipAhead) "Lesson Unlocked!" else "Assessment Passed!"
                            } else {
                                "Keep Going!"
                            },
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = if (submitResult.passed) PyLime else PyCoral,
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "You scored ${submitResult.score} / ${submitResult.total} ($pct%)",
                            style = MaterialTheme.typography.titleLarge.copy(color = PyTextMain),
                        )

                        if (submitResult.passed) {
                            if (isSkipAhead) {
                                Text(
                                    text = "\"${lesson.title}\" is now unlocked! Earlier lessons stay uncompleted and no skip XP is awarded.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                            } else {
                                if (submitResult.xpAwarded > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(PyAmber.copy(alpha = 0.2f))
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "+${submitResult.xpAwarded} XP First-Time Completion!",
                                            style = MaterialTheme.typography.labelLarge.copy(color = PyAmber),
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Revisit completed! Completion XP is only awarded once.",
                                        style = MaterialTheme.typography.labelMedium,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                if (submitResult.newlyUnlockedLessonTitle != null) {
                                    Text(
                                        text = "Unlocked next: ${submitResult.newlyUnlockedLessonTitle}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = PyLime),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            PyQuestButton(
                                text = "Back to Roadmap",
                                containerColor = PyLime,
                                lipColor = Color(0xFF6B9E44),
                                onClick = onReturnToRoadmap,
                                modifier = Modifier.fillMaxWidth().testTag("assessment_roadmap_btn"),
                            )
                        } else {
                            Text(
                                text = "80% is required to pass. No XP was removed — review the lesson and try again with a fresh question set!",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                            PyQuestButton(
                                text = "Retry Assessment",
                                onClick = onRetry,
                                modifier = Modifier.fillMaxWidth().testTag("assessment_retry_btn"),
                            )
                            PyQuestButton(
                                text = "Back to Lesson",
                                containerColor = PyBgSecondary,
                                contentColor = PyTextMain,
                                lipColor = PyDivider,
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            return@Column
        }

        val question = questions.getOrNull(currentIndex) ?: return

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
                    )
                    Text(
                        text = question.type.label,
                        style = MaterialTheme.typography.labelSmall.copy(color = PyAmber),
                    )
                }
                SolidProgressBar(
                    progress = (currentIndex + 1).toFloat() / questions.size.toFloat(),
                    color = PyAmber,
                    height = 10.dp,
                )
            }

            DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 700.dp)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    if (!question.codeSnippet.isNullOrBlank()) {
                        PythonCodeBlock(code = question.codeSnippet, title = "Python")
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEachIndexed { idx, opt ->
                            val isChosen = selectedOption == idx
                            val isRight = idx == question.correctIndex
                            val bg = when {
                                revealed && isRight -> PyLime.copy(alpha = 0.22f)
                                revealed && isChosen && !isRight -> PyCoral.copy(alpha = 0.22f)
                                else -> PyBgSecondary
                            }
                            val border = when {
                                revealed && isRight -> PyLime
                                revealed && isChosen && !isRight -> PyCoral
                                else -> PyDivider
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(1.5.dp, border, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !revealed) {
                                        selectedOption = idx
                                        revealed = true
                                        if (idx == question.correctIndex) {
                                            score++
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                                    .testTag("assessment_opt_$idx"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.bodyLarge.copy(color = PyTextMain),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    if (revealed) {
                        val isRight = selectedOption == question.correctIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isRight) PyLime.copy(alpha = 0.14f) else PyCoral.copy(alpha = 0.14f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (isRight) PyLime else PyCoral,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isRight) "Correct!" else "Incorrect",
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (isRight) PyLime else PyCoral),
                                )
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain),
                                )
                            }
                        }

                        PyQuestButton(
                            text = if (currentIndex == questions.lastIndex) "See Results" else "Next Question",
                            onClick = {
                                if (currentIndex == questions.lastIndex) {
                                    onSubmit(score, questions.size)
                                } else {
                                    currentIndex++
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("assessment_next_btn"),
                        )
                    }
                }
            }
        }
    }
}

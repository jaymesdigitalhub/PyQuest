package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.model.PracticeExercise
import com.example.data.model.PracticeType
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

/**
 * Separate interactive Practice screen:
 * - ALL exercises (3+) are immediately visible and accessible on screen (no artificial sequence gating)
 * - Immediate visual feedback & explanation (NO sound for correct answers!)
 * - Awards 5 XP per correct exercise (deduplicated via XP ledger)
 * - Does NOT unlock next lesson (must still pass Assessment!)
 */
@Composable
fun PracticeScreen(
    lessonId: String,
    onBack: () -> Unit,
    onRecordAnswer: (lessonId: String, exerciseId: String, isCorrect: Boolean, onXp: (Int) -> Unit) -> Unit,
    onSessionFinished: (lessonId: String, correctCount: Int) -> Unit,
    onProceedToAssessment: (String) -> Unit,
) {
    BackHandler { onBack() }
    val lesson = CurriculumRegistry.getLesson(lessonId) ?: return
    val exercises = lesson.practiceExercises

    // Per-exercise state tracked directly in Compose
    val answeredCorrectly = remember(lessonId) { mutableStateMapOf<String, Boolean>() }
    val sessionXpEarned = remember(lessonId) { mutableIntStateOf(0) }
    var showResults by remember(lessonId) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PyBgMain)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("practice_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = PyTextMain)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Practice • ${lesson.title}", style = MaterialTheme.typography.titleLarge)
                Text(
                    "${answeredCorrectly.size}/${exercises.size} answered • All exercises open",
                    style = MaterialTheme.typography.labelSmall.copy(color = PyLavender),
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            itemsIndexed(exercises, key = { _, ex -> ex.id }) { index, exercise ->
                PracticeExerciseCard(
                    number = index + 1,
                    exercise = exercise,
                    answeredResult = answeredCorrectly[exercise.id],
                    onSubmitResult = { isCorrect ->
                        if (!answeredCorrectly.containsKey(exercise.id)) {
                            answeredCorrectly[exercise.id] = isCorrect
                            onRecordAnswer(lessonId, exercise.id, isCorrect) { earned ->
                                sessionXpEarned.intValue += earned
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                )
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp).padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!showResults) {
                        PyQuestButton(
                            text = "Finish & View Results",
                            enabled = answeredCorrectly.size == exercises.size,
                            containerColor = PyLavender,
                            lipColor = Color(0xFF7B54C9),
                            onClick = {
                                val correctCount = answeredCorrectly.values.count { it }
                                onSessionFinished(lessonId, correctCount)
                                showResults = true
                            },
                            modifier = Modifier.fillMaxWidth().testTag("practice_finish_btn"),
                        )
                    } else {
                        val correctCount = answeredCorrectly.values.count { it }
                        DeepNeuCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = PyLime.copy(alpha = 0.6f),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Practice Complete: $correctCount / ${exercises.size}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = PyLime,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                )
                                Text(
                                    text = "New XP earned: +${sessionXpEarned.intValue} XP (5 XP per first-time correct answer).",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = PyAmber),
                                )
                                Text(
                                    text = "Practice alone does not unlock the next lesson. Pass the 5-question assessment at 80% to complete this lesson and unlock the next one!",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                PyQuestButton(
                                    text = "Take Lesson Assessment",
                                    containerColor = PyLime,
                                    lipColor = Color(0xFF6B9E44),
                                    onClick = { onProceedToAssessment(lessonId) },
                                    modifier = Modifier.fillMaxWidth().testTag("practice_to_assessment_btn"),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeExerciseCard(
    number: Int,
    exercise: PracticeExercise,
    answeredResult: Boolean?,
    onSubmitResult: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedOption by remember(exercise.id) { mutableIntStateOf(-1) }
    val orderedBlocks = remember(exercise.id) { mutableStateListOf<String>() }
    val shuffledBlocks = remember(exercise.id) { exercise.codeBlocks.shuffled() }

    DeepNeuCard(
        modifier = modifier,
        borderColor = when (answeredResult) {
            true -> PyLime.copy(alpha = 0.7f)
            false -> PyCoral.copy(alpha = 0.7f)
            null -> PyDivider
        },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PyLavender.copy(alpha = 0.18f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "#$number • ${exercise.type.badge}",
                        style = MaterialTheme.typography.labelSmall.copy(color = PyLavender),
                    )
                }
                Text(
                    text = "+5 XP",
                    style = MaterialTheme.typography.labelSmall.copy(color = PyAmber),
                )
            }

            Text(
                text = exercise.prompt,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )

            if (!exercise.codeSnippet.isNullOrBlank()) {
                PythonCodeBlock(code = exercise.codeSnippet, title = "Snippet")
            }

            if (exercise.type == PracticeType.REARRANGE) {
                // Selected order box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PyBgSecondary)
                        .border(1.dp, PyDivider, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Your order (tap to arrange):", style = MaterialTheme.typography.labelSmall)
                        if (answeredResult == null && orderedBlocks.isNotEmpty()) {
                            IconButton(onClick = { orderedBlocks.clear() }) {
                                Icon(Icons.Rounded.Refresh, "Reset order", tint = PyTextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (orderedBlocks.isEmpty()) {
                        Text("Tap code blocks below in the correct order...", style = MaterialTheme.typography.labelMedium)
                    } else {
                        orderedBlocks.forEachIndexed { idx, line ->
                            Text(
                                text = "${idx + 1}. $line",
                                style = CodeTextStyle.copy(color = PyLime),
                            )
                        }
                    }
                }

                // Available block buttons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    shuffledBlocks.forEach { block ->
                        val picked = block in orderedBlocks
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (picked) PyBgSecondary.copy(alpha = 0.4f) else PyBgSecondary)
                                .border(1.dp, if (picked) PyAmber.copy(alpha = 0.4f) else PyDivider, RoundedCornerShape(12.dp))
                                .clickable(enabled = answeredResult == null) {
                                    if (picked) orderedBlocks.remove(block) else orderedBlocks.add(block)
                                }
                                .padding(12.dp),
                        ) {
                            Text(
                                text = block,
                                style = CodeTextStyle.copy(color = if (picked) PyTextMuted else PyTextMain),
                            )
                        }
                    }
                }

                if (answeredResult == null) {
                    PyQuestButton(
                        text = "Check Order",
                        enabled = orderedBlocks.size == exercise.codeBlocks.size,
                        onClick = {
                            val correct = orderedBlocks.toList() == exercise.codeBlocks
                            onSubmitResult(correct)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercise.options.forEachIndexed { idx, option ->
                        val isChosen = selectedOption == idx
                        val isCorrectOption = idx == exercise.correctOptionIndex
                        val bg = when {
                            answeredResult != null && isCorrectOption -> PyLime.copy(alpha = 0.22f)
                            answeredResult == false && isChosen -> PyCoral.copy(alpha = 0.22f)
                            else -> PyBgSecondary
                        }
                        val border = when {
                            answeredResult != null && isCorrectOption -> PyLime
                            answeredResult == false && isChosen -> PyCoral
                            else -> PyDivider
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg)
                                .border(1.5.dp, border, RoundedCornerShape(14.dp))
                                .clickable(enabled = answeredResult == null) {
                                    selectedOption = idx
                                    onSubmitResult(idx == exercise.correctOptionIndex)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge.copy(color = PyTextMain),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (answeredResult != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (answeredResult) PyLime.copy(alpha = 0.14f) else PyCoral.copy(alpha = 0.14f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = if (answeredResult) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = if (answeredResult) PyLime else PyCoral,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (answeredResult) "Nice work!" else "Not quite — review why:",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (answeredResult) PyLime else PyCoral,
                            ),
                        )
                        Text(
                            text = exercise.explanation,
                            style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain),
                        )
                    }
                }
            }
        }
    }
}

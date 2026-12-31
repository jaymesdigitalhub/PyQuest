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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Terminal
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.pyQuestPlayChallenges
import com.example.data.model.PlayGameMode
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PyQuestButton
import com.example.ui.components.PythonCodeBlock
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import com.example.viewmodel.PyQuestUiState

private fun PlayGameMode.icon(): ImageVector = when (this) {
    PlayGameMode.QUIZ -> Icons.Rounded.Quiz
    PlayGameMode.DEBUG -> Icons.Rounded.BugReport
    PlayGameMode.OUTPUT -> Icons.Rounded.Terminal
    PlayGameMode.COMPLETE -> Icons.Rounded.EditNote
    PlayGameMode.SYNTAX -> Icons.Rounded.Code
}

@Composable
fun PlayScreen(
    state: PyQuestUiState,
    onOpenChallenge: (PlayGameMode, String) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                Text("Play & Practise", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sharpen your Python instincts across 5 mini-games • ${state.completedGamesCount}/${pyQuestPlayChallenges.size} levels cleared",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        items(PlayGameMode.entries, key = { it.id }) { mode ->
            val challenges = pyQuestPlayChallenges.filter { it.mode == mode }
            val cleared = challenges.count { state.gameProgress[it.id]?.completed == true }

            DeepNeuCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                borderColor = mode.accent.copy(alpha = 0.45f),
            ) {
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
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(mode.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(mode.icon(), null, tint = PyBgSecondary, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                            Text(mode.subtitle, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            "$cleared/${challenges.size}",
                            style = MaterialTheme.typography.labelLarge.copy(color = if (cleared == challenges.size) PyLime else mode.accent),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        challenges.forEach { ch ->
                            val isDone = state.gameProgress[ch.id]?.completed == true
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PyBgSecondary)
                                    .border(
                                        1.5.dp,
                                        if (isDone) PyLime else PyDivider,
                                        RoundedCornerShape(14.dp),
                                    )
                                    .clickable { onOpenChallenge(mode, ch.id) }
                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                                    .testTag("play_${ch.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (isDone) {
                                    Icon(Icons.Rounded.CheckCircle, "Cleared", tint = PyLime, modifier = Modifier.size(18.dp))
                                } else {
                                    Text(
                                        "LVL ${ch.level}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = mode.accent, fontWeight = FontWeight.ExtraBold),
                                    )
                                }
                                Text(
                                    text = if (isDone) "Cleared" else "+${ch.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall.copy(color = if (isDone) PyLime else PyTextMuted),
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
fun PlaySessionScreen(
    mode: PlayGameMode,
    challengeId: String,
    alreadyCleared: Boolean,
    onBack: () -> Unit,
    onSubmit: (isCorrect: Boolean, xpReward: Int, onXpEarned: (Int) -> Unit) -> Unit,
) {
    BackHandler { onBack() }
    val challenge = pyQuestPlayChallenges.firstOrNull { it.id == challengeId } ?: return
    var selected by remember(challengeId) { mutableIntStateOf(-1) }
    var answered by remember(challengeId) { mutableStateOf(false) }
    var xpAwarded by remember(challengeId) { mutableIntStateOf(0) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("play_session_back_btn")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = PyTextMain)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(mode.title, style = MaterialTheme.typography.titleLarge)
                Text(challenge.title, style = MaterialTheme.typography.labelSmall.copy(color = mode.accent))
            }
            Box(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PyBgSecondary)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    if (alreadyCleared) "Cleared" else "+${challenge.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall.copy(color = if (alreadyCleared) PyLime else PyAmber),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DeepNeuCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
                borderColor = mode.accent.copy(alpha = 0.55f),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(mode.accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(mode.icon(), null, tint = mode.accent, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = challenge.prompt,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }

                    if (!challenge.codeSnippet.isNullOrBlank()) {
                        PythonCodeBlock(code = challenge.codeSnippet, title = mode.title)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        challenge.options.forEachIndexed { idx, opt ->
                            val isChosen = selected == idx
                            val isRight = idx == challenge.correctIndex
                            val bg = when {
                                answered && isRight -> PyLime.copy(alpha = 0.22f)
                                answered && isChosen && !isRight -> PyCoral.copy(alpha = 0.22f)
                                else -> PyBgSecondary
                            }
                            val border = when {
                                answered && isRight -> PyLime
                                answered && isChosen && !isRight -> PyCoral
                                else -> PyDivider
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(1.5.dp, border, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !answered) {
                                        selected = idx
                                        answered = true
                                        onSubmit(idx == challenge.correctIndex, challenge.xpReward) { earned ->
                                            xpAwarded = earned
                                        }
                                    }
                                    .padding(14.dp),
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodyLarge.copy(color = PyTextMain))
                            }
                        }
                    }

                    if (answered) {
                        val ok = selected == challenge.correctIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (ok) PyLime.copy(alpha = 0.14f) else PyCoral.copy(alpha = 0.14f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                null,
                                tint = if (ok) PyLime else PyCoral,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = when {
                                        ok && xpAwarded > 0 -> "Level Cleared! +$xpAwarded XP"
                                        ok -> "Spot on! (XP already claimed)"
                                        else -> "Close! Here's why:"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (ok) PyLime else PyCoral),
                                )
                                Text(challenge.explanation, style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain))
                            }
                        }

                        PyQuestButton(
                            text = if (ok) "Back to Arcade" else "Try Again",
                            containerColor = if (ok) PyLime else PyAmber,
                            lipColor = if (ok) androidx.compose.ui.graphics.Color(0xFF6B9E44) else androidx.compose.ui.graphics.Color(0xFFB5760D),
                            onClick = {
                                if (ok) onBack() else {
                                    selected = -1
                                    answered = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

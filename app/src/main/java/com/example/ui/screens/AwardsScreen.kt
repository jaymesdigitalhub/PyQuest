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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.ShareCardGenerator
import com.example.data.curriculum.pyQuestAchievements
import com.example.data.model.AchievementDef
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PyQuestButton
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import com.example.viewmodel.PyQuestUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun achievementIcon(id: String): ImageVector = when (id) {
    "first_steps" -> Icons.Rounded.RocketLaunch
    "python_explorer" -> Icons.Rounded.Explore
    "debugging_rookie" -> Icons.Rounded.BugReport
    "bug_hunter" -> Icons.Rounded.Verified
    "streak_master" -> Icons.Rounded.LocalFireDepartment
    "python_intermediate" -> Icons.Rounded.Code
    "python_advanced" -> Icons.Rounded.AutoAwesome
    "flask_explorer" -> Icons.Rounded.Public
    else -> Icons.Rounded.EmojiEvents
}

@Composable
fun AwardsScreen(
    state: PyQuestUiState,
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<AchievementDef?>(null) }
    val earnedCount = state.achievements.size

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
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                Text("Awards", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "$earnedCount of ${pyQuestAchievements.size} achievements unlocked • Tap any badge for details",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        items(pyQuestAchievements, key = { it.id }) { ach ->
            val earnedEntity = state.achievements[ach.id]
            val earned = earnedEntity != null

            DeepNeuCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 880.dp)
                    .clickable { selected = ach }
                    .testTag("award_${ach.id}"),
                borderColor = if (earned) ach.accent.copy(alpha = 0.7f) else PyDivider,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (earned) 1f else 0.55f)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (earned) ach.accent else PyBgSecondary)
                            .border(2.dp, if (earned) ach.accent else PyDivider, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (earned) achievementIcon(ach.id) else Icons.Rounded.Lock,
                            contentDescription = ach.name,
                            tint = if (earned) PyBgSecondary else PyTextMuted,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = ach.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (earned) PyTextMain else PyTextMuted,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                        Text(
                            text = ach.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = if (earned) "Unlocked • +${ach.xpReward} XP" else ach.requirement,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (earned) ach.accent else PyTextMuted,
                            ),
                        )
                    }
                }
            }
        }
    }

    val detail = selected
    if (detail != null) {
        val unlockedAt = state.achievements[detail.id]?.unlockedAt
        val earned = unlockedAt != null

        AlertDialog(
            onDismissRequest = { selected = null },
            containerColor = PyCardMain,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (earned) detail.accent else PyBgSecondary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (earned) achievementIcon(detail.id) else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (earned) PyBgSecondary else PyTextMuted,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                    Text(
                        text = detail.name,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(detail.description, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                    Text(
                        text = if (earned) {
                            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(unlockedAt))
                            "Earned on $dateStr • +${detail.xpReward} XP"
                        } else {
                            "Requirement: ${detail.requirement}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(color = if (earned) PyLime else PyAmber),
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                if (earned) {
                    PyQuestButton(
                        text = "Share Achievement",
                        containerColor = detail.accent,
                        lipColor = PyBgSecondary,
                        onClick = {
                            ShareCardGenerator.shareAchievement(
                                context = context,
                                achievement = detail,
                                playerNickname = state.profile?.nickname ?: "Coder",
                                unlockedAtMillis = unlockedAt,
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("share_achievement_btn"),
                    )
                } else {
                    PyQuestButton(
                        text = "Close",
                        onClick = { selected = null },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            dismissButton = {
                if (earned) {
                    TextButton(onClick = { selected = null }, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Share, null, tint = PyTextMuted, modifier = Modifier.size(16.dp))
                            Text("Close", color = PyTextMuted)
                        }
                    }
                }
            },
        )
    }
}

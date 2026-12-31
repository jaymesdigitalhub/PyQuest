package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.calculateLevelInfo
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.SolidActionCard
import com.example.ui.components.SolidProgressBar
import com.example.ui.components.StreakFlameBadge
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import com.example.viewmodel.PyQuestUiState

// Derived solid darker tones from PyQuest Coral and Lavender for crisp white-text action cards
private val LearnCardSolid = Color(0xFFC4553E)
private val LearnCardLip = Color(0xFF8C3625)
private val PlayCardSolid = Color(0xFF724AC4)
private val PlayCardLip = Color(0xFF4F2E91)

@Composable
fun HomeScreen(
    state: PyQuestUiState,
    onOpenLearn: () -> Unit,
    onOpenPlay: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val profile = state.profile
    val nickname = profile?.nickname ?: "Coder"
    val totalXp = profile?.totalXp ?: 0
    val streak = profile?.currentStreak ?: 0
    val levelInfo = calculateLevelInfo(totalXp)
    val questDef = state.dailyQuestDef
    val questProgress = state.dailyQuestState?.progress ?: 0
    val questDone = state.dailyQuestState?.completed == true

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp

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
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenProfile)
                            .padding(end = 6.dp)
                            .testTag("home_profile_header"),
                    ) {
                        PlayerAvatar(
                            avatarId = profile?.avatarId ?: "masc_1",
                            size = 48.dp,
                            borderColor = PyAmber,
                        )
                        Column {
                            Text(
                                text = "Hi, $nickname!",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = PyTextMain,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                            )
                            Text(
                                text = "Ready to level up Python?",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StreakFlameBadge(streak = streak)
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_settings_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                tint = PyTextMain,
                            )
                        }
                    }
                }
            }

            // Level & XP Banner
            item {
                DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PyAmber),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${levelInfo.level}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = PyBgSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Level ${levelInfo.level}",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = "${levelInfo.xpIntoLevel} / ${levelInfo.xpNeededForNext} XP to Level ${levelInfo.level + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PyBgSecondary)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Bolt, null, tint = PyAmber, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "$totalXp XP",
                                    style = MaterialTheme.typography.labelLarge.copy(color = PyAmber),
                                )
                            }
                        }
                        SolidProgressBar(
                            progress = levelInfo.progressFraction,
                            color = PyAmber,
                            height = 12.dp,
                        )
                    }
                }
            }

            // Compact Player Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HomeStatChip(
                        label = "Streak",
                        value = "$streak d",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = PyCoral,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatChip(
                        label = "Progress",
                        value = "${(state.overallProgressFraction * 100).toInt()}%",
                        icon = Icons.Rounded.TrendingUp,
                        accent = PyLime,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatChip(
                        label = "Lessons",
                        value = "${state.completedLessonsCount}/${state.totalLessonsCount}",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = PyLavender,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Two Main Solid Accent Action Cards (white text, distinct visual identities)
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        LearnHeroCard(onOpenLearn, Modifier.weight(1f))
                        PlayHeroCard(onOpenPlay, Modifier.weight(1f))
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        LearnHeroCard(onOpenLearn, Modifier.fillMaxWidth())
                        PlayHeroCard(onOpenPlay, Modifier.fillMaxWidth())
                    }
                }
            }

            // Daily Quest Card (no gradient background!)
            item {
                DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (questDone) PyLime.copy(alpha = 0.2f) else PyAmber.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (questDone) Icons.Rounded.CheckCircle else Icons.Rounded.TrackChanges,
                                        contentDescription = null,
                                        tint = if (questDone) PyLime else PyAmber,
                                    )
                                }
                                Column {
                                    Text(
                                        text = "DAILY QUEST",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (questDone) PyLime else PyAmber,
                                            fontWeight = FontWeight.ExtraBold,
                                        ),
                                    )
                                    Text(
                                        text = questDef.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PyBgSecondary)
                                    .border(1.dp, if (questDone) PyLime else PyAmber, RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = if (questDone) "Done" else "+${questDef.xpReward} XP",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (questDone) PyLime else PyAmber,
                                    ),
                                )
                            }
                        }

                        Text(
                            text = questDef.description,
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SolidProgressBar(
                                progress = questProgress.toFloat() / questDef.targetCount.toFloat(),
                                color = if (questDone) PyLime else PyAmber,
                                height = 10.dp,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "$questProgress/${questDef.targetCount}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PyTextMain,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeStatChip(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    DeepNeuCard(modifier = modifier, cornerRadius = 18.dp, elevationDp = 5.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = PyTextMain),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun LearnHeroCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    SolidActionCard(
        containerColor = LearnCardSolid,
        lipColor = LearnCardLip,
        onClick = onClick,
        modifier = modifier.testTag("home_learn_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "15 CHAPTERS • ROADMAP",
                    style = MaterialTheme.typography.labelSmall.copy(color = PyTextMain.copy(alpha = 0.85f)),
                )
                Text(
                    text = "Learn Python",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = PyTextMain,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
                Text(
                    text = "Structured lessons from basics to Flask",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain.copy(alpha = 0.9f)),
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PyBgSecondary.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = "Open Learn Roadmap",
                    tint = PyTextMain,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun PlayHeroCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    SolidActionCard(
        containerColor = PlayCardSolid,
        lipColor = PlayCardLip,
        onClick = onClick,
        modifier = modifier.testTag("home_play_card"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "5 GAMES • ARCADE",
                    style = MaterialTheme.typography.labelSmall.copy(color = PyTextMain.copy(alpha = 0.85f)),
                )
                Text(
                    text = "Play & Practise",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = PyTextMain,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
                Text(
                    text = "Debug challenges, quizzes & output sprints",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PyTextMain.copy(alpha = 0.9f)),
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PyBgSecondary.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsEsports,
                    contentDescription = "Open Play Arcade",
                    tint = PyTextMain,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

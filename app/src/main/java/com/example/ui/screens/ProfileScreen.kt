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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.pyQuestAchievements
import com.example.data.model.PyQuestAvatars
import com.example.data.model.calculateLevelInfo
import com.example.ui.components.DeepNeuCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PyQuestButton
import com.example.ui.components.SoftNeuCard
import com.example.ui.components.SolidProgressBar
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted
import com.example.viewmodel.PyQuestUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ProfileScreen(
    state: PyQuestUiState,
    onBackToHome: () -> Unit,
    onSaveProfile: (nickname: String, avatarId: String) -> Unit,
    onOpenSettings: () -> Unit,
    bottomPadding: Dp,
) {
    val profile = state.profile
    val levelInfo = calculateLevelInfo(profile?.totalXp ?: 0)
    var editing by remember { mutableStateOf(false) }
    var draftName by remember(profile?.nickname) { mutableStateOf(profile?.nickname ?: "Coder") }
    var draftAvatar by remember(profile?.avatarId) { mutableStateOf(profile?.avatarId ?: PyQuestAvatars.first().id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomPadding + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Bar with required top-left back arrow returning to Home
        item {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToHome, modifier = Modifier.testTag("profile_back_home_btn")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Home", tint = PyTextMain)
                    }
                    Text("Profile", style = MaterialTheme.typography.headlineMedium)
                }
                Row {
                    IconButton(onClick = { editing = !editing }, modifier = Modifier.testTag("profile_edit_btn")) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit Profile", tint = PyAmber)
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("profile_settings_btn")) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = PyTextMain)
                    }
                }
            }
        }

        // Identity Card (Soft Neumorphism)
        item {
            SoftNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PlayerAvatar(
                        avatarId = if (editing) draftAvatar else (profile?.avatarId ?: "masc_1"),
                        size = 98.dp,
                        borderColor = PyAmber,
                        borderWidth = 3.5.dp,
                    )
                    Text(
                        text = profile?.nickname ?: "Coder",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                        text = "Level ${levelInfo.level}  •  ${profile?.totalXp ?: 0} Total XP",
                        style = MaterialTheme.typography.titleMedium.copy(color = PyAmber),
                    )
                    SolidProgressBar(
                        progress = levelInfo.progressFraction,
                        color = PyAmber,
                        height = 10.dp,
                        modifier = Modifier.fillMaxWidth(0.75f),
                    )
                }
            }
        }

        // Soft Neumorphic Edit Profile Section
        if (editing) {
            item {
                SoftNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text("Edit Local Profile", style = MaterialTheme.typography.titleLarge.copy(color = PyAmber))
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 18) draftName = it },
                            label = { Text("Nickname", color = PyTextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PyBgSecondary,
                                unfocusedContainerColor = PyBgSecondary,
                                focusedBorderColor = PyAmber,
                                unfocusedBorderColor = PyDivider,
                                focusedTextColor = PyTextMain,
                                unfocusedTextColor = PyTextMain,
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            PyQuestAvatars.forEach { avatar ->
                                val selected = avatar.id == draftAvatar
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { draftAvatar = avatar.id }
                                        .padding(2.dp),
                                ) {
                                    PlayerAvatar(
                                        avatarId = avatar.id,
                                        size = 58.dp,
                                        borderColor = if (selected) avatar.accent else PyDivider,
                                        borderWidth = if (selected) 3.dp else 1.5.dp,
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            null,
                                            tint = avatar.accent,
                                            modifier = Modifier.size(18.dp).align(Alignment.BottomEnd).clip(CircleShape).background(PyBgSecondary),
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PyQuestButton(
                                text = "Cancel",
                                containerColor = PyBgSecondary,
                                contentColor = PyTextMain,
                                lipColor = PyDivider,
                                onClick = { editing = false },
                                modifier = Modifier.weight(1f),
                            )
                            PyQuestButton(
                                text = "Save",
                                enabled = draftName.trim().length >= 2,
                                containerColor = PyLime,
                                lipColor = androidx.compose.ui.graphics.Color(0xFF6B9E44),
                                onClick = {
                                    onSaveProfile(draftName.trim(), draftAvatar)
                                    editing = false
                                },
                                modifier = Modifier.weight(1f).testTag("profile_save_btn"),
                            )
                        }
                    }
                }
            }
        }

        // Complete Stats Grid
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileStatTile("Current Streak", "${profile?.currentStreak ?: 0} days", PyCoral, Modifier.weight(1f))
                    ProfileStatTile("Lessons Done", "${state.completedLessonsCount}/${state.totalLessonsCount}", PyLime, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileStatTile("Games Cleared", "${state.completedGamesCount}", PyLavender, Modifier.weight(1f))
                    ProfileStatTile("Accuracy", "${state.learningAccuracyPercent}%", PyAmber, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileStatTile("Achievements", "${state.achievements.size}/${pyQuestAchievements.size}", PyAmber, Modifier.weight(1f))
                    ProfileStatTile("Longest Streak", "${profile?.longestStreak ?: 0} days", PyCoral, Modifier.weight(1f))
                }
            }
        }

        // 7-day Streak History Strip
        item {
            val activeDates = state.streakDays.map { it.dateIso }.toSet()
            val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
            val last7 = (6 downTo 0).map { offset ->
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -offset)
                dayFmt.format(cal.time) to activeDates.contains(isoFmt.format(cal.time))
            }

            DeepNeuCard(modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.LocalFireDepartment, null, tint = PyCoral, modifier = Modifier.size(20.dp))
                        Text("Streak History (Last 7 Days)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        last7.forEach { (label, active) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (active) PyCoral else PyBgSecondary)
                                        .border(1.dp, if (active) PyCoral else PyDivider, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (active) {
                                        Icon(Icons.Rounded.LocalFireDepartment, null, tint = PyBgSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = if (active) PyTextMain else PyTextMuted))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    DeepNeuCard(modifier = modifier, cornerRadius = 18.dp, elevationDp = 5.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.ExtraBold))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

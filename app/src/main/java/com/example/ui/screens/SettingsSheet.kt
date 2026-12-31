package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.UserSettings
import com.example.ui.components.PyQuestButton
import com.example.ui.components.SlidingCircleToggle
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyCardMain
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyDivider
import com.example.ui.theme.PyTextMain
import com.example.ui.theme.PyTextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: UserSettings,
    onSoundEffectsChange: (Boolean) -> Unit,
    onBackgroundMusicChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onDailyRemindersChange: (Boolean) -> Unit,
    onResetAllData: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmReset by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PyCardMain,
        contentColor = PyTextMain,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 22.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            )

            // No light/dark theme toggle per PyQuest spec!
            SettingToggleRow(
                title = "Sound effects",
                subtitle = "Chimes for level completion & achievements (never for correct answers)",
                checked = settings.soundEffects,
                onCheckedChange = onSoundEffectsChange,
                tag = "toggle_sound",
            )
            SettingToggleRow(
                title = "Background music",
                subtitle = "Gentle ambient study tones (off by default)",
                checked = settings.backgroundMusic,
                onCheckedChange = onBackgroundMusicChange,
                tag = "toggle_music",
            )
            SettingToggleRow(
                title = "Notifications",
                subtitle = "Allow achievement & streak status alerts",
                checked = settings.notifications,
                onCheckedChange = onNotificationsChange,
                tag = "toggle_notifications",
            )
            SettingToggleRow(
                title = "Daily reminders",
                subtitle = "Keep your flame streak going each day",
                checked = settings.dailyReminders,
                onCheckedChange = onDailyRemindersChange,
                tag = "toggle_reminders",
            )

            Spacer(Modifier.height(4.dp))
            PyQuestButton(
                text = "Reset Local Progress",
                containerColor = PyBgSecondary,
                contentColor = PyCoral,
                lipColor = PyDivider,
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth().testTag("settings_reset_btn"),
            )

            // Creator credit ONLY at bottom of Settings per spec
            Text(
                text = "Created with care by Jaymes",
                style = MaterialTheme.typography.labelMedium.copy(color = PyTextMuted),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
            )
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = PyCardMain,
            title = { Text("Reset all local data?", color = PyTextMain) },
            text = {
                Text(
                    "This will permanently delete your profile, XP, streaks, completed lessons, game scores, and achievements on this device.",
                    color = PyTextMuted,
                )
            },
            confirmButton = {
                PyQuestButton(
                    text = "Yes, Reset Everything",
                    containerColor = PyCoral,
                    lipColor = Color(0xFFB54833),
                    onClick = {
                        confirmReset = false
                        onResetAllData()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("confirm_reset_btn"),
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel", color = PyTextMuted)
                }
            },
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PyBgSecondary)
            .border(1.dp, PyDivider, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(subtitle, style = MaterialTheme.typography.labelSmall)
        }
        SlidingCircleToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

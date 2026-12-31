package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.PyQuestAvatars
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PyQuestButton
import com.example.ui.components.PythonTwoSnakesLogo
import com.example.ui.components.SoftNeuCard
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
fun OnboardingScreen(onComplete: (nickname: String, avatarId: String) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var nickname by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf(PyQuestAvatars.first().id) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PyBgMain)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AnimatedContent(targetState = step, label = "onboardingStep") { currentStep ->
                if (currentStep == 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PythonTwoSnakesLogo(modifier = Modifier.size(92.dp))
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "Welcome to PyQuest",
                            style = MaterialTheme.typography.headlineLarge,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Master Python offline through bite-sized lessons, debugging quests, and mini-games.",
                            style = MaterialTheme.typography.bodyLarge.copy(color = PyTextMuted),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(26.dp))

                        SoftNeuCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                IntroFeatureRow(Icons.Rounded.Code, PyAmber, "15 Chapters", "From print() to Flask web apps")
                                IntroFeatureRow(Icons.Rounded.AutoAwesome, PyLime, "Learn • Practise • Assess", "Pass at 80% to unlock next lessons")
                                IntroFeatureRow(Icons.Rounded.EmojiEvents, PyLavender, "100% Local & Private", "No account needed — progress saves on device")
                            }
                        }

                        Spacer(Modifier.height(30.dp))
                        PyQuestButton(
                            text = "Create Local Profile",
                            onClick = { step = 1 },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_next_btn"),
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Choose Your Coder Identity",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Pick a nickname and avatar. Stored strictly on this device.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(24.dp))

                        PlayerAvatar(
                            avatarId = selectedAvatarId,
                            size = 112.dp,
                            borderColor = PyAmber,
                            borderWidth = 4.dp,
                        )

                        Spacer(Modifier.height(24.dp))

                        SoftNeuCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Text(
                                    text = "Nickname",
                                    style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
                                )
                                OutlinedTextField(
                                    value = nickname,
                                    onValueChange = { if (it.length <= 18) nickname = it },
                                    placeholder = { Text("e.g. Alex, PyWizard...", color = PyTextMuted) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = PyBgSecondary,
                                        unfocusedContainerColor = PyBgSecondary,
                                        focusedBorderColor = PyAmber,
                                        unfocusedBorderColor = PyDivider,
                                        focusedTextColor = PyTextMain,
                                        unfocusedTextColor = PyTextMain,
                                        cursorColor = PyAmber,
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("onboarding_nickname_input"),
                                )

                                Text(
                                    text = "Select Avatar",
                                    style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    PyQuestAvatars.forEach { avatar ->
                                        val selected = avatar.id == selectedAvatarId
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { selectedAvatarId = avatar.id }
                                                .padding(4.dp)
                                                .testTag("avatar_${avatar.id}"),
                                        ) {
                                            Box {
                                                PlayerAvatar(
                                                    avatarId = avatar.id,
                                                    size = 64.dp,
                                                    borderColor = if (selected) avatar.accent else PyDivider,
                                                    borderWidth = if (selected) 3.dp else 1.5.dp,
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = avatar.accent,
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .align(Alignment.BottomEnd)
                                                            .clip(CircleShape)
                                                            .background(PyBgSecondary),
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = avatar.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (selected) avatar.accent else PyTextMuted,
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(26.dp))
                        PyQuestButton(
                            text = "Start PyQuest!",
                            enabled = nickname.trim().length >= 2,
                            containerColor = PyLime,
                            lipColor = Color(0xFF6B9E44),
                            onClick = { onComplete(nickname.trim(), selectedAvatarId) },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_finish_btn"),
                        )
                        Spacer(Modifier.height(10.dp))
                        if (nickname.trim().length < 2) {
                            Text(
                                text = "Enter at least 2 characters for your nickname",
                                style = MaterialTheme.typography.labelSmall.copy(color = PyCoral),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroFeatureRow(icon: ImageVector, color: Color, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(color.copy(alpha = 0.16f))
                .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        }
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

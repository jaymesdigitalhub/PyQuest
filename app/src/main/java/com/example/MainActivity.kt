package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NavTab
import com.example.ui.components.DesktopNavRail
import com.example.ui.components.LiquidBottomNav
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.AwardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.PlaySessionScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsBottomSheet
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyBgMain
import com.example.ui.theme.PyBgSecondary
import com.example.ui.theme.PyQuestTheme
import com.example.ui.theme.PyTextMain
import com.example.viewmodel.ActiveRoute
import com.example.viewmodel.PyQuestViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: PyQuestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PyQuestTheme {
                PyQuestApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun PyQuestApp(viewModel: PyQuestViewModel) {
    val splashFinished by viewModel.splashFinished.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val route by viewModel.route.collectAsStateWithLifecycle()
    val settingsOpen by viewModel.settingsOpen.collectAsStateWithLifecycle()
    val lockedPrompt by viewModel.lockedLessonPrompt.collectAsStateWithLifecycle()
    val assessmentResult by viewModel.lastAssessmentResult.collectAsStateWithLifecycle()
    val toast by viewModel.bannerToast.collectAsStateWithLifecycle()

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2600)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(PyBgMain)) {
        when {
            !splashFinished || state.isLoading -> {
                SplashScreen(onFinished = viewModel::finishSplash)
            }
            state.profile?.onboardingCompleted != true -> {
                OnboardingScreen(onComplete = viewModel::completeOnboarding)
            }
            else -> {
                when (val currentRoute = route) {
                    is ActiveRoute.LessonDetail -> {
                        val prog = state.lessonProgress[currentRoute.lessonId]
                        LessonDetailScreen(
                            lessonId = currentRoute.lessonId,
                            isCompleted = prog?.isCompleted == true,
                            practiceCompleted = prog?.practiceCompleted == true,
                            onBack = viewModel::navigateBack,
                            onOpenPractice = viewModel::openPractice,
                            onOpenAssessment = viewModel::openAssessment,
                        )
                    }
                    is ActiveRoute.Practice -> {
                        PracticeScreen(
                            lessonId = currentRoute.lessonId,
                            onBack = viewModel::navigateBack,
                            onRecordAnswer = viewModel::recordPracticeAnswer,
                            onSessionFinished = viewModel::finishPracticeSession,
                            onProceedToAssessment = viewModel::openAssessment,
                        )
                    }
                    is ActiveRoute.Assessment -> {
                        AssessmentScreen(
                            lessonId = currentRoute.lessonId,
                            isSkipAhead = currentRoute.isSkipAhead,
                            questions = currentRoute.questions,
                            submitResult = assessmentResult,
                            onBack = viewModel::navigateBack,
                            onSubmit = { score, total ->
                                viewModel.submitAssessment(
                                    lessonId = currentRoute.lessonId,
                                    score = score,
                                    total = total,
                                    isSkipAhead = currentRoute.isSkipAhead,
                                )
                            },
                            onRetry = {
                                if (currentRoute.isSkipAhead) {
                                    com.example.data.curriculum.CurriculumRegistry.getLesson(currentRoute.lessonId)
                                        ?.let(viewModel::startSkipAheadAssessment)
                                } else {
                                    viewModel.openAssessment(currentRoute.lessonId)
                                }
                            },
                            onReturnToRoadmap = viewModel::returnToRoadmap,
                        )
                    }
                    is ActiveRoute.PlaySession -> {
                        PlaySessionScreen(
                            mode = currentRoute.mode,
                            challengeId = currentRoute.challengeId,
                            alreadyCleared = state.gameProgress[currentRoute.challengeId]?.completed == true,
                            onBack = viewModel::navigateBack,
                            onSubmit = { ok, xp, onXp ->
                                viewModel.submitPlayChallenge(currentRoute.mode, currentRoute.challengeId, ok, xp, onXp)
                            },
                        )
                    }
                    ActiveRoute.MainTabs -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useDesktopRail = maxWidth >= 720.dp
                            val bottomInset = if (useDesktopRail) 16.dp else 108.dp

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (useDesktopRail) {
                                    DesktopNavRail(
                                        activeTab = state.activeTab,
                                        onSelectTab = viewModel::selectTab,
                                        onOpenSettings = viewModel::openSettings,
                                    )
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    when (state.activeTab) {
                                        NavTab.HOME -> HomeScreen(
                                            state = state,
                                            onOpenLearn = { viewModel.selectTab(NavTab.LEARN) },
                                            onOpenPlay = { viewModel.selectTab(NavTab.PLAY) },
                                            onOpenProfile = { viewModel.selectTab(NavTab.PROFILE) },
                                            onOpenSettings = viewModel::openSettings,
                                            bottomPadding = bottomInset,
                                        )
                                        NavTab.LEARN -> LearnScreen(
                                            state = state,
                                            lockedLessonPrompt = lockedPrompt,
                                            onLessonClick = viewModel::openLesson,
                                            onDismissLockedPrompt = viewModel::dismissLockedPrompt,
                                            onStartSkipAhead = viewModel::startSkipAheadAssessment,
                                            bottomPadding = bottomInset,
                                        )
                                        NavTab.PLAY -> PlayScreen(
                                            state = state,
                                            onOpenChallenge = viewModel::openPlayChallenge,
                                            bottomPadding = bottomInset,
                                        )
                                        NavTab.AWARDS -> AwardsScreen(
                                            state = state,
                                            bottomPadding = bottomInset,
                                        )
                                        NavTab.PROFILE -> ProfileScreen(
                                            state = state,
                                            onBackToHome = { viewModel.selectTab(NavTab.HOME) },
                                            onSaveProfile = viewModel::updateProfile,
                                            onOpenSettings = viewModel::openSettings,
                                            bottomPadding = bottomInset,
                                        )
                                    }

                                    if (!useDesktopRail) {
                                        LiquidBottomNav(
                                            activeTab = state.activeTab,
                                            onSelectTab = viewModel::selectTab,
                                            modifier = Modifier.align(Alignment.BottomCenter),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Settings bottom sheet
        if (settingsOpen) {
            SettingsBottomSheet(
                settings = state.settings,
                onSoundEffectsChange = viewModel::setSoundEffects,
                onBackgroundMusicChange = viewModel::setBackgroundMusic,
                onNotificationsChange = viewModel::setNotifications,
                onDailyRemindersChange = viewModel::setDailyReminders,
                onResetAllData = viewModel::resetAllData,
                onDismiss = viewModel::closeSettings,
            )
        }

        // Floating toast notification banner
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp, start = 20.dp, end = 20.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PyBgSecondary)
                    .border(1.5.dp, PyAmber, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = toast.orEmpty(),
                    style = MaterialTheme.typography.labelLarge.copy(color = PyTextMain),
                )
            }
        }
    }
}

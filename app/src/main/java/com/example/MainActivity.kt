package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BottomNavTab
import com.example.ui.FocusViewModel
import com.example.ui.components.FocusNeetBrandLogo
import com.example.ui.components.FocusShieldOverlay
import com.example.ui.components.StrictModeChallengeDialog
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShieldScreen
import com.example.ui.screens.SyllabusSettingsScreen
import com.example.ui.screens.SyllabusSubTab
import com.example.ui.theme.FocusNeetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val app = application as FocusNeetApplication
        setContent {
            val viewModel: FocusViewModel = viewModel(
                factory = FocusViewModel.Factory(app.repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.preferences.darkMode) {
                if (uiState.preferences.darkMode) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT,
                        ),
                    )
                }
            }

            FocusNeetTheme(darkTheme = uiState.preferences.darkMode) {
                FocusNeetRoot(
                    viewModel = viewModel,
                )
            }
        }
    }
}

@Composable
private fun FocusNeetRoot(
    viewModel: FocusViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var syllabusSubTab by remember { mutableStateOf(SyllabusSubTab.SYLLABUS) }

    // Toast feedback via Material Snackbar
    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    // Handle back navigation between tabs cleanly
    BackHandler(enabled = state.shieldOverlay.isVisible) {
        viewModel.dismissShieldOverlay()
    }
    BackHandler(enabled = !state.shieldOverlay.isVisible && state.currentTab != BottomNavTab.HOME) {
        viewModel.selectTab(BottomNavTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        actionColor = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 4.dp,
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        header = {
                            Box(modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)) {
                                FocusNeetBrandLogo(size = 38.dp)
                            }
                        },
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0.dp)),
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                            )
                        }
                    }
                }

                Crossfade(
                    targetState = state.currentTab,
                    animationSpec = tween(durationMillis = 200),
                    label = "tab_crossfade",
                    modifier = Modifier.weight(1f),
                ) { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> HomeScreen(
                            state = state,
                            onNavigateToSettings = {
                                syllabusSubTab = SyllabusSubTab.SETTINGS
                                viewModel.selectTab(BottomNavTab.SYLLABUS)
                            },
                            onNavigateToShield = { viewModel.selectTab(BottomNavTab.SHIELD) },
                            onSelectMode = viewModel::selectTimerMode,
                            onSelectPomodoroPreset = viewModel::setPomodoroPreset,
                            onSetDeepFocusMinutes = viewModel::setDeepFocusMinutes,
                            onSelectSubject = viewModel::selectSubject,
                            onSelectChemistryBranch = viewModel::selectChemistryBranch,
                            onUpdateTopicTag = viewModel::updateTopicTag,
                            onToggleStrictMode = viewModel::toggleStrictMode,
                            onSelectAmbientSound = viewModel::selectAmbientSound,
                            onStartOrResume = viewModel::startOrResumeTimer,
                            onPause = viewModel::requestPauseTimer,
                            onStopOrSave = viewModel::requestStopOrSaveTimer,
                            onAddTask = viewModel::addTask,
                            onToggleTask = viewModel::toggleTask,
                            onDeleteTask = viewModel::deleteTask,
                        )

                        BottomNavTab.SHIELD -> ShieldScreen(
                            state = state,
                            onSetAppBlocked = viewModel::setAppBlocked,
                            onSetCategoryBlocked = viewModel::setCategoryBlocked,
                            onToggleSchedule = viewModel::toggleSchedule,
                            onAddSchedule = viewModel::addSchedule,
                            onDeleteSchedule = viewModel::deleteSchedule,
                            onSimulateBlockedApp = viewModel::simulateBlockedAppLaunch,
                        )

                        BottomNavTab.ANALYTICS -> AnalyticsScreen(state = state)

                        BottomNavTab.SYLLABUS -> SyllabusSettingsScreen(
                            state = state,
                            activeSubTab = syllabusSubTab,
                            onSelectSubTab = { syllabusSubTab = it },
                            onCycleChapterStatus = viewModel::cycleChapterStatus,
                            onUpdateExamDate = viewModel::updateExamDate,
                            onUpdateDailyGoalMinutes = viewModel::updateDailyGoalMinutes,
                            onSelectPomodoroPreset = viewModel::setPomodoroPreset,
                            onUpdateStrictChallengeType = viewModel::updateStrictChallengeType,
                            onUpdateDarkMode = viewModel::updateDarkMode,
                            onResetData = viewModel::resetAllStudyData,
                            onRestoreDemoData = viewModel::restoreDemoData,
                        )
                    }
                }
            }
        }

        // Strict Mode unlock challenge modal
        StrictModeChallengeDialog(
            state = state.strictChallenge,
            onSolved = viewModel::completeStrictChallenge,
            onDismiss = viewModel::dismissStrictChallenge,
        )

        // Full-screen simulated Focus Shield blocking overlay
        FocusShieldOverlay(
            state = state.shieldOverlay,
            onReturnToStudy = viewModel::dismissShieldOverlay,
        )
    }
}

private fun tabIcon(tab: BottomNavTab, selected: Boolean) = when (tab) {
    BottomNavTab.HOME -> if (selected) Icons.Rounded.Timer else Icons.Outlined.Timer
    BottomNavTab.SHIELD -> if (selected) Icons.Rounded.Shield else Icons.Outlined.Shield
    BottomNavTab.ANALYTICS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
    BottomNavTab.SYLLABUS -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
}

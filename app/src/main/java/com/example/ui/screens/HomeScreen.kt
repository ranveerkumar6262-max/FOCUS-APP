package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AmbientSound
import com.example.data.ChemistryBranch
import com.example.data.DateUtils
import com.example.data.NeetSubject
import com.example.data.StudyTaskEntity
import com.example.data.TimerMode
import com.example.ui.FocusUiState
import com.example.ui.TimerState
import com.example.ui.components.FocusNeetBrandLogo
import com.example.ui.components.NeetCountdownBanner
import com.example.ui.components.SubjectDotBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    DONE("Done"),
}

@Composable
fun HomeScreen(
    state: FocusUiState,
    onNavigateToSettings: () -> Unit,
    onNavigateToShield: () -> Unit,
    onSelectMode: (TimerMode) -> Unit,
    onSelectPomodoroPreset: (Int, Int) -> Unit,
    onSetDeepFocusMinutes: (Int) -> Unit,
    onSelectSubject: (NeetSubject) -> Unit,
    onSelectChemistryBranch: (ChemistryBranch) -> Unit,
    onUpdateTopicTag: (String) -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onSelectAmbientSound: (AmbientSound) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onStopOrSave: () -> Unit,
    onAddTask: (String, NeetSubject, String?) -> Unit,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    var taskFilter by remember { mutableStateOf(TaskFilter.ALL) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    val filteredTasks = remember(state.tasks, taskFilter) {
        when (taskFilter) {
            TaskFilter.ALL -> state.tasks
            TaskFilter.PENDING -> state.tasks.filter { !it.isCompleted }
            TaskFilter.DONE -> state.tasks.filter { it.isCompleted }
        }
    }

    val completedTaskCount = remember(state.tasks) { state.tasks.count { it.isCompleted } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Brand Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FocusNeetBrandLogo(size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FocusNEET",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Today · ${DateUtils.formatHoursMinutes(state.todayMinutes)} of ${DateUtils.formatHoursMinutes(state.preferences.dailyGoalMinutes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Active Shield pill shortcut
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onNavigateToShield)
                            .testTag("header_shield_badge"),
                        color = if (state.isFocusShieldActive) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "Focus Shield status",
                                tint = if (state.isFocusShieldActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isFocusShieldActive) "Shield On" else "${state.blockedAppsCount} Blocked",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (state.isFocusShieldActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Live NEET Countdown Banner
            item(key = "countdown") {
                NeetCountdownBanner(
                    examDateMillis = state.preferences.neetExamDateMillis,
                    nowMillis = state.countdownNowMillis,
                    streakDays = state.streakDays,
                    onClick = onNavigateToSettings,
                )
            }

            // Main Focus Timer Card
            item(key = "timer_card") {
                FocusTimerCard(
                    timer = state.timer,
                    onSelectMode = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectMode(it)
                    },
                    onSelectPomodoroPreset = { w, b ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectPomodoroPreset(w, b)
                    },
                    onSetDeepFocusMinutes = onSetDeepFocusMinutes,
                    onStartOrResume = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartOrResume()
                    },
                    onPause = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPause()
                    },
                    onStopOrSave = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStopOrSave()
                    },
                )
            }

            // Session Settings Card (Subject, Topic, Strict Mode, Ambient Sound)
            item(key = "session_config") {
                SessionConfigCard(
                    timer = state.timer,
                    onSelectSubject = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectSubject(it)
                    },
                    onSelectChemistryBranch = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectChemistryBranch(it)
                    },
                    onUpdateTopicTag = onUpdateTopicTag,
                    onToggleStrictMode = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleStrictMode(it)
                    },
                    onSelectAmbientSound = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectAmbientSound(it)
                    },
                )
            }

            // Daily To-Do List Header
            item(key = "todo_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Daily Study Checklist",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "$completedTaskCount of ${state.tasks.size} tasks completed today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = { showAddTaskDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_task_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Task")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TaskFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = taskFilter == filter,
                                onClick = { taskFilter = filter },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag("task_filter_${filter.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item(key = "empty_tasks") {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "All clear here!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Add a subject-tagged target like \"Solve 50 MCQs of Optics\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(items = filteredTasks, key = { it.id }) { task ->
                    StudyTaskRow(
                        task = task,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleTask(task)
                        },
                        onDelete = { onDeleteTask(task.id) },
                    )
                }
            }

            item(key = "home_bottom_spacer") {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            defaultSubject = state.timer.selectedSubject,
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, subject, branch ->
                onAddTask(title, subject, branch)
                showAddTaskDialog = false
            },
        )
    }
}

@Composable
private fun FocusTimerCard(
    timer: TimerState,
    onSelectMode: (TimerMode) -> Unit,
    onSelectPomodoroPreset: (Int, Int) -> Unit,
    onSetDeepFocusMinutes: (Int) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onStopOrSave: () -> Unit,
) {
    val activeColor = when {
        timer.isBreakPhase -> MaterialTheme.colorScheme.secondary
        timer.strictModeEnabled && timer.isRunning -> MaterialTheme.colorScheme.tertiary
        else -> timer.selectedSubject.color
    }
    val animatedProgress by animateFloatAsState(
        targetValue = timer.progress,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "dial_progress",
    )

    val displaySeconds = if (timer.mode == TimerMode.STOPWATCH) timer.elapsedSeconds else timer.remainingSeconds

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (timer.isRunning && timer.strictModeEnabled) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                },
                RoundedCornerShape(26.dp),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            activeColor.copy(alpha = if (timer.isRunning) 0.14f else 0.08f),
                            Color.Transparent,
                        ),
                        radius = 700f,
                    )
                )
                .padding(horizontal = 18.dp, vertical = 20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Mode Segmented Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        TimerMode.entries.forEach { mode ->
                            val isSelected = timer.mode == mode
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                                label = "mode_bg",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bg)
                                    .clickable(enabled = !timer.isRunning) { onSelectMode(mode) }
                                    .testTag("mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Mode-specific duration presets
                AnimatedVisibility(visible = !timer.hasActiveSession && timer.mode != TimerMode.STOPWATCH) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (timer.mode == TimerMode.POMODORO) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(25 to 5, 50 to 10, 45 to 15).forEach { (w, b) ->
                                    val selected = timer.pomodoroWorkMinutes == w && timer.pomodoroBreakMinutes == b
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectPomodoroPreset(w, b) },
                                        label = { Text("$w / $b min") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        modifier = Modifier.testTag("pomo_${w}_$b"),
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Deep Focus Duration",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = DateUtils.formatHoursMinutes(timer.deepFocusMinutes),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Slider(
                                value = timer.deepFocusMinutes.toFloat(),
                                onValueChange = { onSetDeepFocusMinutes((it / 15f).roundToInt() * 15) },
                                valueRange = 60f..240f,
                                steps = 11,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("deep_focus_slider"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Precision Circular Progress Dial
                Box(
                    modifier = Modifier.size(240.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2f
                        val topLeft = Offset((size.width - radius * 2f) / 2f, (size.height - radius * 2f) / 2f)
                        val arcSize = Size(radius * 2f, radius * 2f)

                        // Subtle tick ring inside
                        val innerRadius = radius - 18.dp.toPx()
                        for (i in 0 until 60) {
                            val angleRad = (i * 6.0 - 90.0) * PI / 180.0
                            val isMajor = i % 5 == 0
                            val startR = innerRadius - if (isMajor) 7.dp.toPx() else 3.dp.toPx()
                            drawLine(
                                color = trackColor.copy(alpha = if (isMajor) 0.85f else 0.35f),
                                start = Offset(
                                    center.x + (startR * cos(angleRad)).toFloat(),
                                    center.y + (startR * sin(angleRad)).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (innerRadius * cos(angleRad)).toFloat(),
                                    center.y + (innerRadius * sin(angleRad)).toFloat(),
                                ),
                                strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Background track
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )

                        // Active progress sweep
                        val sweep = (animatedProgress * 360f).coerceAtLeast(if (timer.isRunning) 2f else 0f)
                        if (sweep > 0f) {
                            drawArc(
                                color = activeColor.copy(alpha = 0.25f),
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth + 8.dp.toPx(), cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = activeColor,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )
                            // Glowing tip dot
                            val tipRad = (-90.0 + sweep) * PI / 180.0
                            val tipX = center.x + (radius * cos(tipRad)).toFloat()
                            val tipY = center.y + (radius * sin(tipRad)).toFloat()
                            drawCircle(
                                color = Color.White,
                                radius = 4.5.dp.toPx(),
                                center = Offset(tipX, tipY),
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    ) {
                        SubjectDotBadge(
                            subject = timer.selectedSubject,
                            subBranch = if (timer.selectedSubject == NeetSubject.CHEMISTRY) {
                                timer.selectedChemistryBranch.label
                            } else null,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = DateUtils.formatTimerSeconds(displaySeconds),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = when {
                                timer.isBreakPhase -> "RECOVERY BREAK"
                                timer.isRunning && timer.strictModeEnabled -> "STRICT LOCK ON"
                                timer.isRunning -> "DEEP FOCUS"
                                timer.isPaused -> "PAUSED"
                                else -> if (timer.topicTag.isNotBlank()) timer.topicTag else "READY TO FOCUS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                timer.isRunning && timer.strictModeEnabled -> MaterialTheme.colorScheme.tertiary
                                timer.isBreakPhase -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Primary Action Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (timer.hasActiveSession) {
                        OutlinedButton(
                            onClick = onStopOrSave,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .weight(1f)
                                .testTag("timer_stop_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (timer.isBreakPhase) "Skip" else "Finish",
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    Button(
                        onClick = { if (timer.isRunning) onPause() else onStartOrResume() },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                timer.isRunning && timer.strictModeEnabled -> MaterialTheme.colorScheme.tertiary
                                timer.isRunning -> MaterialTheme.colorScheme.surfaceContainerHighest
                                else -> MaterialTheme.colorScheme.primary
                            },
                            contentColor = when {
                                timer.isRunning && timer.strictModeEnabled -> MaterialTheme.colorScheme.onTertiary
                                timer.isRunning -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onPrimary
                            },
                        ),
                        modifier = Modifier
                            .height(54.dp)
                            .weight(if (timer.hasActiveSession) 1.5f else 1f)
                            .testTag("timer_primary_button"),
                    ) {
                        Icon(
                            imageVector = when {
                                timer.isRunning && timer.strictModeEnabled -> Icons.Rounded.Lock
                                timer.isRunning -> Icons.Rounded.Pause
                                else -> Icons.Rounded.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                timer.isRunning && timer.strictModeEnabled -> "Unlock / Pause"
                                timer.isRunning -> "Pause"
                                timer.isPaused -> "Resume"
                                timer.isBreakPhase -> "Start Break"
                                else -> "Start Focus"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionConfigCard(
    timer: TimerState,
    onSelectSubject: (NeetSubject) -> Unit,
    onSelectChemistryBranch: (ChemistryBranch) -> Unit,
    onUpdateTopicTag: (String) -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onSelectAmbientSound: (AmbientSound) -> Unit,
) {
    val quickTopics = listOf(
        "Electrostatics PYQs",
        "NCERT Biology Revision",
        "Organic Reactions",
        "Mock Test Review",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(22.dp),
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Subject Tagging
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SUBJECT TAG",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NeetSubject.entries.forEach { subject ->
                        val selected = timer.selectedSubject == subject
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSubject(subject) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(subject.color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(subject.displayName)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = subject.color.copy(alpha = 0.2f),
                                selectedLabelColor = subject.color,
                            ),
                            modifier = Modifier.testTag("subject_chip_${subject.name.lowercase()}"),
                        )
                    }
                }

                // Chemistry sub-branch chips
                AnimatedVisibility(
                    visible = timer.selectedSubject == NeetSubject.CHEMISTRY,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChemistryBranch.entries.forEach { branch ->
                            val selected = timer.selectedChemistryBranch == branch
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectChemistryBranch(branch) },
                                label = { Text(branch.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeetSubject.CHEMISTRY.color.copy(alpha = 0.22f),
                                    selectedLabelColor = NeetSubject.CHEMISTRY.color,
                                ),
                                modifier = Modifier.testTag("chem_branch_${branch.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Topic Tag
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = timer.topicTag,
                    onValueChange = onUpdateTopicTag,
                    placeholder = { Text("Quick topic tag (e.g., Electrostatics PYQs)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topic_tag_input"),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    quickTopics.forEach { suggestion ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onUpdateTopicTag(suggestion) },
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Strict Mode Switch
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (timer.strictModeEnabled) {
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (timer.strictModeEnabled) {
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                        } else {
                            Color.Transparent
                        },
                        RoundedCornerShape(14.dp),
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (timer.strictModeEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "Strict mode",
                            tint = if (timer.strictModeEnabled) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Strict Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (timer.strictModeEnabled) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Requires a challenge to pause or cancel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = timer.strictModeEnabled,
                        onCheckedChange = onToggleStrictMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                            checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                        ),
                        modifier = Modifier.testTag("strict_mode_switch"),
                    )
                }
            }

            // Ambient Sound Pills
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "AMBIENT FOCUS AUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AmbientSound.entries.forEach { sound ->
                        val selected = timer.ambientSound == sound
                        val icon = when (sound) {
                            AmbientSound.SILENCE -> Icons.Rounded.VolumeOff
                            AmbientSound.RAIN -> Icons.Rounded.WaterDrop
                            AmbientSound.WHITE_NOISE -> Icons.Rounded.GraphicEq
                            AmbientSound.LOFI -> Icons.Rounded.MusicNote
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectAmbientSound(sound) },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(sound.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                selectedLabelColor = MaterialTheme.colorScheme.primary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.testTag("sound_${sound.name.lowercase()}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyTaskRow(
    task: StudyTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
) {
    val subject = NeetSubject.fromKey(task.subject)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (task.isCompleted) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                },
                RoundedCornerShape(16.dp),
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .testTag("task_item_${task.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent
                    )
                    .border(
                        width = 2.dp,
                        color = if (task.isCompleted) MaterialTheme.colorScheme.primary else subject.color.copy(alpha = 0.7f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                SubjectDotBadge(subject = subject, subBranch = task.subBranch)
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_task_${task.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete task",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun AddTaskDialog(
    defaultSubject: NeetSubject,
    onDismiss: () -> Unit,
    onConfirm: (String, NeetSubject, String?) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(defaultSubject) }
    var chemBranch by remember { mutableStateOf(ChemistryBranch.PHYSICAL) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "New Study Task",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task description") },
                    placeholder = { Text("e.g., Solve 50 MCQs of Thermodynamics") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_task_input"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NeetSubject.entries.forEach { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = s.color.copy(alpha = 0.2f),
                                selectedLabelColor = s.color,
                            ),
                        )
                    }
                }

                if (subject == NeetSubject.CHEMISTRY) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChemistryBranch.entries.forEach { b ->
                            FilterChip(
                                selected = chemBranch == b,
                                onClick = { chemBranch = b },
                                label = { Text(b.label) },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onConfirm(
                                title,
                                subject,
                                if (subject == NeetSubject.CHEMISTRY) chemBranch.label else null,
                            )
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.testTag("save_task_button"),
                    ) {
                        Text("Add Task")
                    }
                }
            }
        }
    }
}

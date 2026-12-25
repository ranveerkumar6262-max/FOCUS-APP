package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioPlayer
import com.example.data.AmbientSound
import com.example.data.AppCategory
import com.example.data.AppRuleEntity
import com.example.data.BlockScheduleEntity
import com.example.data.BottomNavTab
import com.example.data.ChemistryBranch
import com.example.data.DateUtils
import com.example.data.DistractionLogEntity
import com.example.data.FocusRepository
import com.example.data.NeetSubject
import com.example.data.StrictChallengeType
import com.example.data.StudySessionEntity
import com.example.data.StudyTaskEntity
import com.example.data.SyllabusChapterEntity
import com.example.data.TimerMode
import com.example.data.UserPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class TimerState(
    val mode: TimerMode = TimerMode.POMODORO,
    val selectedSubject: NeetSubject = NeetSubject.PHYSICS,
    val selectedChemistryBranch: ChemistryBranch = ChemistryBranch.PHYSICAL,
    val topicTag: String = "",
    val strictModeEnabled: Boolean = false,
    val ambientSound: AmbientSound = AmbientSound.SILENCE,
    val pomodoroWorkMinutes: Int = 50,
    val pomodoroBreakMinutes: Int = 10,
    val deepFocusMinutes: Int = 120,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isBreakPhase: Boolean = false,
    val totalTargetSeconds: Long = 50L * 60L,
    val remainingSeconds: Long = 50L * 60L,
    val elapsedSeconds: Long = 0L,
) {
    val hasActiveSession: Boolean
        get() = isRunning || isPaused || elapsedSeconds > 0L

    val progress: Float
        get() = when (mode) {
            TimerMode.STOPWATCH -> ((elapsedSeconds % 3600L) / 3600f).coerceIn(0f, 1f)
            else -> if (totalTargetSeconds > 0L) {
                (elapsedSeconds.toFloat() / totalTargetSeconds.toFloat()).coerceIn(0f, 1f)
            } else 0f
        }
}

enum class StrictPendingAction { PAUSE, CANCEL }

data class StrictChallengeState(
    val isVisible: Boolean = false,
    val pendingAction: StrictPendingAction = StrictPendingAction.PAUSE,
    val challengeType: StrictChallengeType = StrictChallengeType.MATH,
    val mathPrompt: String = "",
    val mathAnswer: Int = 0,
    val pledgePhrase: String = "I choose distraction over AIIMS",
    val countdownSecondsLeft: Int = 10,
)

data class ShieldOverlayState(
    val isVisible: Boolean = false,
    val blockedAppName: String = "Instagram",
    val blockedCategory: AppCategory = AppCategory.SOCIAL_MEDIA,
    val attemptsToday: Int = 0,
)

data class DailyBarData(
    val dateKey: String,
    val label: String,
    val minutes: Int,
)

data class SubjectBreakdown(
    val subject: NeetSubject,
    val minutes: Int,
    val percentage: Float,
)

data class FocusUiState(
    val isInitialized: Boolean = false,
    val currentTab: BottomNavTab = BottomNavTab.HOME,
    val timer: TimerState = TimerState(),
    val preferences: UserPreferences = UserPreferences(),
    val sessions: List<StudySessionEntity> = emptyList(),
    val tasks: List<StudyTaskEntity> = emptyList(),
    val appRules: List<AppRuleEntity> = emptyList(),
    val schedules: List<BlockScheduleEntity> = emptyList(),
    val distractionLogs: List<DistractionLogEntity> = emptyList(),
    val syllabusChapters: List<SyllabusChapterEntity> = emptyList(),
    val strictChallenge: StrictChallengeState = StrictChallengeState(),
    val shieldOverlay: ShieldOverlayState = ShieldOverlayState(),
    val countdownNowMillis: Long = System.currentTimeMillis(),
    val toastMessage: String? = null,
) {
    val todayKey: String get() = DateUtils.dateKey(countdownNowMillis)
    val todayMinutes: Int
        get() = sessions.filter { it.dateKey == todayKey }.sumOf { it.durationMinutes }

    val todaySessionCount: Int
        get() = sessions.count { it.dateKey == todayKey }

    val streakDays: Int
        get() = DateUtils.calculateStreakDays(sessions.map { it.dateKey }.toSet())

    val isAnyScheduleActiveNow: Boolean
        get() = schedules.any { it.isEnabled && DateUtils.isScheduleActiveNow(it.startMinutesOfDay, it.endMinutesOfDay) }

    val isFocusShieldActive: Boolean
        get() = (timer.isRunning && !timer.isBreakPhase) || isAnyScheduleActiveNow

    val blockedAppsCount: Int
        get() = appRules.count { it.isBlocked && !it.isAllowlisted }

    val distractionsTodayCount: Int
        get() = distractionLogs.count { it.dateKey == todayKey }

    val weeklyBars: List<DailyBarData>
        get() {
            val grouped = sessions.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
            return (6 downTo 0).map { daysAgo ->
                val key = DateUtils.dateKeyDaysAgo(daysAgo)
                DailyBarData(
                    dateKey = key,
                    label = DateUtils.dayLabelForDaysAgo(daysAgo),
                    minutes = grouped[key] ?: 0,
                )
            }
        }

    val monthlyBars: List<DailyBarData>
        get() {
            val grouped = sessions.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
            return (29 downTo 0).map { daysAgo ->
                val key = DateUtils.dateKeyDaysAgo(daysAgo)
                DailyBarData(
                    dateKey = key,
                    label = if (daysAgo == 0) "T" else DateUtils.shortDateForDaysAgo(daysAgo).substringAfter(" "),
                    minutes = grouped[key] ?: 0,
                )
            }
        }

    val subjectBreakdown: List<SubjectBreakdown>
        get() {
            val totals = NeetSubject.entries.associateWith { subject ->
                sessions.filter { it.subject == subject.name }.sumOf { it.durationMinutes }
            }
            val grandTotal = totals.values.sum().coerceAtLeast(1)
            return NeetSubject.entries.map { subject ->
                val mins = totals[subject] ?: 0
                SubjectBreakdown(
                    subject = subject,
                    minutes = mins,
                    percentage = if (totals.values.sum() == 0) 0f else mins.toFloat() / grandTotal.toFloat(),
                )
            }
        }

    val weakestSubject: NeetSubject?
        get() {
            val breakdown = subjectBreakdown
            if (breakdown.all { it.minutes == 0 }) return null
            return breakdown.minByOrNull { it.minutes }?.subject
        }
}

class FocusViewModel(private val repository: FocusRepository) : ViewModel() {

    private val currentTab = MutableStateFlow(BottomNavTab.HOME)
    private val timerFlow = MutableStateFlow(TimerState())
    private val strictChallengeFlow = MutableStateFlow(StrictChallengeState())
    private val shieldOverlayFlow = MutableStateFlow(ShieldOverlayState())
    private val countdownNowMillis = MutableStateFlow(System.currentTimeMillis())
    private val toastMessage = MutableStateFlow<String?>(null)
    private val initialized = MutableStateFlow(false)

    private val audioPlayer = AmbientAudioPlayer(viewModelScope)
    private var timerJob: Job? = null
    private var strictCountdownJob: Job? = null

    private val localDataFlow = combine(
        repository.sessions,
        repository.tasks,
        repository.appRules,
        repository.schedules,
        repository.distractionLogs,
    ) { sessions, tasks, appRules, schedules, logs ->
        LocalDataBundle(sessions, tasks, appRules, schedules, logs)
    }

    private val metaDataFlow = combine(
        repository.syllabusChapters,
        repository.userPreferences,
        initialized,
    ) { chapters, prefs, isInit ->
        MetaBundle(chapters, prefs, isInit)
    }

    private val uiOverlayFlow = combine(
        currentTab,
        timerFlow,
        strictChallengeFlow,
        shieldOverlayFlow,
        countdownNowMillis,
    ) { tab, timer, strict, overlay, now ->
        UiOverlayBundle(tab, timer, strict, overlay, now)
    }

    val uiState: StateFlow<FocusUiState> = combine(
        localDataFlow,
        metaDataFlow,
        uiOverlayFlow,
        toastMessage,
    ) { local, meta, ui, toast ->
        FocusUiState(
            isInitialized = meta.isInitialized,
            currentTab = ui.tab,
            timer = ui.timer,
            preferences = meta.prefs,
            sessions = local.sessions,
            tasks = local.tasks,
            appRules = local.appRules,
            schedules = local.schedules,
            distractionLogs = local.logs,
            syllabusChapters = meta.chapters,
            strictChallenge = ui.strict,
            shieldOverlay = ui.overlay,
            countdownNowMillis = ui.now,
            toastMessage = toast,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            initialized.value = true
        }
        // Sync timer defaults from stored preferences when idle
        viewModelScope.launch {
            repository.userPreferences.collect { prefs ->
                timerFlow.update { current ->
                    if (current.hasActiveSession) {
                        current.copy(
                            pomodoroWorkMinutes = prefs.pomodoroWorkMinutes,
                            pomodoroBreakMinutes = prefs.pomodoroBreakMinutes,
                            deepFocusMinutes = prefs.deepFocusMinutes,
                        )
                    } else {
                        val targetSeconds = when (current.mode) {
                            TimerMode.POMODORO -> prefs.pomodoroWorkMinutes * 60L
                            TimerMode.DEEP_FOCUS -> prefs.deepFocusMinutes * 60L
                            TimerMode.STOPWATCH -> 0L
                        }
                        current.copy(
                            pomodoroWorkMinutes = prefs.pomodoroWorkMinutes,
                            pomodoroBreakMinutes = prefs.pomodoroBreakMinutes,
                            deepFocusMinutes = prefs.deepFocusMinutes,
                            totalTargetSeconds = targetSeconds,
                            remainingSeconds = targetSeconds,
                        )
                    }
                }
            }
        }
        // Keep countdown banner refreshed every minute
        viewModelScope.launch {
            while (true) {
                countdownNowMillis.value = System.currentTimeMillis()
                delay(30_000L)
            }
        }
    }

    fun selectTab(tab: BottomNavTab) {
        currentTab.value = tab
    }

    fun consumeToast() {
        toastMessage.value = null
    }

    fun selectTimerMode(mode: TimerMode) {
        if (timerFlow.value.isRunning) return
        timerJob?.cancel()
        audioPlayer.stop()
        timerFlow.update { current ->
            val target = when (mode) {
                TimerMode.POMODORO -> current.pomodoroWorkMinutes * 60L
                TimerMode.DEEP_FOCUS -> current.deepFocusMinutes * 60L
                TimerMode.STOPWATCH -> 0L
            }
            current.copy(
                mode = mode,
                isRunning = false,
                isPaused = false,
                isBreakPhase = false,
                totalTargetSeconds = target,
                remainingSeconds = target,
                elapsedSeconds = 0L,
            )
        }
    }

    fun setPomodoroPreset(workMinutes: Int, breakMinutes: Int) {
        viewModelScope.launch { repository.updatePomodoroPreset(workMinutes, breakMinutes) }
        if (!timerFlow.value.hasActiveSession && timerFlow.value.mode == TimerMode.POMODORO) {
            val secs = workMinutes * 60L
            timerFlow.update {
                it.copy(
                    pomodoroWorkMinutes = workMinutes,
                    pomodoroBreakMinutes = breakMinutes,
                    totalTargetSeconds = secs,
                    remainingSeconds = secs,
                )
            }
        }
    }

    fun setDeepFocusMinutes(minutes: Int) {
        val clamped = minutes.coerceIn(60, 240)
        viewModelScope.launch { repository.updateDeepFocusMinutes(clamped) }
        if (!timerFlow.value.hasActiveSession && timerFlow.value.mode == TimerMode.DEEP_FOCUS) {
            val secs = clamped * 60L
            timerFlow.update {
                it.copy(
                    deepFocusMinutes = clamped,
                    totalTargetSeconds = secs,
                    remainingSeconds = secs,
                )
            }
        }
    }

    fun selectSubject(subject: NeetSubject) {
        timerFlow.update { it.copy(selectedSubject = subject) }
    }

    fun selectChemistryBranch(branch: ChemistryBranch) {
        timerFlow.update { it.copy(selectedChemistryBranch = branch) }
    }

    fun updateTopicTag(tag: String) {
        timerFlow.update { it.copy(topicTag = tag.take(48)) }
    }

    fun toggleStrictMode(enabled: Boolean) {
        if (timerFlow.value.isRunning && timerFlow.value.strictModeEnabled && !enabled) {
            toastMessage.value = "Strict Mode cannot be disabled while a session is locked."
            return
        }
        timerFlow.update { it.copy(strictModeEnabled = enabled) }
    }

    fun selectAmbientSound(sound: AmbientSound) {
        timerFlow.update { it.copy(ambientSound = sound) }
        if (timerFlow.value.isRunning) {
            audioPlayer.play(sound)
        } else if (sound == AmbientSound.SILENCE) {
            audioPlayer.stop()
        }
    }

    fun startOrResumeTimer() {
        val current = timerFlow.value
        if (current.isRunning) return
        timerFlow.update { it.copy(isRunning = true, isPaused = false) }
        if (current.ambientSound != AmbientSound.SILENCE) {
            audioPlayer.play(current.ambientSound)
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = timerFlow.value
                if (!state.isRunning) break
                if (state.mode == TimerMode.STOPWATCH) {
                    timerFlow.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1L) }
                } else {
                    val nextRemaining = (state.remainingSeconds - 1L).coerceAtLeast(0L)
                    val nextElapsed = state.elapsedSeconds + 1L
                    if (nextRemaining == 0L) {
                        handleTimerCompleted(state)
                        break
                    } else {
                        timerFlow.update {
                            it.copy(remainingSeconds = nextRemaining, elapsedSeconds = nextElapsed)
                        }
                    }
                }
            }
        }
    }

    fun requestPauseTimer() {
        val state = timerFlow.value
        if (!state.isRunning) return
        if (state.strictModeEnabled && !state.isBreakPhase) {
            openStrictChallenge(StrictPendingAction.PAUSE)
        } else {
            executePause()
        }
    }

    fun requestStopOrSaveTimer() {
        val state = timerFlow.value
        if (!state.hasActiveSession) return
        if (state.strictModeEnabled && !state.isBreakPhase && state.isRunning) {
            openStrictChallenge(StrictPendingAction.CANCEL)
        } else {
            finishAndMaybeSaveSession(resetOnly = state.isBreakPhase)
        }
    }

    fun completeStrictChallenge() {
        val action = strictChallengeFlow.value.pendingAction
        dismissStrictChallenge()
        when (action) {
            StrictPendingAction.PAUSE -> executePause()
            StrictPendingAction.CANCEL -> finishAndMaybeSaveSession(resetOnly = false)
        }
    }

    fun dismissStrictChallenge() {
        strictCountdownJob?.cancel()
        strictChallengeFlow.update { it.copy(isVisible = false) }
    }

    private fun openStrictChallenge(action: StrictPendingAction) {
        val challengeType = uiState.value.preferences.strictChallengeType
        val a = Random.nextInt(12, 24)
        val b = Random.nextInt(4, 9)
        val c = Random.nextInt(7, 25)
        strictChallengeFlow.value = StrictChallengeState(
            isVisible = true,
            pendingAction = action,
            challengeType = challengeType,
            mathPrompt = "$a × $b + $c = ?",
            mathAnswer = a * b + c,
            pledgePhrase = "I choose focus over scrolling",
            countdownSecondsLeft = 10,
        )
        strictCountdownJob?.cancel()
        strictCountdownJob = viewModelScope.launch {
            for (sec in 9 downTo 0) {
                delay(1000L)
                if (!strictChallengeFlow.value.isVisible) break
                strictChallengeFlow.update { it.copy(countdownSecondsLeft = sec) }
            }
        }
    }

    private fun executePause() {
        timerJob?.cancel()
        audioPlayer.stop()
        timerFlow.update { it.copy(isRunning = false, isPaused = true) }
    }

    private suspend fun handleTimerCompleted(completedState: TimerState) {
        timerJob?.cancel()
        if (!completedState.isBreakPhase) {
            val minutes = (completedState.totalTargetSeconds / 60L).toInt().coerceAtLeast(1)
            repository.recordSession(
                subject = completedState.selectedSubject,
                subBranch = if (completedState.selectedSubject == NeetSubject.CHEMISTRY) {
                    completedState.selectedChemistryBranch.label
                } else null,
                topicTag = completedState.topicTag,
                mode = completedState.mode,
                durationMinutes = minutes,
                strictModeUsed = completedState.strictModeEnabled,
            )
            toastMessage.value = "Saved ${DateUtils.formatHoursMinutes(minutes)} of ${completedState.selectedSubject.displayName}!"
            if (completedState.mode == TimerMode.POMODORO) {
                val breakSecs = completedState.pomodoroBreakMinutes * 60L
                audioPlayer.stop()
                timerFlow.update {
                    it.copy(
                        isRunning = false,
                        isPaused = false,
                        isBreakPhase = true,
                        totalTargetSeconds = breakSecs,
                        remainingSeconds = breakSecs,
                        elapsedSeconds = 0L,
                    )
                }
                return
            }
        } else {
            toastMessage.value = "Break finished! Ready for your next focus sprint."
        }
        resetTimerState()
    }

    private fun finishAndMaybeSaveSession(resetOnly: Boolean) {
        val state = timerFlow.value
        timerJob?.cancel()
        audioPlayer.stop()
        if (!resetOnly && !state.isBreakPhase && state.elapsedSeconds >= 60L) {
            val minutes = (state.elapsedSeconds / 60L).toInt().coerceAtLeast(1)
            viewModelScope.launch {
                repository.recordSession(
                    subject = state.selectedSubject,
                    subBranch = if (state.selectedSubject == NeetSubject.CHEMISTRY) {
                        state.selectedChemistryBranch.label
                    } else null,
                    topicTag = state.topicTag,
                    mode = state.mode,
                    durationMinutes = minutes,
                    strictModeUsed = state.strictModeEnabled,
                )
            }
            toastMessage.value = "Logged ${DateUtils.formatHoursMinutes(minutes)} of ${state.selectedSubject.displayName}."
        } else if (!resetOnly && state.elapsedSeconds > 0L) {
            toastMessage.value = "Session under 1 minute discarded."
        }
        resetTimerState()
    }

    private fun resetTimerState() {
        audioPlayer.stop()
        timerFlow.update { current ->
            val target = when (current.mode) {
                TimerMode.POMODORO -> current.pomodoroWorkMinutes * 60L
                TimerMode.DEEP_FOCUS -> current.deepFocusMinutes * 60L
                TimerMode.STOPWATCH -> 0L
            }
            current.copy(
                isRunning = false,
                isPaused = false,
                isBreakPhase = false,
                totalTargetSeconds = target,
                remainingSeconds = target,
                elapsedSeconds = 0L,
            )
        }
    }

    // Tasks
    fun addTask(title: String, subject: NeetSubject, subBranch: String?) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(title, subject, subBranch)
            toastMessage.value = "Task added to daily checklist."
        }
    }

    fun toggleTask(task: StudyTaskEntity) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { repository.deleteTask(id) }
    }

    // App Blocker (Focus Shield)
    fun setAppBlocked(id: Long, blocked: Boolean) {
        viewModelScope.launch { repository.setAppBlocked(id, blocked) }
    }

    fun setCategoryBlocked(category: AppCategory, blocked: Boolean) {
        viewModelScope.launch { repository.setCategoryBlocked(category, blocked) }
    }

    fun setAppAllowlisted(id: Long, allowlisted: Boolean) {
        viewModelScope.launch { repository.setAppAllowlisted(id, allowlisted) }
    }

    fun addSchedule(label: String, startMinutes: Int, endMinutes: Int) {
        viewModelScope.launch {
            repository.addSchedule(label, startMinutes, endMinutes)
            toastMessage.value = "Scheduled focus block saved."
        }
    }

    fun toggleSchedule(schedule: BlockScheduleEntity) {
        viewModelScope.launch { repository.toggleSchedule(schedule) }
    }

    fun deleteSchedule(id: Long) {
        viewModelScope.launch { repository.deleteSchedule(id) }
    }

    fun simulateBlockedAppLaunch(appName: String, category: AppCategory) {
        val strictActive = timerFlow.value.isRunning && timerFlow.value.strictModeEnabled
        viewModelScope.launch {
            repository.logDistraction(appName, category, strictActive)
        }
        shieldOverlayFlow.value = ShieldOverlayState(
            isVisible = true,
            blockedAppName = appName,
            blockedCategory = category,
            attemptsToday = uiState.value.distractionsTodayCount + 1,
        )
    }

    fun dismissShieldOverlay() {
        shieldOverlayFlow.update { it.copy(isVisible = false) }
    }

    // Syllabus
    fun cycleChapterStatus(chapter: SyllabusChapterEntity) {
        viewModelScope.launch { repository.cycleChapterStatus(chapter) }
    }

    // Settings
    fun updateExamDate(millis: Long) {
        viewModelScope.launch {
            repository.updateExamDate(millis)
            toastMessage.value = "NEET exam countdown updated."
        }
    }

    fun updateDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch { repository.updateDailyGoalMinutes(minutes) }
    }

    fun updateStrictChallengeType(type: StrictChallengeType) {
        viewModelScope.launch { repository.updateStrictChallengeType(type) }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.updateDarkMode(enabled) }
    }

    fun resetAllStudyData() {
        viewModelScope.launch {
            repository.clearAllStudyData()
            toastMessage.value = "Study sessions, tasks, and logs cleared."
        }
    }

    fun restoreDemoData() {
        viewModelScope.launch {
            repository.restoreDemoData()
            toastMessage.value = "Demo study analytics restored."
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        strictCountdownJob?.cancel()
        audioPlayer.stop()
    }

    private data class LocalDataBundle(
        val sessions: List<StudySessionEntity>,
        val tasks: List<StudyTaskEntity>,
        val appRules: List<AppRuleEntity>,
        val schedules: List<BlockScheduleEntity>,
        val logs: List<DistractionLogEntity>,
    )

    private data class MetaBundle(
        val chapters: List<SyllabusChapterEntity>,
        val prefs: UserPreferences,
        val isInitialized: Boolean,
    )

    private data class UiOverlayBundle(
        val tab: BottomNavTab,
        val timer: TimerState,
        val strict: StrictChallengeState,
        val overlay: ShieldOverlayState,
        val now: Long,
    )

    class Factory(private val repository: FocusRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FocusViewModel(repository) as T
        }
    }
}

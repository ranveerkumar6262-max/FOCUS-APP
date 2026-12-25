package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FocusRepository(
    private val dao: FocusDao,
    private val prefs: PreferencesRepository,
) {
    val sessions: Flow<List<StudySessionEntity>> = dao.observeAllSessions()
    val tasks: Flow<List<StudyTaskEntity>> = dao.observeAllTasks()
    val appRules: Flow<List<AppRuleEntity>> = dao.observeAllAppRules()
    val schedules: Flow<List<BlockScheduleEntity>> = dao.observeAllSchedules()
    val distractionLogs: Flow<List<DistractionLogEntity>> = dao.observeAllDistractionLogs()
    val syllabusChapters: Flow<List<SyllabusChapterEntity>> = dao.observeAllSyllabusChapters()
    val userPreferences: Flow<UserPreferences> = prefs.preferencesFlow

    suspend fun ensureSeeded() {
        val currentPrefs = prefs.preferencesFlow.first()
        if (!currentPrefs.hasSeededOnce) {
            seedAllDemoData()
            prefs.markSeeded()
        } else {
            // Ensure reference lists exist even if user partially cleared earlier
            if (dao.getAppRuleCount() == 0) {
                dao.insertAppRules(SeedData.buildDefaultAppRules())
            }
            if (dao.getSyllabusCount() == 0) {
                dao.insertSyllabusChapters(SeedData.buildDefaultSyllabus())
            }
        }
    }

    suspend fun seedAllDemoData() {
        if (dao.getSessionCount() == 0) dao.insertSessions(SeedData.buildDemoSessions())
        if (dao.getTaskCount() == 0) dao.insertTasks(SeedData.buildDefaultTasks())
        if (dao.getAppRuleCount() == 0) dao.insertAppRules(SeedData.buildDefaultAppRules())
        if (dao.getScheduleCount() == 0) dao.insertSchedules(SeedData.buildDefaultSchedules())
        if (dao.getSyllabusCount() == 0) dao.insertSyllabusChapters(SeedData.buildDefaultSyllabus())
        dao.insertDistractionLogs(SeedData.buildDemoDistractionLogs())
    }

    suspend fun recordSession(
        subject: NeetSubject,
        subBranch: String?,
        topicTag: String,
        mode: TimerMode,
        durationMinutes: Int,
        strictModeUsed: Boolean,
    ) {
        val now = System.currentTimeMillis()
        dao.insertSession(
            StudySessionEntity(
                subject = subject.name,
                subBranch = subBranch,
                topicTag = topicTag.ifBlank { "${subject.displayName} Focus Session" },
                mode = mode.name,
                durationMinutes = durationMinutes.coerceAtLeast(1),
                strictModeUsed = strictModeUsed,
                completedAtMillis = now,
                dateKey = DateUtils.dateKey(now),
            )
        )
    }

    suspend fun addTask(title: String, subject: NeetSubject, subBranch: String?) {
        dao.insertTask(
            StudyTaskEntity(
                title = title.trim(),
                subject = subject.name,
                subBranch = subBranch,
            )
        )
    }

    suspend fun toggleTask(task: StudyTaskEntity) {
        val nextCompleted = !task.isCompleted
        dao.updateTask(
            task.copy(
                isCompleted = nextCompleted,
                completedAtMillis = if (nextCompleted) System.currentTimeMillis() else null,
            )
        )
    }

    suspend fun deleteTask(id: Long) = dao.deleteTaskById(id)

    suspend fun setAppBlocked(id: Long, blocked: Boolean) = dao.setAppBlocked(id, blocked)

    suspend fun setCategoryBlocked(category: AppCategory, blocked: Boolean) =
        dao.setCategoryBlocked(category.name, blocked)

    suspend fun setAppAllowlisted(id: Long, allowlisted: Boolean) =
        dao.setAppAllowlisted(id, allowlisted)

    suspend fun addSchedule(label: String, startMinutes: Int, endMinutes: Int) {
        dao.insertSchedule(
            BlockScheduleEntity(
                label = label.trim().ifEmpty { "Focus Block" },
                startMinutesOfDay = startMinutes.coerceIn(0, 1439),
                endMinutesOfDay = endMinutes.coerceIn(0, 1439),
                isEnabled = true,
            )
        )
    }

    suspend fun toggleSchedule(schedule: BlockScheduleEntity) {
        dao.updateSchedule(schedule.copy(isEnabled = !schedule.isEnabled))
    }

    suspend fun deleteSchedule(id: Long) = dao.deleteScheduleById(id)

    suspend fun logDistraction(appName: String, category: AppCategory, strictModeActive: Boolean) {
        val now = System.currentTimeMillis()
        dao.insertDistractionLog(
            DistractionLogEntity(
                appName = appName,
                category = category.name,
                attemptedAtMillis = now,
                dateKey = DateUtils.dateKey(now),
                wasDuringStrictMode = strictModeActive,
            )
        )
    }

    suspend fun cycleChapterStatus(chapter: SyllabusChapterEntity) {
        val next = ChapterStatus.fromKey(chapter.status).next()
        dao.updateChapterStatus(chapter.id, next.name)
    }

    suspend fun updateExamDate(millis: Long) = prefs.updateExamDate(millis)
    suspend fun updateDailyGoalMinutes(minutes: Int) = prefs.updateDailyGoalMinutes(minutes)
    suspend fun updatePomodoroPreset(work: Int, brk: Int) = prefs.updatePomodoroPreset(work, brk)
    suspend fun updateDeepFocusMinutes(minutes: Int) = prefs.updateDeepFocusMinutes(minutes)
    suspend fun updateStrictChallengeType(type: StrictChallengeType) = prefs.updateStrictChallengeType(type)
    suspend fun updateDarkMode(enabled: Boolean) = prefs.updateDarkMode(enabled)

    suspend fun clearAllStudyData() {
        dao.clearSessions()
        dao.clearTasks()
        dao.clearDistractionLogs()
        dao.clearSyllabusChapters()
        dao.insertSyllabusChapters(SeedData.buildDefaultSyllabus())
    }

    suspend fun restoreDemoData() {
        dao.clearSessions()
        dao.clearTasks()
        dao.clearAppRules()
        dao.clearSchedules()
        dao.clearDistractionLogs()
        dao.clearSyllabusChapters()
        dao.insertSessions(SeedData.buildDemoSessions())
        dao.insertTasks(SeedData.buildDefaultTasks())
        dao.insertAppRules(SeedData.buildDefaultAppRules())
        dao.insertSchedules(SeedData.buildDefaultSchedules())
        dao.insertDistractionLogs(SeedData.buildDemoDistractionLogs())
        dao.insertSyllabusChapters(SeedData.buildDefaultSyllabus())
        prefs.resetPreferences()
        prefs.markSeeded()
    }
}

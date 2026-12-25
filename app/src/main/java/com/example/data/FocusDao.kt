package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    // Study sessions
    @Query("SELECT * FROM study_sessions ORDER BY completedAtMillis DESC")
    fun observeAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT COUNT(*) FROM study_sessions")
    suspend fun getSessionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<StudySessionEntity>)

    @Query("DELETE FROM study_sessions")
    suspend fun clearSessions()

    // Tasks
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, createdAtMillis DESC")
    fun observeAllTasks(): Flow<List<StudyTaskEntity>>

    @Query("SELECT COUNT(*) FROM study_tasks")
    suspend fun getTaskCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTaskEntity>)

    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query("DELETE FROM study_tasks")
    suspend fun clearTasks()

    // App blocking rules
    @Query("SELECT * FROM app_rules ORDER BY isAllowlisted ASC, category ASC, appName ASC")
    fun observeAllAppRules(): Flow<List<AppRuleEntity>>

    @Query("SELECT COUNT(*) FROM app_rules")
    suspend fun getAppRuleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppRules(rules: List<AppRuleEntity>)

    @Query("UPDATE app_rules SET isBlocked = :blocked WHERE id = :id")
    suspend fun setAppBlocked(id: Long, blocked: Boolean)

    @Query("UPDATE app_rules SET isBlocked = :blocked WHERE category = :category AND isAllowlisted = 0")
    suspend fun setCategoryBlocked(category: String, blocked: Boolean)

    @Query("UPDATE app_rules SET isAllowlisted = :allowlisted, isBlocked = CASE WHEN :allowlisted = 1 THEN 0 ELSE isBlocked END WHERE id = :id")
    suspend fun setAppAllowlisted(id: Long, allowlisted: Boolean)

    @Query("DELETE FROM app_rules")
    suspend fun clearAppRules()

    // Block schedules
    @Query("SELECT * FROM block_schedules ORDER BY startMinutesOfDay ASC")
    fun observeAllSchedules(): Flow<List<BlockScheduleEntity>>

    @Query("SELECT COUNT(*) FROM block_schedules")
    suspend fun getScheduleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: BlockScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedules(schedules: List<BlockScheduleEntity>)

    @Update
    suspend fun updateSchedule(schedule: BlockScheduleEntity)

    @Query("DELETE FROM block_schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)

    @Query("DELETE FROM block_schedules")
    suspend fun clearSchedules()

    // Distraction logs
    @Query("SELECT * FROM distraction_logs ORDER BY attemptedAtMillis DESC")
    fun observeAllDistractionLogs(): Flow<List<DistractionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDistractionLog(log: DistractionLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDistractionLogs(logs: List<DistractionLogEntity>)

    @Query("DELETE FROM distraction_logs")
    suspend fun clearDistractionLogs()

    // Syllabus chapters
    @Query("SELECT * FROM syllabus_chapters ORDER BY subject ASC, subBranch ASC, chapterName ASC")
    fun observeAllSyllabusChapters(): Flow<List<SyllabusChapterEntity>>

    @Query("SELECT COUNT(*) FROM syllabus_chapters")
    suspend fun getSyllabusCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyllabusChapters(chapters: List<SyllabusChapterEntity>)

    @Query("UPDATE syllabus_chapters SET status = :status WHERE id = :id")
    suspend fun updateChapterStatus(id: Long, status: String)

    @Query("DELETE FROM syllabus_chapters")
    suspend fun clearSyllabusChapters()
}

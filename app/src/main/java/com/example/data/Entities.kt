package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val subBranch: String? = null,
    val topicTag: String,
    val mode: String,
    val durationMinutes: Int,
    val strictModeUsed: Boolean,
    val completedAtMillis: Long,
    val dateKey: String,
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val subBranch: String? = null,
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null,
)

@Entity(tableName = "app_rules")
data class AppRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val category: String,
    val isBlocked: Boolean,
    val isAllowlisted: Boolean,
)

@Entity(tableName = "block_schedules")
data class BlockScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val startMinutesOfDay: Int,
    val endMinutesOfDay: Int,
    val isEnabled: Boolean = true,
)

@Entity(tableName = "distraction_logs")
data class DistractionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appName: String,
    val category: String,
    val attemptedAtMillis: Long,
    val dateKey: String,
    val wasDuringStrictMode: Boolean = false,
)

@Entity(tableName = "syllabus_chapters")
data class SyllabusChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val subBranch: String,
    val chapterName: String,
    val weightage: String,
    val status: String = ChapterStatus.NOT_STARTED.name,
)

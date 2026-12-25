package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SubjectBotanyColor
import com.example.ui.theme.SubjectChemistryColor
import com.example.ui.theme.SubjectPhysicsColor
import com.example.ui.theme.SubjectZoologyColor

enum class NeetSubject(val displayName: String, val shortName: String, val color: Color) {
    PHYSICS("Physics", "PHY", SubjectPhysicsColor),
    CHEMISTRY("Chemistry", "CHE", SubjectChemistryColor),
    BOTANY("Botany", "BOT", SubjectBotanyColor),
    ZOOLOGY("Zoology", "ZOO", SubjectZoologyColor);

    companion object {
        fun fromKey(key: String): NeetSubject =
            entries.firstOrNull { it.name == key } ?: PHYSICS
    }
}

enum class ChemistryBranch(val label: String) {
    PHYSICAL("Physical"),
    ORGANIC("Organic"),
    INORGANIC("Inorganic");
}

enum class TimerMode(val label: String) {
    POMODORO("Pomodoro"),
    DEEP_FOCUS("Deep Focus"),
    STOPWATCH("Stopwatch");

    companion object {
        fun fromKey(key: String): TimerMode =
            entries.firstOrNull { it.name == key } ?: POMODORO
    }
}

enum class AmbientSound(val label: String) {
    SILENCE("Silence"),
    RAIN("Rain"),
    WHITE_NOISE("White Noise"),
    LOFI("Lo-Fi");
}

enum class AppCategory(val label: String) {
    SOCIAL_MEDIA("Social Media"),
    GAMES("Games"),
    ENTERTAINMENT("Entertainment"),
    STUDY_ALLOWLIST("Study Allowlist");

    companion object {
        fun fromKey(key: String): AppCategory =
            entries.firstOrNull { it.name == key } ?: SOCIAL_MEDIA
    }
}

enum class ChapterStatus(val label: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    REVISED("Revised"),
    PYQS_DONE("PYQs Done");

    fun next(): ChapterStatus = when (this) {
        NOT_STARTED -> IN_PROGRESS
        IN_PROGRESS -> REVISED
        REVISED -> PYQS_DONE
        PYQS_DONE -> NOT_STARTED
    }

    companion object {
        fun fromKey(key: String): ChapterStatus =
            entries.firstOrNull { it.name == key } ?: NOT_STARTED
    }
}

enum class StrictChallengeType(val label: String) {
    COUNTDOWN("10s Countdown"),
    MATH("Math Puzzle"),
    TYPING("Typing Pledge");

    companion object {
        fun fromKey(key: String): StrictChallengeType =
            entries.firstOrNull { it.name == key } ?: MATH
    }
}

enum class BottomNavTab(val label: String) {
    HOME("Focus"),
    SHIELD("Shield"),
    ANALYTICS("Analytics"),
    SYLLABUS("Syllabus");
}

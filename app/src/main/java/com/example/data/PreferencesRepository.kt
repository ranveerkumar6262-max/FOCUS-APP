package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.focusDataStore: DataStore<Preferences> by preferencesDataStore(name = "focus_neet_prefs")

data class UserPreferences(
    val neetExamDateMillis: Long = DateUtils.defaultNeetExamMillis(),
    val dailyGoalMinutes: Int = 600, // 10 hours default
    val pomodoroWorkMinutes: Int = 50,
    val pomodoroBreakMinutes: Int = 10,
    val deepFocusMinutes: Int = 120,
    val strictChallengeType: StrictChallengeType = StrictChallengeType.MATH,
    val darkMode: Boolean = true,
    val hasSeededOnce: Boolean = false,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val EXAM_DATE = longPreferencesKey("exam_date_millis")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val POMO_WORK_MINUTES = intPreferencesKey("pomo_work_minutes")
        val POMO_BREAK_MINUTES = intPreferencesKey("pomo_break_minutes")
        val DEEP_FOCUS_MINUTES = intPreferencesKey("deep_focus_minutes")
        val STRICT_CHALLENGE = stringPreferencesKey("strict_challenge_type")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_SEEDED = booleanPreferencesKey("has_seeded_once")
    }

    val preferencesFlow: Flow<UserPreferences> = context.focusDataStore.data.map { prefs ->
        UserPreferences(
            neetExamDateMillis = prefs[Keys.EXAM_DATE] ?: DateUtils.defaultNeetExamMillis(),
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 600,
            pomodoroWorkMinutes = prefs[Keys.POMO_WORK_MINUTES] ?: 50,
            pomodoroBreakMinutes = prefs[Keys.POMO_BREAK_MINUTES] ?: 10,
            deepFocusMinutes = prefs[Keys.DEEP_FOCUS_MINUTES] ?: 120,
            strictChallengeType = StrictChallengeType.fromKey(
                prefs[Keys.STRICT_CHALLENGE] ?: StrictChallengeType.MATH.name
            ),
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            hasSeededOnce = prefs[Keys.HAS_SEEDED] ?: false,
        )
    }

    suspend fun updateExamDate(millis: Long) {
        context.focusDataStore.edit { it[Keys.EXAM_DATE] = millis }
    }

    suspend fun updateDailyGoalMinutes(minutes: Int) {
        context.focusDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(60, 960) }
    }

    suspend fun updatePomodoroPreset(workMinutes: Int, breakMinutes: Int) {
        context.focusDataStore.edit {
            it[Keys.POMO_WORK_MINUTES] = workMinutes
            it[Keys.POMO_BREAK_MINUTES] = breakMinutes
        }
    }

    suspend fun updateDeepFocusMinutes(minutes: Int) {
        context.focusDataStore.edit { it[Keys.DEEP_FOCUS_MINUTES] = minutes.coerceIn(60, 240) }
    }

    suspend fun updateStrictChallengeType(type: StrictChallengeType) {
        context.focusDataStore.edit { it[Keys.STRICT_CHALLENGE] = type.name }
    }

    suspend fun updateDarkMode(enabled: Boolean) {
        context.focusDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun markSeeded() {
        context.focusDataStore.edit { it[Keys.HAS_SEEDED] = true }
    }

    suspend fun resetPreferences() {
        context.focusDataStore.edit {
            it[Keys.DAILY_GOAL_MINUTES] = 600
            it[Keys.POMO_WORK_MINUTES] = 50
            it[Keys.POMO_BREAK_MINUTES] = 10
            it[Keys.DEEP_FOCUS_MINUTES] = 120
            it[Keys.STRICT_CHALLENGE] = StrictChallengeType.MATH.name
            it[Keys.DARK_MODE] = true
            it[Keys.EXAM_DATE] = DateUtils.defaultNeetExamMillis()
        }
    }
}

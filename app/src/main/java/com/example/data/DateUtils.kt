package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat = SimpleDateFormat("EEE", Locale.US)
    private val shortDateFormat = SimpleDateFormat("MMM d", Locale.US)
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.US)
    private val fullDateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)

    fun dateKey(millis: Long): String = keyFormat.format(Date(millis))

    fun todayKey(): String = dateKey(System.currentTimeMillis())

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return keyFormat.format(cal.time)
    }

    fun millisDaysAgo(daysAgo: Int, hourOfDay: Int = 10, minute: Int = 0): Long {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun dayLabelForDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return if (daysAgo == 0) "Today" else dayLabelFormat.format(cal.time)
    }

    fun shortDateForDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return shortDateFormat.format(cal.time)
    }

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))

    fun formatFullDate(millis: Long): String = fullDateFormat.format(Date(millis))

    fun formatMinutesOfDay(minutesOfDay: Int): String {
        val cal = Calendar.getInstance()
        val safeMinutes = minutesOfDay.coerceIn(0, 1439)
        cal.set(Calendar.HOUR_OF_DAY, safeMinutes / 60)
        cal.set(Calendar.MINUTE, safeMinutes % 60)
        return timeFormat.format(cal.time)
    }

    fun currentMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun isScheduleActiveNow(startMinutes: Int, endMinutes: Int, nowMinutes: Int = currentMinutesOfDay()): Boolean {
        return if (startMinutes <= endMinutes) {
            nowMinutes in startMinutes until endMinutes
        } else {
            nowMinutes >= startMinutes || nowMinutes < endMinutes
        }
    }

    fun formatHoursMinutes(totalMinutes: Int): String {
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun formatDecimalHours(totalMinutes: Int): String {
        val hours = totalMinutes / 60.0
        return String.format(Locale.US, "%.1fh", hours)
    }

    fun formatTimerSeconds(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun defaultNeetExamMillis(): Long {
        val cal = Calendar.getInstance()
        // Default to first Sunday of next May (classic NEET UG window)
        val year = if (cal.get(Calendar.MONTH) >= Calendar.MAY) {
            cal.get(Calendar.YEAR) + 1
        } else {
            cal.get(Calendar.YEAR)
        }
        cal.set(year, Calendar.MAY, 1, 14, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY) {
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.timeInMillis
    }

    fun calculateStreakDays(activeDateKeys: Set<String>): Int {
        var streak = 0
        var offset = if (activeDateKeys.contains(dateKeyDaysAgo(0))) 0 else 1
        while (activeDateKeys.contains(dateKeyDaysAgo(offset))) {
            streak++
            offset++
        }
        return streak
    }
}

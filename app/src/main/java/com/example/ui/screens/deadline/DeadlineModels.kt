package com.example.ui.screens.deadline

import androidx.annotation.StringRes
import com.example.R
import com.example.data.local.entity.DeadlineType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class DeadlineFilter(@param:StringRes val labelRes: Int) {
    PENDING(R.string.deadline_filter_pending),
    DONE(R.string.deadline_filter_done),
    ALL(R.string.deadline_filter_all),
}

enum class DeadlineUrgency {
    OVERDUE_OR_URGENT,
    SOON,
    NORMAL,
    DONE,
}

@StringRes
fun DeadlineType.labelRes(): Int = when (this) {
    DeadlineType.BAI_TAP -> R.string.deadline_type_assignment
    DeadlineType.THI -> R.string.deadline_type_exam
    DeadlineType.KHAC -> R.string.deadline_type_other
}

private const val ONE_MINUTE_MS = 60_000L
private const val ONE_HOUR_MS = 60L * ONE_MINUTE_MS
private const val ONE_DAY_MS = 24L * ONE_HOUR_MS
private const val THREE_DAYS_MS = 3L * ONE_DAY_MS

fun computeDeadlineUrgency(dueAtMillis: Long, isDone: Boolean, nowMillis: Long): DeadlineUrgency {
    if (isDone) return DeadlineUrgency.DONE
    val remaining = dueAtMillis - nowMillis
    return when {
        remaining < ONE_DAY_MS -> DeadlineUrgency.OVERDUE_OR_URGENT
        remaining < THREE_DAYS_MS -> DeadlineUrgency.SOON
        else -> DeadlineUrgency.NORMAL
    }
}

sealed interface RemainingTimeText {
    data object Overdue : RemainingTimeText
    data object Done : RemainingTimeText
    data object LessThanMinute : RemainingTimeText
    data class Days(val count: Long) : RemainingTimeText
    data class Hours(val count: Long) : RemainingTimeText
    data class Minutes(val count: Long) : RemainingTimeText
}

fun computeRemainingTime(dueAtMillis: Long, isDone: Boolean, nowMillis: Long): RemainingTimeText {
    if (isDone) return RemainingTimeText.Done
    val remaining = dueAtMillis - nowMillis
    if (remaining <= 0L) return RemainingTimeText.Overdue
    val days = remaining / ONE_DAY_MS
    if (days >= 1L) return RemainingTimeText.Days(days)
    val hours = remaining / ONE_HOUR_MS
    if (hours >= 1L) return RemainingTimeText.Hours(hours)
    val minutes = remaining / ONE_MINUTE_MS
    if (minutes >= 1L) return RemainingTimeText.Minutes(minutes)
    return RemainingTimeText.LessThanMinute
}

fun formatDueDateTime(dueAtMillis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.getDefault())
    return formatter.format(Date(dueAtMillis))
}

fun formatDueDateOnly(dueAtMillis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(Date(dueAtMillis))
}

fun formatDueTimeOnly(dueAtMillis: Long): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(Date(dueAtMillis))
}

/**
 * Converts a local epoch timestamp into UTC midnight epoch millis for Material 3 DatePicker
 * without shifting the calendar date across time zones (e.g. UTC+7).
 */
fun toUtcDatePickerMillis(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH),
            0,
            0,
            0,
        )
        set(Calendar.MILLISECOND, 0)
    }
    return utcCal.timeInMillis
}

/**
 * Combines a date chosen from Material 3 DatePicker (UTC midnight) with a local hour and minute.
 */
fun combineUtcDateAndLocalTime(selectedUtcDateMillis: Long, hour: Int, minute: Int): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = selectedUtcDateMillis
    }
    val localCal = Calendar.getInstance().apply {
        clear()
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            hour.coerceIn(0, 23),
            minute.coerceIn(0, 59),
            0,
        )
        set(Calendar.MILLISECOND, 0)
    }
    return localCal.timeInMillis
}

fun defaultDueAtMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

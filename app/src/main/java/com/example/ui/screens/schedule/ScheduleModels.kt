package com.example.ui.screens.schedule

import androidx.annotation.StringRes
import com.example.R
import java.util.Calendar
import java.util.Locale

enum class ScheduleDay(
    val value: Int,
    @param:StringRes val shortLabelRes: Int,
    @param:StringRes val fullLabelRes: Int,
) {
    MONDAY(1, R.string.day_mon_short, R.string.day_mon_full),
    TUESDAY(2, R.string.day_tue_short, R.string.day_tue_full),
    WEDNESDAY(3, R.string.day_wed_short, R.string.day_wed_full),
    THURSDAY(4, R.string.day_thu_short, R.string.day_thu_full),
    FRIDAY(5, R.string.day_fri_short, R.string.day_fri_full),
    SATURDAY(6, R.string.day_sat_short, R.string.day_sat_full),
    SUNDAY(7, R.string.day_sun_short, R.string.day_sun_full);

    companion object {
        fun fromValue(value: Int): ScheduleDay =
            entries.find { it.value == value } ?: MONDAY

        fun today(): ScheduleDay {
            val calendarDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            return when (calendarDay) {
                Calendar.MONDAY -> MONDAY
                Calendar.TUESDAY -> TUESDAY
                Calendar.WEDNESDAY -> WEDNESDAY
                Calendar.THURSDAY -> THURSDAY
                Calendar.FRIDAY -> FRIDAY
                Calendar.SATURDAY -> SATURDAY
                Calendar.SUNDAY -> SUNDAY
                else -> MONDAY
            }
        }
    }
}

object ScheduleColors {
    val palette: List<Long> = listOf(
        0xFF1561B7L, // Royal Blue
        0xFF00897BL, // Teal
        0xFF3949ABL, // Indigo
        0xFFE65100L, // Deep Orange
        0xFFC2185BL, // Berry Pink
        0xFF2E7D32L, // Forest Green
        0xFF5E35B1L, // Deep Purple
        0xFF00838FL, // Deep Cyan
    )

    val defaultColor: Long = palette.first()
}

fun formatMinuteOfDay(minuteOfDay: Int): String {
    val clamped = minuteOfDay.coerceIn(0, 23 * 60 + 59)
    val hour = clamped / 60
    val minute = clamped % 60
    return String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
}

fun formatDurationMinutes(startMinute: Int, endMinute: Int): String {
    val total = (endMinute - startMinute).coerceAtLeast(0)
    val hours = total / 60
    val minutes = total % 60
    return when {
        hours > 0 && minutes > 0 -> "${hours}g ${minutes}p"
        hours > 0 -> "${hours} giờ"
        else -> "$minutes phút"
    }
}

package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.local.entity.DeadlineType

class Converters {
    @TypeConverter
    fun fromDeadlineType(value: DeadlineType): String = value.name

    @TypeConverter
    fun toDeadlineType(value: String): DeadlineType =
        runCatching { DeadlineType.valueOf(value) }.getOrDefault(DeadlineType.KHAC)
}

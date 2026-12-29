package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "class_session")
data class ClassSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectName: String,
    val dayOfWeek: Int,
    val startMinute: Int,
    val endMinute: Int,
    val room: String,
    val lecturer: String? = null,
    val color: Long,
)

package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DeadlineType {
    BAI_TAP,
    THI,
    KHAC,
}

@Entity(tableName = "deadline")
data class DeadlineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: DeadlineType,
    val subjectName: String,
    val dueAt: Long,
    val note: String,
    val isDone: Boolean = false,
)

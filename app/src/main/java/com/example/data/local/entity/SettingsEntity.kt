package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val creditsPerYear: Int = DEFAULT_CREDITS_PER_YEAR,
) {
    companion object {
        const val SINGLE_ROW_ID = 1
        const val DEFAULT_CREDITS_PER_YEAR = 32
    }
}

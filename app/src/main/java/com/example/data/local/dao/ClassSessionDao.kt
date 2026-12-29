package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ClassSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassSessionDao {
    @Query("SELECT * FROM class_session ORDER BY dayOfWeek ASC, startMinute ASC")
    fun getAllSessions(): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM class_session WHERE dayOfWeek = :dayOfWeek ORDER BY startMinute ASC")
    fun getSessionsByDay(dayOfWeek: Int): Flow<List<ClassSessionEntity>>

    @Query("SELECT * FROM class_session WHERE id = :id")
    suspend fun getById(id: Long): ClassSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ClassSessionEntity): Long

    @Update
    suspend fun update(session: ClassSessionEntity)

    @Delete
    suspend fun delete(session: ClassSessionEntity)

    @Query("DELETE FROM class_session WHERE id = :id")
    suspend fun deleteById(id: Long)
}

package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.DeadlineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeadlineDao {
    @Query("SELECT * FROM deadline ORDER BY isDone ASC, dueAt ASC")
    fun getAllDeadlines(): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadline WHERE isDone = 0 ORDER BY dueAt ASC")
    fun getUpcomingDeadlines(): Flow<List<DeadlineEntity>>

    @Query("SELECT * FROM deadline WHERE id = :id")
    suspend fun getById(id: Long): DeadlineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(deadline: DeadlineEntity): Long

    @Update
    suspend fun update(deadline: DeadlineEntity)

    @Delete
    suspend fun delete(deadline: DeadlineEntity)

    @Query("DELETE FROM deadline WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE deadline SET isDone = :isDone WHERE id = :id")
    suspend fun setDone(id: Long, isDone: Boolean)
}

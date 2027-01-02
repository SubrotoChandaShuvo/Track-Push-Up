package com.pushuptracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pushuptracker.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutSessionDao {

    @Query("SELECT COALESCE(SUM(duration_seconds), 0) FROM workout_sessions WHERE local_date = :localDate")
    fun observeTotalSecondsForDay(localDate: String): Flow<Int>

    @Query("SELECT * FROM workout_sessions WHERE local_date = :localDate ORDER BY ended_at_millis DESC, id DESC")
    fun observeSessionsForDay(localDate: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COALESCE(SUM(duration_seconds), 0) FROM workout_sessions")
    fun observeAllTimeSeconds(): Flow<Int>

    @Query("SELECT COUNT(id) FROM workout_sessions")
    fun observeSessionCount(): Flow<Int>

    @Query("SELECT * FROM workout_sessions ORDER BY started_at_millis ASC, id ASC")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: WorkoutSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<WorkoutSessionEntity>)

    @Query("DELETE FROM workout_sessions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAll()
}


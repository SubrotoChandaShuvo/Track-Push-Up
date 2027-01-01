package com.pushuptracker.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.model.DayTotal
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.data.local.model.TypeTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface PushUpEntryDao {

    @Query("SELECT COALESCE(SUM(reps), 0) FROM push_up_entries WHERE local_date = :localDate")
    fun observeDayTotal(localDate: String): Flow<Int>

    @Query(
        """
        SELECT
            t.id AS type_id,
            t.name AS type_name,
            t.is_hidden AS is_hidden,
            SUM(e.reps) AS total_reps,
            COUNT(e.id) AS entry_count
        FROM push_up_entries e
        INNER JOIN push_up_types t ON e.type_id = t.id
        WHERE e.local_date = :localDate
        GROUP BY t.id, t.name, t.is_hidden
        ORDER BY total_reps DESC, t.name COLLATE NOCASE ASC
        """
    )
    fun observeTypeTotalsForDay(localDate: String): Flow<List<TypeTotal>>

    @Query(
        """
        SELECT
            e.id,
            e.type_id,
            t.name AS type_name,
            t.is_hidden AS is_type_hidden,
            e.reps,
            e.local_date,
            e.timestamp_millis
        FROM push_up_entries e
        INNER JOIN push_up_types t ON e.type_id = t.id
        WHERE e.local_date = :localDate
        ORDER BY e.timestamp_millis DESC, e.id DESC
        """
    )
    fun observeEntriesForDay(localDate: String): Flow<List<EntryWithType>>

    @Query(
        """
        SELECT
            local_date,
            SUM(reps) AS total_reps,
            COUNT(id) AS entry_count
        FROM push_up_entries
        GROUP BY local_date
        ORDER BY local_date DESC
        """
    )
    fun observeDayTotals(): Flow<List<DayTotal>>

    @Query(
        """
        SELECT
            local_date,
            SUM(reps) AS total_reps,
            COUNT(id) AS entry_count
        FROM push_up_entries
        WHERE type_id = :typeId
        GROUP BY local_date
        ORDER BY local_date DESC
        """
    )
    fun observeDayTotalsForType(typeId: Long): Flow<List<DayTotal>>

    @Query("SELECT COALESCE(SUM(reps), 0) FROM push_up_entries")
    fun observeAllTimeTotal(): Flow<Int>

    @Query(
        """
        SELECT
            t.id AS type_id,
            t.name AS type_name,
            t.is_hidden AS is_hidden,
            SUM(e.reps) AS total_reps,
            COUNT(e.id) AS entry_count
        FROM push_up_entries e
        INNER JOIN push_up_types t ON e.type_id = t.id
        GROUP BY t.id, t.name, t.is_hidden
        ORDER BY total_reps DESC, t.name COLLATE NOCASE ASC
        """
    )
    fun observeAllTimeTypeTotals(): Flow<List<TypeTotal>>

    @Query("SELECT * FROM push_up_entries ORDER BY timestamp_millis ASC, id ASC")
    suspend fun getAllEntries(): List<PushUpEntryEntity>

    @Query("SELECT * FROM push_up_entries WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Long): PushUpEntryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: PushUpEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<PushUpEntryEntity>)

    @Update
    suspend fun update(entry: PushUpEntryEntity)

    @Delete
    suspend fun delete(entry: PushUpEntryEntity)

    @Query("DELETE FROM push_up_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM push_up_entries")
    suspend fun deleteAll()
}


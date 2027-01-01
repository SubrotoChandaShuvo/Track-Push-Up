package com.pushuptracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PushUpTypeDao {

    @Query("SELECT * FROM push_up_types ORDER BY is_hidden ASC, sort_order ASC, name COLLATE NOCASE ASC")
    fun observeAllTypes(): Flow<List<PushUpTypeEntity>>

    @Query("SELECT * FROM push_up_types WHERE is_hidden = 0 ORDER BY sort_order ASC, name COLLATE NOCASE ASC")
    fun observeVisibleTypes(): Flow<List<PushUpTypeEntity>>

    @Query("SELECT * FROM push_up_types ORDER BY sort_order ASC, name COLLATE NOCASE ASC")
    suspend fun getAllTypes(): List<PushUpTypeEntity>

    @Query("SELECT * FROM push_up_types WHERE id = :id LIMIT 1")
    suspend fun getTypeById(id: Long): PushUpTypeEntity?

    @Query("SELECT * FROM push_up_types WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun getTypeByName(name: String): PushUpTypeEntity?

    @Query("SELECT COALESCE(MAX(sort_order), 0) FROM push_up_types")
    suspend fun getMaxSortOrder(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(type: PushUpTypeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(types: List<PushUpTypeEntity>)

    @Update
    suspend fun update(type: PushUpTypeEntity)

    @Query("UPDATE push_up_types SET name = :newName WHERE id = :id")
    suspend fun renameType(id: Long, newName: String)

    @Query("UPDATE push_up_types SET is_hidden = :hidden WHERE id = :id")
    suspend fun setHidden(id: Long, hidden: Boolean)

    @Query("DELETE FROM push_up_types")
    suspend fun deleteAll()
}


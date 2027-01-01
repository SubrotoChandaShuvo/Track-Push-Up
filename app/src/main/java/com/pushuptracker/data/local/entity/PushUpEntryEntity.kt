package com.pushuptracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "push_up_entries",
    foreignKeys = [
        ForeignKey(
            entity = PushUpTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["type_id"]),
        Index(value = ["local_date"])
    ]
)
data class PushUpEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "type_id")
    val typeId: Long,
    val reps: Int,
    @ColumnInfo(name = "local_date")
    val localDate: String, // ISO-8601 local date: YYYY-MM-DD
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long
)


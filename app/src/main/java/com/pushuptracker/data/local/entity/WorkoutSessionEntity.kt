package com.pushuptracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workout_sessions",
    indices = [
        Index(value = ["local_date"])
    ]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int,
    @ColumnInfo(name = "local_date")
    val localDate: String, // ISO-8601 local date: YYYY-MM-DD
    @ColumnInfo(name = "started_at_millis")
    val startedAtMillis: Long,
    @ColumnInfo(name = "ended_at_millis")
    val endedAtMillis: Long,
    val note: String = ""
)


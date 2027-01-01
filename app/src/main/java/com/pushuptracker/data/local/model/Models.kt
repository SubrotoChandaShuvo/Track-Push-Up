package com.pushuptracker.data.local.model

import androidx.room.ColumnInfo

data class DayTotal(
    @ColumnInfo(name = "local_date")
    val localDate: String,
    @ColumnInfo(name = "total_reps")
    val totalReps: Int,
    @ColumnInfo(name = "entry_count")
    val entryCount: Int
)

data class TypeTotal(
    @ColumnInfo(name = "type_id")
    val typeId: Long,
    @ColumnInfo(name = "type_name")
    val typeName: String,
    @ColumnInfo(name = "is_hidden")
    val isHidden: Boolean,
    @ColumnInfo(name = "total_reps")
    val totalReps: Int,
    @ColumnInfo(name = "entry_count")
    val entryCount: Int
)

data class EntryWithType(
    val id: Long,
    @ColumnInfo(name = "type_id")
    val typeId: Long,
    @ColumnInfo(name = "type_name")
    val typeName: String,
    @ColumnInfo(name = "is_type_hidden")
    val isTypeHidden: Boolean,
    val reps: Int,
    @ColumnInfo(name = "local_date")
    val localDate: String,
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long
)


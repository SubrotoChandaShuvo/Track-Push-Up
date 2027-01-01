package com.pushuptracker.domain.model

import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.model.DayTotal
import com.pushuptracker.data.local.model.TypeTotal

/**
 * Pure Kotlin aggregation helpers matching the Room DAO queries.
 * Useful for deterministic JVM unit testing and reuse.
 */
object PushUpStats {

    fun calculateDayTotal(entries: List<PushUpEntryEntity>, localDate: String): Int {
        return entries
            .filter { it.localDate == localDate }
            .sumOf { it.reps }
    }

    fun calculateAllTimeTotal(entries: List<PushUpEntryEntity>): Int {
        return entries.sumOf { it.reps }
    }

    fun calculateDayTotals(entries: List<PushUpEntryEntity>): List<DayTotal> {
        return entries
            .groupBy { it.localDate }
            .map { (date, dayEntries) ->
                DayTotal(
                    localDate = date,
                    totalReps = dayEntries.sumOf { it.reps },
                    entryCount = dayEntries.size
                )
            }
            .sortedByDescending { it.localDate }
    }

    fun calculateTypeTotals(
        types: List<PushUpTypeEntity>,
        entries: List<PushUpEntryEntity>,
        localDateFilter: String? = null
    ): List<TypeTotal> {
        val typeMap = types.associateBy { it.id }
        val filtered = if (localDateFilter != null) {
            entries.filter { it.localDate == localDateFilter }
        } else {
            entries
        }
        return filtered
            .groupBy { it.typeId }
            .mapNotNull { (typeId, typeEntries) ->
                val type = typeMap[typeId] ?: return@mapNotNull null
                TypeTotal(
                    typeId = type.id,
                    typeName = type.name,
                    isHidden = type.isHidden,
                    totalReps = typeEntries.sumOf { it.reps },
                    entryCount = typeEntries.size
                )
            }
            .sortedWith(
                compareByDescending<TypeTotal> { it.totalReps }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.typeName }
            )
    }
}


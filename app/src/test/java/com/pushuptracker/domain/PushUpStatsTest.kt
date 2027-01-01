package com.pushuptracker.domain

import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.domain.model.PushUpStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PushUpStatsTest {

    private val standard = PushUpTypeEntity(id = 1, name = "Standard", isDefault = true, isHidden = false)
    private val diamond = PushUpTypeEntity(id = 2, name = "Diamond", isDefault = true, isHidden = false)
    private val customHidden = PushUpTypeEntity(id = 3, name = "Staggered", isDefault = false, isHidden = true)
    private val allTypes = listOf(standard, diamond, customHidden)

    private val sampleEntries = listOf(
        PushUpEntryEntity(id = 1, typeId = 1, reps = 20, localDate = "2027-01-01", timestampMillis = 1000L),
        PushUpEntryEntity(id = 2, typeId = 2, reps = 15, localDate = "2027-01-01", timestampMillis = 2000L),
        PushUpEntryEntity(id = 3, typeId = 1, reps = 10, localDate = "2027-01-01", timestampMillis = 3000L),
        PushUpEntryEntity(id = 4, typeId = 3, reps = 12, localDate = "2026-12-31", timestampMillis = 4000L),
        PushUpEntryEntity(id = 5, typeId = 1, reps = 25, localDate = "2026-12-31", timestampMillis = 5000L),
        PushUpEntryEntity(id = 6, typeId = 2, reps = 30, localDate = "2026-12-29", timestampMillis = 6000L)
    )

    @Test
    fun calculateDayTotal_sumsOnlyMatchingLocalDate() {
        assertEquals(45, PushUpStats.calculateDayTotal(sampleEntries, "2027-01-01"))
        assertEquals(37, PushUpStats.calculateDayTotal(sampleEntries, "2026-12-31"))
        assertEquals(30, PushUpStats.calculateDayTotal(sampleEntries, "2026-12-29"))
        assertEquals(0, PushUpStats.calculateDayTotal(sampleEntries, "2026-12-30"))
    }

    @Test
    fun calculateAllTimeTotal_sumsAllEntries() {
        assertEquals(112, PushUpStats.calculateAllTimeTotal(sampleEntries))
        assertEquals(0, PushUpStats.calculateAllTimeTotal(emptyList()))
    }

    @Test
    fun calculateDayTotals_returnsNewestFirstWithCounts() {
        val dayTotals = PushUpStats.calculateDayTotals(sampleEntries)
        assertEquals(3, dayTotals.size)

        assertEquals("2027-01-01", dayTotals[0].localDate)
        assertEquals(45, dayTotals[0].totalReps)
        assertEquals(3, dayTotals[0].entryCount)

        assertEquals("2026-12-31", dayTotals[1].localDate)
        assertEquals(37, dayTotals[1].totalReps)
        assertEquals(2, dayTotals[1].entryCount)

        assertEquals("2026-12-29", dayTotals[2].localDate)
        assertEquals(30, dayTotals[2].totalReps)
        assertEquals(1, dayTotals[2].entryCount)
    }

    @Test
    fun calculateTypeTotals_forSingleDay_groupsAndSortsDescending() {
        val totals = PushUpStats.calculateTypeTotals(allTypes, sampleEntries, "2027-01-01")
        assertEquals(2, totals.size)
        assertEquals("Standard", totals[0].typeName)
        assertEquals(30, totals[0].totalReps)
        assertEquals(2, totals[0].entryCount)

        assertEquals("Diamond", totals[1].typeName)
        assertEquals(15, totals[1].totalReps)
        assertEquals(1, totals[1].entryCount)
    }

    @Test
    fun calculateTypeTotals_allTime_preservesHiddenTypeRecords() {
        val totals = PushUpStats.calculateTypeTotals(allTypes, sampleEntries, localDateFilter = null)
        assertEquals(3, totals.size)

        assertEquals("Standard", totals[0].typeName)
        assertEquals(55, totals[0].totalReps)

        assertEquals("Diamond", totals[1].typeName)
        assertEquals(45, totals[1].totalReps)

        assertEquals("Staggered", totals[2].typeName)
        assertEquals(12, totals[2].totalReps)
        assertTrue(totals[2].isHidden)
    }
}


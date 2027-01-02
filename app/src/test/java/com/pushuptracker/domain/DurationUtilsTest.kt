package com.pushuptracker.domain

import com.pushuptracker.domain.model.DurationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DurationUtilsTest {

    @Test
    fun formatStopwatch_formatsMinutesAndHoursCorrectly() {
        assertEquals("00:00", DurationUtils.formatStopwatch(0))
        assertEquals("00:45", DurationUtils.formatStopwatch(45))
        assertEquals("01:05", DurationUtils.formatStopwatch(65))
        assertEquals("12:30", DurationUtils.formatStopwatch(750))
        assertEquals("01:01:01", DurationUtils.formatStopwatch(3661))
    }

    @Test
    fun formatCompact_formatsHumanReadableLabels() {
        assertEquals("0s", DurationUtils.formatCompact(0))
        assertEquals("45s", DurationUtils.formatCompact(45))
        assertEquals("5m", DurationUtils.formatCompact(300))
        assertEquals("12m 30s", DurationUtils.formatCompact(750))
        assertEquals("1h", DurationUtils.formatCompact(3600))
        assertEquals("1h 05m", DurationUtils.formatCompact(3900))
    }

    @Test
    fun validateManualDuration_checksBoundsAndInputs() {
        assertEquals(630, DurationUtils.validateManualDuration("10", "30").getOrNull())
        assertEquals(60, DurationUtils.validateManualDuration("1", "").getOrNull())
        assertEquals(45, DurationUtils.validateManualDuration("", "45").getOrNull())

        assertTrue(DurationUtils.validateManualDuration("0", "0").isFailure)
        assertTrue(DurationUtils.validateManualDuration("", "").isFailure)
        assertTrue(DurationUtils.validateManualDuration("-1", "10").isFailure)
        assertTrue(DurationUtils.validateManualDuration("1441", "0").isFailure)
        assertTrue(DurationUtils.validateManualDuration("abc", "0").isFailure)
    }
}


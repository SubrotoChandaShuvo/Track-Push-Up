package com.pushuptracker.domain

import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.domain.model.PushUpValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PushUpValidationTest {

    @Test
    fun parseAndValidateReps_acceptsBoundaryValues() {
        assertEquals(1, PushUpValidation.parseAndValidateReps("1").getOrNull())
        assertEquals(25, PushUpValidation.parseAndValidateReps(" 25 ").getOrNull())
        assertEquals(1000, PushUpValidation.parseAndValidateReps("1000").getOrNull())
    }

    @Test
    fun parseAndValidateReps_rejectsInvalidValues() {
        assertTrue(PushUpValidation.parseAndValidateReps("").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("   ").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("0").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("-5").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("1001").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("12.5").isFailure)
        assertTrue(PushUpValidation.parseAndValidateReps("abc").isFailure)
    }

    @Test
    fun validateTypeName_trimsAndChecksBounds() {
        assertEquals("Explosive", PushUpValidation.validateTypeName("  Explosive ").getOrNull())
        assertTrue(PushUpValidation.validateTypeName("").isFailure)
        assertTrue(PushUpValidation.validateTypeName("   ").isFailure)
        assertTrue(PushUpValidation.validateTypeName("a".repeat(41)).isFailure)
    }

    @Test
    fun dateValidation_allowsTodayAndPast_rejectsFuture() {
        val today = LocalDate.of(2027, 1, 1)
        assertTrue(PushUpValidation.isAllowedDate(today, today))
        assertTrue(PushUpValidation.isAllowedDate(today.minusDays(1), today))
        assertTrue(PushUpValidation.isAllowedDate(today.minusYears(1), today))
        assertFalse(PushUpValidation.isAllowedDate(today.plusDays(1), today))

        assertTrue(PushUpValidation.validateLocalDateString("2027-01-01", today).isSuccess)
        assertTrue(PushUpValidation.validateLocalDateString("2026-12-31", today).isSuccess)
        assertTrue(PushUpValidation.validateLocalDateString("2027-01-02", today).isFailure)
        assertTrue(PushUpValidation.validateLocalDateString("not-a-date", today).isFailure)
    }

    @Test
    fun formatFriendlyDate_formatsTodayYesterdayAndOlder() {
        val today = LocalDate.of(2027, 1, 1)
        assertEquals("Today", DateFormatters.formatFriendlyDate("2027-01-01", today))
        assertEquals("Yesterday", DateFormatters.formatFriendlyDate("2026-12-31", today))
        assertEquals("Mon, Dec 28, 2026", DateFormatters.formatFriendlyDate("2026-12-28", today))
    }
}


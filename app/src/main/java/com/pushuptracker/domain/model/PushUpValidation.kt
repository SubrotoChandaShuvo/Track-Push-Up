package com.pushuptracker.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object PushUpValidation {
    const val MIN_REPS = 1
    const val MAX_REPS = 1000
    const val MAX_TYPE_NAME_LENGTH = 40

    fun parseAndValidateReps(raw: String): Result<Int> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter the number of reps."))
        }
        val parsed = trimmed.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("Enter a whole number between $MIN_REPS and $MAX_REPS."))
        if (parsed !in MIN_REPS..MAX_REPS) {
            return Result.failure(IllegalArgumentException("Reps must be between $MIN_REPS and $MAX_REPS."))
        }
        return Result.success(parsed)
    }

    fun validateTypeName(raw: String): Result<String> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Type name cannot be empty."))
        }
        if (trimmed.length > MAX_TYPE_NAME_LENGTH) {
            return Result.failure(IllegalArgumentException("Name must be $MAX_TYPE_NAME_LENGTH characters or fewer."))
        }
        return Result.success(trimmed)
    }

    fun isAllowedDate(date: LocalDate, today: LocalDate = LocalDate.now()): Boolean {
        return !date.isAfter(today)
    }

    fun validateLocalDateString(dateStr: String, today: LocalDate = LocalDate.now()): Result<LocalDate> {
        val parsed = try {
            LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: DateTimeParseException) {
            return Result.failure(IllegalArgumentException("Invalid date format."))
        }
        if (!isAllowedDate(parsed, today)) {
            return Result.failure(IllegalArgumentException("Future dates are not allowed."))
        }
        return Result.success(parsed)
    }
}

object DateFormatters {
    private val displayDayFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.ENGLISH)
    private val shortDayFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

    fun todayIso(zoneId: ZoneId = ZoneId.systemDefault()): String {
        return LocalDate.now(zoneId).format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun toIsoDate(date: LocalDate): String = date.format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun parseIsoDate(isoDate: String): LocalDate {
        return LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun formatFriendlyDate(isoDate: String, today: LocalDate = LocalDate.now()): String {
        val date = runCatching { parseIsoDate(isoDate) }.getOrNull() ?: return isoDate
        return when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(displayDayFormatter)
        }
    }

    fun formatFullDate(isoDate: String): String {
        val date = runCatching { parseIsoDate(isoDate) }.getOrNull() ?: return isoDate
        return date.format(shortDayFormatter)
    }

    fun formatTime(timestampMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(timestampMillis).atZone(zoneId).format(timeFormatter)
    }

    fun combineDateAndTimeToMillis(
        date: LocalDate,
        time: LocalTime,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        return ZonedDateTime.of(date, time, zoneId).toInstant().toEpochMilli()
    }

    fun millisToLocalTime(
        timestampMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): LocalTime {
        return Instant.ofEpochMilli(timestampMillis).atZone(zoneId).toLocalTime()
    }

    fun utcMillisToLocalDate(utcMillis: Long): LocalDate {
        return Instant.ofEpochMilli(utcMillis).atZone(ZoneId.of("UTC")).toLocalDate()
    }

    fun localDateToUtcMillis(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
    }
}


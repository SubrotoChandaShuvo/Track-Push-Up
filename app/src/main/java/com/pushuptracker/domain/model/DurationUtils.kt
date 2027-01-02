package com.pushuptracker.domain.model

import java.util.Locale

object DurationUtils {
    const val MIN_DURATION_SECONDS = 1
    const val MAX_DURATION_SECONDS = 24 * 60 * 60 // 24 hours

    /**
     * Formats seconds as MM:SS (or HH:MM:SS when >= 1 hour) for the stopwatch display.
     */
    fun formatStopwatch(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return if (hours > 0) {
            String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.ENGLISH, "%02d:%02d", minutes, seconds)
        }
    }

    /**
     * Formats seconds into a compact human-readable label (e.g., "45s", "12m 30s", "1h 05m").
     */
    fun formatCompact(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return when {
            hours > 0 && minutes > 0 -> String.format(Locale.ENGLISH, "%dh %02dm", hours, minutes)
            hours > 0 -> "${hours}h"
            minutes > 0 && seconds > 0 -> "${minutes}m ${seconds}s"
            minutes > 0 -> "${minutes}m"
            else -> "${seconds}s"
        }
    }

    fun validateManualDuration(minutesRaw: String, secondsRaw: String): Result<Int> {
        val mStr = minutesRaw.trim()
        val sStr = secondsRaw.trim()
        val minutes = if (mStr.isEmpty()) 0 else mStr.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("Enter valid minutes."))
        val seconds = if (sStr.isEmpty()) 0 else sStr.toIntOrNull()
            ?: return Result.failure(IllegalArgumentException("Enter valid seconds."))
        if (minutes < 0 || seconds < 0) {
            return Result.failure(IllegalArgumentException("Duration cannot be negative."))
        }
        val total = minutes * 60 + seconds
        if (total !in MIN_DURATION_SECONDS..MAX_DURATION_SECONDS) {
            return Result.failure(IllegalArgumentException("Duration must be between 1 second and 24 hours."))
        }
        return Result.success(total)
    }
}


package com.pushuptracker.data

import com.pushuptracker.data.backup.BackupSerializer
import com.pushuptracker.data.backup.BackupSerializer.toEntities
import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.entity.WorkoutSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializationTest {

    @Test
    fun backupRoundTrip_preservesTypesHiddenFlagsEntriesAndSessions() {
        val types = listOf(
            PushUpTypeEntity(id = 1, name = "Standard", isDefault = true, isHidden = false, sortOrder = 0, createdAtMillis = 100L),
            PushUpTypeEntity(id = 2, name = "Staggered", isDefault = false, isHidden = true, sortOrder = 14, createdAtMillis = 200L)
        )
        val entries = listOf(
            PushUpEntryEntity(id = 10, typeId = 1, reps = 20, localDate = "2027-01-01", timestampMillis = 1000L),
            PushUpEntryEntity(id = 11, typeId = 2, reps = 15, localDate = "2026-12-31", timestampMillis = 2000L)
        )
        val sessions = listOf(
            WorkoutSessionEntity(
                id = 5,
                durationSeconds = 750,
                localDate = "2027-01-01",
                startedAtMillis = 1000L,
                endedAtMillis = 751000L,
                note = "Morning push-ups"
            )
        )

        val encoded = BackupSerializer.encode(types, entries, sessions, exportedAtMillis = 5000L)
        val decoded = BackupSerializer.decode(encoded).getOrThrow()
        val (restoredTypes, restoredEntries, restoredSessions) = decoded.toEntities()

        assertEquals(types, restoredTypes)
        assertEquals(entries, restoredEntries)
        assertEquals(sessions, restoredSessions)
    }

    @Test
    fun decode_acceptsV1BackupWithoutSessions() {
        val v1Json = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "types": [{"id": 1, "name": "Standard", "isDefault": true, "isHidden": false, "sortOrder": 0, "createdAtMillis": 100}],
              "entries": [{"id": 1, "typeId": 1, "reps": 20, "localDate": "2027-01-01", "timestampMillis": 1000}]
            }
        """.trimIndent()
        val decoded = BackupSerializer.decode(v1Json).getOrThrow()
        assertTrue(decoded.sessions.isEmpty())
    }

    @Test
    fun decode_rejectsInvalidRepsOrMissingType() {
        val badReps = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "types": [{"id": 1, "name": "Standard", "isDefault": true, "isHidden": false, "sortOrder": 0, "createdAtMillis": 100}],
              "entries": [{"id": 1, "typeId": 1, "reps": 1500, "localDate": "2027-01-01", "timestampMillis": 1000}]
            }
        """.trimIndent()
        assertTrue(BackupSerializer.decode(badReps).isFailure)

        val missingType = """
            {
              "version": 1,
              "exportedAtMillis": 1000,
              "types": [{"id": 1, "name": "Standard", "isDefault": true, "isHidden": false, "sortOrder": 0, "createdAtMillis": 100}],
              "entries": [{"id": 1, "typeId": 99, "reps": 10, "localDate": "2027-01-01", "timestampMillis": 1000}]
            }
        """.trimIndent()
        assertTrue(BackupSerializer.decode(missingType).isFailure)
    }
}

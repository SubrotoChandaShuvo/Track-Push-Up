package com.pushuptracker.data.backup

import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.entity.WorkoutSessionEntity
import com.pushuptracker.domain.model.DurationUtils
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val version: Int = CURRENT_VERSION,
    val exportedAtMillis: Long,
    val types: List<BackupType>,
    val entries: List<BackupEntry>,
    val sessions: List<BackupSession> = emptyList()
) {
    companion object {
        const val CURRENT_VERSION = 2
    }
}

@Serializable
data class BackupType(
    val id: Long,
    val name: String,
    val isDefault: Boolean,
    val isHidden: Boolean,
    val sortOrder: Int,
    val createdAtMillis: Long
)

@Serializable
data class BackupEntry(
    val id: Long,
    val typeId: Long,
    val reps: Int,
    val localDate: String,
    val timestampMillis: Long
)

@Serializable
data class BackupSession(
    val id: Long,
    val durationSeconds: Int,
    val localDate: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val note: String = ""
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun encode(
        types: List<PushUpTypeEntity>,
        entries: List<PushUpEntryEntity>,
        sessions: List<WorkoutSessionEntity> = emptyList(),
        exportedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val payload = BackupPayload(
            version = BackupPayload.CURRENT_VERSION,
            exportedAtMillis = exportedAtMillis,
            types = types.map {
                BackupType(
                    id = it.id,
                    name = it.name,
                    isDefault = it.isDefault,
                    isHidden = it.isHidden,
                    sortOrder = it.sortOrder,
                    createdAtMillis = it.createdAtMillis
                )
            },
            entries = entries.map {
                BackupEntry(
                    id = it.id,
                    typeId = it.typeId,
                    reps = it.reps,
                    localDate = it.localDate,
                    timestampMillis = it.timestampMillis
                )
            },
            sessions = sessions.map {
                BackupSession(
                    id = it.id,
                    durationSeconds = it.durationSeconds,
                    localDate = it.localDate,
                    startedAtMillis = it.startedAtMillis,
                    endedAtMillis = it.endedAtMillis,
                    note = it.note
                )
            }
        )
        return json.encodeToString(payload)
    }

    fun decode(rawJson: String): Result<BackupPayload> {
        return runCatching {
            val payload = json.decodeFromString<BackupPayload>(rawJson)
            require(payload.types.isNotEmpty()) { "Backup file contains no push-up types." }
            val validTypeIds = payload.types.map { it.id }.toSet()
            payload.entries.forEach { entry ->
                require(entry.typeId in validTypeIds) {
                    "Backup file contains an entry referencing a missing push-up type."
                }
                require(entry.reps in 1..1000) {
                    "Backup file contains an invalid rep count (${entry.reps})."
                }
            }
            payload.sessions.forEach { session ->
                require(session.durationSeconds in DurationUtils.MIN_DURATION_SECONDS..DurationUtils.MAX_DURATION_SECONDS) {
                    "Backup file contains an invalid session duration (${session.durationSeconds}s)."
                }
            }
            payload
        }
    }

    fun BackupPayload.toEntities(): Triple<List<PushUpTypeEntity>, List<PushUpEntryEntity>, List<WorkoutSessionEntity>> {
        val typeEntities = types.map {
            PushUpTypeEntity(
                id = it.id,
                name = it.name,
                isDefault = it.isDefault,
                isHidden = it.isHidden,
                sortOrder = it.sortOrder,
                createdAtMillis = it.createdAtMillis
            )
        }
        val entryEntities = entries.map {
            PushUpEntryEntity(
                id = it.id,
                typeId = it.typeId,
                reps = it.reps,
                localDate = it.localDate,
                timestampMillis = it.timestampMillis
            )
        }
        val sessionEntities = sessions.map {
            WorkoutSessionEntity(
                id = it.id,
                durationSeconds = it.durationSeconds,
                localDate = it.localDate,
                startedAtMillis = it.startedAtMillis,
                endedAtMillis = it.endedAtMillis,
                note = it.note
            )
        }
        return Triple(typeEntities, entryEntities, sessionEntities)
    }
}

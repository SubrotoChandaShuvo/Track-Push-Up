package com.pushuptracker.data.backup

import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val version: Int = CURRENT_VERSION,
    val exportedAtMillis: Long,
    val types: List<BackupType>,
    val entries: List<BackupEntry>
) {
    companion object {
        const val CURRENT_VERSION = 1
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

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun encode(
        types: List<PushUpTypeEntity>,
        entries: List<PushUpEntryEntity>,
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
            payload
        }
    }

    fun BackupPayload.toEntities(): Pair<List<PushUpTypeEntity>, List<PushUpEntryEntity>> {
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
        return typeEntities to entryEntities
    }
}


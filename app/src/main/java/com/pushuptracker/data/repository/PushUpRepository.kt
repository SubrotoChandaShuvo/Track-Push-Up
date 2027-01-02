package com.pushuptracker.data.repository

import androidx.room.withTransaction
import com.pushuptracker.data.local.AppDatabase
import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.entity.WorkoutSessionEntity
import com.pushuptracker.data.local.model.DayTotal
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.data.local.model.TypeTotal
import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.domain.model.DurationUtils
import com.pushuptracker.domain.model.PushUpValidation
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class PushUpRepository(
    private val database: AppDatabase
) {
    private val typeDao = database.pushUpTypeDao()
    private val entryDao = database.pushUpEntryDao()
    private val sessionDao = database.workoutSessionDao()

    // --- Types ---
    fun observeAllTypes(): Flow<List<PushUpTypeEntity>> = typeDao.observeAllTypes()
    fun observeVisibleTypes(): Flow<List<PushUpTypeEntity>> = typeDao.observeVisibleTypes()

    suspend fun getAllTypes(): List<PushUpTypeEntity> = typeDao.getAllTypes()
    suspend fun getAllEntries(): List<PushUpEntryEntity> = entryDao.getAllEntries()
    suspend fun getAllSessions(): List<WorkoutSessionEntity> = sessionDao.getAllSessions()

    suspend fun addCustomType(rawName: String): Result<Long> {
        val validatedName = PushUpValidation.validateTypeName(rawName)
            .getOrElse { return Result.failure(it) }

        val existing = typeDao.getTypeByName(validatedName)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("A type named \"$validatedName\" already exists."))
        }

        val nextOrder = typeDao.getMaxSortOrder() + 1
        val entity = PushUpTypeEntity(
            name = validatedName,
            isDefault = false,
            isHidden = false,
            sortOrder = nextOrder,
            createdAtMillis = System.currentTimeMillis()
        )
        return Result.success(typeDao.insert(entity))
    }

    suspend fun renameType(id: Long, rawName: String): Result<Unit> {
        val validatedName = PushUpValidation.validateTypeName(rawName)
            .getOrElse { return Result.failure(it) }

        val target = typeDao.getTypeById(id)
            ?: return Result.failure(IllegalArgumentException("Push-up type not found."))

        if (target.isDefault) {
            return Result.failure(IllegalArgumentException("Preloaded types cannot be renamed."))
        }

        val conflict = typeDao.getTypeByName(validatedName)
        if (conflict != null && conflict.id != id) {
            return Result.failure(IllegalArgumentException("A type named \"$validatedName\" already exists."))
        }

        typeDao.renameType(id, validatedName)
        return Result.success(Unit)
    }

    suspend fun setTypeHidden(id: Long, hidden: Boolean) {
        typeDao.setHidden(id, hidden)
    }

    // --- Entries & Aggregations ---
    fun observeDayTotal(localDate: String): Flow<Int> = entryDao.observeDayTotal(localDate)
    fun observeTypeTotalsForDay(localDate: String): Flow<List<TypeTotal>> =
        entryDao.observeTypeTotalsForDay(localDate)

    fun observeEntriesForDay(localDate: String): Flow<List<EntryWithType>> =
        entryDao.observeEntriesForDay(localDate)

    fun observeDayTotals(): Flow<List<DayTotal>> = entryDao.observeDayTotals()
    fun observeDayTotalsForType(typeId: Long): Flow<List<DayTotal>> =
        entryDao.observeDayTotalsForType(typeId)
    fun observeAllTimeTotal(): Flow<Int> = entryDao.observeAllTimeTotal()
    fun observeAllTimeTypeTotals(): Flow<List<TypeTotal>> = entryDao.observeAllTimeTypeTotals()

    suspend fun addEntry(
        typeId: Long,
        reps: Int,
        localDate: String,
        timestampMillis: Long,
        today: LocalDate = LocalDate.now()
    ): Result<Long> {
        if (reps !in PushUpValidation.MIN_REPS..PushUpValidation.MAX_REPS) {
            return Result.failure(
                IllegalArgumentException("Reps must be between ${PushUpValidation.MIN_REPS} and ${PushUpValidation.MAX_REPS}.")
            )
        }
        PushUpValidation.validateLocalDateString(localDate, today)
            .getOrElse { return Result.failure(it) }

        val type = typeDao.getTypeById(typeId)
            ?: return Result.failure(IllegalArgumentException("Selected push-up type not found."))

        val entry = PushUpEntryEntity(
            typeId = type.id,
            reps = reps,
            localDate = localDate,
            timestampMillis = timestampMillis
        )
        return Result.success(entryDao.insert(entry))
    }

    suspend fun updateEntry(
        entryId: Long,
        typeId: Long,
        reps: Int,
        localDate: String,
        timestampMillis: Long,
        today: LocalDate = LocalDate.now()
    ): Result<Unit> {
        if (reps !in PushUpValidation.MIN_REPS..PushUpValidation.MAX_REPS) {
            return Result.failure(
                IllegalArgumentException("Reps must be between ${PushUpValidation.MIN_REPS} and ${PushUpValidation.MAX_REPS}.")
            )
        }
        PushUpValidation.validateLocalDateString(localDate, today)
            .getOrElse { return Result.failure(it) }

        val existing = entryDao.getEntryById(entryId)
            ?: return Result.failure(IllegalArgumentException("Entry not found."))

        entryDao.update(
            existing.copy(
                typeId = typeId,
                reps = reps,
                localDate = localDate,
                timestampMillis = timestampMillis
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteEntry(entryId: Long) {
        entryDao.deleteById(entryId)
    }

    // --- Workout Sessions (Exercise Time) ---
    fun observeTotalSecondsForDay(localDate: String): Flow<Int> =
        sessionDao.observeTotalSecondsForDay(localDate)

    fun observeSessionsForDay(localDate: String): Flow<List<WorkoutSessionEntity>> =
        sessionDao.observeSessionsForDay(localDate)

    fun observeAllTimeSeconds(): Flow<Int> = sessionDao.observeAllTimeSeconds()
    fun observeSessionCount(): Flow<Int> = sessionDao.observeSessionCount()

    suspend fun addWorkoutSession(
        durationSeconds: Int,
        localDate: String,
        startedAtMillis: Long,
        endedAtMillis: Long,
        note: String = "",
        today: LocalDate = LocalDate.now()
    ): Result<Long> {
        if (durationSeconds !in DurationUtils.MIN_DURATION_SECONDS..DurationUtils.MAX_DURATION_SECONDS) {
            return Result.failure(IllegalArgumentException("Duration must be between 1 second and 24 hours."))
        }
        PushUpValidation.validateLocalDateString(localDate, today)
            .getOrElse { return Result.failure(it) }
        val session = WorkoutSessionEntity(
            durationSeconds = durationSeconds,
            localDate = localDate,
            startedAtMillis = startedAtMillis,
            endedAtMillis = endedAtMillis,
            note = note.trim().take(60)
        )
        return Result.success(sessionDao.insert(session))
    }

    suspend fun deleteWorkoutSession(sessionId: Long) {
        sessionDao.deleteById(sessionId)
    }

    suspend fun replaceAllData(
        types: List<PushUpTypeEntity>,
        entries: List<PushUpEntryEntity>,
        sessions: List<WorkoutSessionEntity> = emptyList()
    ) {
        database.withTransaction {
            entryDao.deleteAll()
            typeDao.deleteAll()
            sessionDao.deleteAll()
            if (types.isNotEmpty()) {
                typeDao.insertAll(types)
            }
            if (entries.isNotEmpty()) {
                entryDao.insertAll(entries)
            }
            if (sessions.isNotEmpty()) {
                sessionDao.insertAll(sessions)
            }
        }
    }

    companion object {
        fun todayIso(): String = DateFormatters.todayIso()
    }
}


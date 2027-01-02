package com.pushuptracker.ui.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pushuptracker.data.local.entity.WorkoutSessionEntity
import com.pushuptracker.data.repository.PushUpRepository
import com.pushuptracker.domain.model.DateFormatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TimerUiState(
    val todayIso: String = DateFormatters.todayIso(),
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false,
    val todayTotalSeconds: Int = 0,
    val todaySessions: List<WorkoutSessionEntity> = emptyList(),
    val message: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModel(
    private val repository: PushUpRepository
) : ViewModel() {

    private val currentDate = MutableStateFlow(DateFormatters.todayIso())
    private val elapsedSeconds = MutableStateFlow(0)
    private val isRunning = MutableStateFlow(false)
    private val messageFlow = MutableStateFlow<String?>(null)

    private var timerJob: Job? = null
    private var accumulatedMillis: Long = 0L
    private var runStartElapsedRealtime: Long = 0L
    private var sessionStartWallMillis: Long = 0L

    val uiState: StateFlow<TimerUiState> = combine(
        currentDate,
        elapsedSeconds,
        isRunning,
        currentDate.flatMapLatest { repository.observeTotalSecondsForDay(it) },
        currentDate.flatMapLatest { repository.observeSessionsForDay(it) },
        messageFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TimerUiState(
            todayIso = values[0] as String,
            elapsedSeconds = values[1] as Int,
            isRunning = values[2] as Boolean,
            todayTotalSeconds = values[3] as Int,
            todaySessions = values[4] as List<WorkoutSessionEntity>,
            message = values[5] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TimerUiState()
    )

    fun refreshDate() {
        val latest = DateFormatters.todayIso()
        if (currentDate.value != latest) {
            currentDate.value = latest
        }
    }

    fun startOrPause() {
        if (isRunning.value) {
            pause()
        } else {
            start()
        }
    }

    private fun start() {
        if (isRunning.value) return
        if (sessionStartWallMillis == 0L) {
            sessionStartWallMillis = System.currentTimeMillis()
        }
        runStartElapsedRealtime = System.currentTimeMillis()
        isRunning.value = true
        timerJob = viewModelScope.launch {
            while (isRunning.value) {
                val totalMillis = accumulatedMillis + (System.currentTimeMillis() - runStartElapsedRealtime)
                elapsedSeconds.value = (totalMillis / 1000L).toInt().coerceAtMost(24 * 60 * 60)
                delay(250L)
            }
        }
    }

    private fun pause() {
        if (!isRunning.value) return
        accumulatedMillis += (System.currentTimeMillis() - runStartElapsedRealtime)
        elapsedSeconds.value = (accumulatedMillis / 1000L).toInt().coerceAtMost(24 * 60 * 60)
        isRunning.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun reset() {
        timerJob?.cancel()
        timerJob = null
        isRunning.value = false
        accumulatedMillis = 0L
        runStartElapsedRealtime = 0L
        sessionStartWallMillis = 0L
        elapsedSeconds.value = 0
    }

    fun saveCurrentSession(note: String) {
        if (isRunning.value) {
            pause()
        }
        val seconds = elapsedSeconds.value
        if (seconds < 1) {
            messageFlow.value = "Start the timer for at least 1 second before saving."
            return
        }
        val endMillis = System.currentTimeMillis()
        val startMillis = if (sessionStartWallMillis > 0L) sessionStartWallMillis else endMillis - (seconds * 1000L)
        val dateIso = DateFormatters.todayIso()

        viewModelScope.launch {
            repository.addWorkoutSession(
                durationSeconds = seconds,
                localDate = dateIso,
                startedAtMillis = startMillis,
                endedAtMillis = endMillis,
                note = note
            ).onSuccess {
                messageFlow.value = "Workout time saved!"
                reset()
            }.onFailure { err ->
                messageFlow.value = err.message ?: "Could not save workout session."
            }
        }
    }

    fun addManualSession(durationSeconds: Int, localDateIso: String, note: String) {
        val endMillis = DateFormatters.combineDateAndTimeToMillis(
            DateFormatters.parseIsoDate(localDateIso),
            java.time.LocalTime.now().withSecond(0).withNano(0)
        )
        val startMillis = endMillis - (durationSeconds * 1000L)
        viewModelScope.launch {
            repository.addWorkoutSession(
                durationSeconds = durationSeconds,
                localDate = localDateIso,
                startedAtMillis = startMillis,
                endedAtMillis = endMillis,
                note = note
            ).onSuccess {
                messageFlow.value = "Exercise time logged."
            }.onFailure { err ->
                messageFlow.value = err.message ?: "Could not save workout session."
            }
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repository.deleteWorkoutSession(sessionId)
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(
        private val repository: PushUpRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TimerViewModel(repository) as T
        }
    }
}


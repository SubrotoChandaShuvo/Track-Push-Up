package com.pushuptracker.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pushuptracker.data.local.PreferencesManager
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.data.local.model.TypeTotal
import com.pushuptracker.data.repository.PushUpRepository
import com.pushuptracker.domain.model.DateFormatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val todayIso: String = DateFormatters.todayIso(),
    val todayTotal: Int = 0,
    val typeTotals: List<TypeTotal> = emptyList(),
    val todayEntries: List<EntryWithType> = emptyList(),
    val todayExerciseSeconds: Int = 0,
    val allTypes: List<PushUpTypeEntity> = emptyList(),
    val customQuickIncrement: Int = PreferencesManager.DEFAULT_CUSTOM_INCREMENT,
    val isDarkMode: Boolean = true,
    val message: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(
    private val repository: PushUpRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val currentDate = MutableStateFlow(DateFormatters.todayIso())
    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodayUiState> = combine(
        currentDate,
        currentDate.flatMapLatest { repository.observeDayTotal(it) },
        currentDate.flatMapLatest { repository.observeTypeTotalsForDay(it) },
        currentDate.flatMapLatest { repository.observeEntriesForDay(it) },
        currentDate.flatMapLatest { repository.observeTotalSecondsForDay(it) },
        repository.observeAllTypes(),
        preferencesManager.customQuickIncrement,
        preferencesManager.isDarkMode,
        messageFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TodayUiState(
            todayIso = values[0] as String,
            todayTotal = values[1] as Int,
            typeTotals = values[2] as List<TypeTotal>,
            todayEntries = values[3] as List<EntryWithType>,
            todayExerciseSeconds = values[4] as Int,
            allTypes = values[5] as List<PushUpTypeEntity>,
            customQuickIncrement = values[6] as Int,
            isDarkMode = values[7] as Boolean,
            message = values[8] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TodayUiState()
    )

    fun refreshDate() {
        val latest = DateFormatters.todayIso()
        if (currentDate.value != latest) {
            currentDate.value = latest
        }
    }

    fun addEntry(typeId: Long, reps: Int, localDateIso: String, timestampMillis: Long) {
        viewModelScope.launch {
            repository.addEntry(typeId, reps, localDateIso, timestampMillis)
                .onFailure { err -> messageFlow.value = err.message ?: "Could not save entry." }
        }
    }

    fun updateEntry(entryId: Long, typeId: Long, reps: Int, localDateIso: String, timestampMillis: Long) {
        viewModelScope.launch {
            repository.updateEntry(entryId, typeId, reps, localDateIso, timestampMillis)
                .onFailure { err -> messageFlow.value = err.message ?: "Could not update entry." }
        }
    }

    fun deleteEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteEntry(entryId)
        }
    }

    fun updateCustomQuickIncrement(value: Int) {
        preferencesManager.setCustomQuickIncrement(value)
    }

    fun toggleDarkMode() {
        preferencesManager.toggleDarkMode()
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    class Factory(
        private val repository: PushUpRepository,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodayViewModel(repository, preferencesManager) as T
        }
    }
}


package com.pushuptracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pushuptracker.data.local.PreferencesManager
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.model.DayTotal
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.data.local.model.TypeTotal
import com.pushuptracker.data.repository.PushUpRepository
import com.pushuptracker.domain.model.ChartBuilder
import com.pushuptracker.domain.model.ChartRange
import com.pushuptracker.domain.model.HistoryChartData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val allTimeTotal: Int = 0,
    val allTimeExerciseSeconds: Int = 0,
    val allTimeSessionCount: Int = 0,
    val allTimeTypeTotals: List<TypeTotal> = emptyList(),
    val days: List<DayTotal> = emptyList(),
    val allTypes: List<PushUpTypeEntity> = emptyList(),
    val chartRange: ChartRange = ChartRange.LAST_7_DAYS,
    val selectedTypeId: Long? = null,
    val selectedBarDate: String? = null,
    val chartData: HistoryChartData = HistoryChartData(),
    val customQuickIncrement: Int = PreferencesManager.DEFAULT_CUSTOM_INCREMENT,
    val message: String? = null
)

data class DayDetailUiState(
    val localDate: String,
    val dayTotal: Int = 0,
    val typeTotals: List<TypeTotal> = emptyList(),
    val entries: List<EntryWithType> = emptyList(),
    val allTypes: List<PushUpTypeEntity> = emptyList(),
    val customQuickIncrement: Int = PreferencesManager.DEFAULT_CUSTOM_INCREMENT
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repository: PushUpRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val messageFlow = MutableStateFlow<String?>(null)
    private val chartRangeFlow = MutableStateFlow(ChartRange.LAST_7_DAYS)
    private val selectedTypeIdFlow = MutableStateFlow<Long?>(null)
    private val selectedBarDateFlow = MutableStateFlow<String?>(null)

    private val chartDayTotalsFlow = selectedTypeIdFlow.flatMapLatest { typeId ->
        if (typeId == null) {
            repository.observeDayTotals()
        } else {
            repository.observeDayTotalsForType(typeId)
        }
    }

    private val chartStateFlow = combine(
        chartDayTotalsFlow,
        chartRangeFlow,
        selectedTypeIdFlow,
        selectedBarDateFlow
    ) { dayTotals, range, typeId, selectedDate ->
        Triple(
            range to typeId,
            selectedDate,
            ChartBuilder.buildChartData(dayTotals = dayTotals, range = range)
        )
    }

    private val timeTotalsFlow = combine(
        repository.observeAllTimeSeconds(),
        repository.observeSessionCount()
    ) { seconds, count -> seconds to count }

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.observeAllTimeTotal(),
        timeTotalsFlow,
        repository.observeAllTimeTypeTotals(),
        repository.observeDayTotals(),
        repository.observeAllTypes(),
        preferencesManager.customQuickIncrement,
        chartStateFlow,
        messageFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val timePair = values[1] as Pair<Int, Int>
        @Suppress("UNCHECKED_CAST")
        val chartTriple = values[6] as Triple<Pair<ChartRange, Long?>, String?, HistoryChartData>
        @Suppress("UNCHECKED_CAST")
        HistoryUiState(
            allTimeTotal = values[0] as Int,
            allTimeExerciseSeconds = timePair.first,
            allTimeSessionCount = timePair.second,
            allTimeTypeTotals = values[2] as List<TypeTotal>,
            days = values[3] as List<DayTotal>,
            allTypes = values[4] as List<PushUpTypeEntity>,
            customQuickIncrement = values[5] as Int,
            chartRange = chartTriple.first.first,
            selectedTypeId = chartTriple.first.second,
            selectedBarDate = chartTriple.second,
            chartData = chartTriple.third,
            message = values[7] as String?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun setChartRange(range: ChartRange) {
        chartRangeFlow.value = range
        selectedBarDateFlow.value = null
    }

    fun setChartTypeFilter(typeId: Long?) {
        selectedTypeIdFlow.value = typeId
        selectedBarDateFlow.value = null
    }

    fun selectBarDate(dateIso: String?) {
        selectedBarDateFlow.value = dateIso
    }

    fun resetChartFilters() {
        selectedTypeIdFlow.value = null
        chartRangeFlow.value = ChartRange.LAST_30_DAYS
        selectedBarDateFlow.value = null
    }

    fun observeDayDetail(localDate: String): StateFlow<DayDetailUiState> {
        return combine(
            repository.observeDayTotal(localDate),
            repository.observeTypeTotalsForDay(localDate),
            repository.observeEntriesForDay(localDate),
            repository.observeAllTypes(),
            preferencesManager.customQuickIncrement
        ) { dayTotal, typeTotals, entries, allTypes, customInc ->
            DayDetailUiState(
                localDate = localDate,
                dayTotal = dayTotal,
                typeTotals = typeTotals,
                entries = entries,
                allTypes = allTypes,
                customQuickIncrement = customInc
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DayDetailUiState(localDate = localDate)
        )
    }

    fun addEntry(typeId: Long, reps: Int, localDateIso: String, timestampMillis: Long) {
        viewModelScope.launch {
            repository.addEntry(typeId, reps, localDateIso, timestampMillis)
                .onFailure { messageFlow.value = it.message ?: "Could not save entry." }
        }
    }

    fun updateEntry(entryId: Long, typeId: Long, reps: Int, localDateIso: String, timestampMillis: Long) {
        viewModelScope.launch {
            repository.updateEntry(entryId, typeId, reps, localDateIso, timestampMillis)
                .onFailure { messageFlow.value = it.message ?: "Could not update entry." }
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

    fun clearMessage() {
        messageFlow.value = null
    }

    class Factory(
        private val repository: PushUpRepository,
        private val preferencesManager: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(repository, preferencesManager) as T
        }
    }
}

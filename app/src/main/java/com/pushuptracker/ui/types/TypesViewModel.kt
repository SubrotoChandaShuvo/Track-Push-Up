package com.pushuptracker.ui.types

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.repository.PushUpRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TypesUiState(
    val activeTypes: List<PushUpTypeEntity> = emptyList(),
    val hiddenTypes: List<PushUpTypeEntity> = emptyList(),
    val message: String? = null
)

class TypesViewModel(
    private val repository: PushUpRepository
) : ViewModel() {

    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TypesUiState> = combine(
        repository.observeAllTypes(),
        messageFlow
    ) { allTypes, message ->
        TypesUiState(
            activeTypes = allTypes.filter { !it.isHidden },
            hiddenTypes = allTypes.filter { it.isHidden },
            message = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TypesUiState()
    )

    fun addCustomType(name: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addCustomType(name)
                .onSuccess {
                    messageFlow.value = "Added \"${name.trim()}\"."
                    onSuccess()
                }
                .onFailure {
                    messageFlow.value = it.message ?: "Could not add type."
                }
        }
    }

    fun renameType(id: Long, newName: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.renameType(id, newName)
                .onSuccess {
                    messageFlow.value = "Renamed to \"${newName.trim()}\"."
                    onSuccess()
                }
                .onFailure {
                    messageFlow.value = it.message ?: "Could not rename type."
                }
        }
    }

    fun toggleHidden(type: PushUpTypeEntity) {
        viewModelScope.launch {
            val newHidden = !type.isHidden
            repository.setTypeHidden(type.id, newHidden)
            messageFlow.value = if (newHidden) {
                "\"${type.name}\" hidden. Past records are kept."
            } else {
                "\"${type.name}\" is visible again."
            }
        }
    }

    fun clearMessage() {
        messageFlow.value = null
    }

    class Factory(
        private val repository: PushUpRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TypesViewModel(repository) as T
        }
    }
}


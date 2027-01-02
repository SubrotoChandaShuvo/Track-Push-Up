package com.pushuptracker.ui.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pushuptracker.data.backup.BackupPayload
import com.pushuptracker.data.backup.BackupSerializer
import com.pushuptracker.data.backup.BackupSerializer.toEntities
import com.pushuptracker.data.repository.PushUpRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BackupUiState(
    val isWorking: Boolean = false,
    val pendingImport: BackupPayload? = null,
    val message: String? = null
)

class BackupViewModel(
    private val repository: PushUpRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState.asStateFlow()

    fun exportToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val types = repository.getAllTypes()
                    val entries = repository.getAllEntries()
                    val sessions = repository.getAllSessions()
                    val json = BackupSerializer.encode(types, entries, sessions)
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: error("Could not open file for writing.")
                    entries.size
                }
            }
            _uiState.update {
                it.copy(
                    isWorking = false,
                    message = result.fold(
                        onSuccess = { count -> "Exported $count entries successfully." },
                        onFailure = { err -> "Export failed: ${err.message}" }
                    )
                )
            }
        }
    }

    fun loadImportPreview(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Could not open selected file.")
                    BackupSerializer.decode(content).getOrThrow()
                }
            }
            _uiState.update {
                result.fold(
                    onSuccess = { payload ->
                        it.copy(isWorking = false, pendingImport = payload)
                    },
                    onFailure = { err ->
                        it.copy(isWorking = false, message = "Invalid backup file: ${err.message}")
                    }
                )
            }
        }
    }

    fun confirmImport() {
        val payload = _uiState.value.pendingImport ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, pendingImport = null) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val (types, entries, sessions) = payload.toEntities()
                    repository.replaceAllData(types, entries, sessions)
                    entries.size
                }
            }
            _uiState.update {
                it.copy(
                    isWorking = false,
                    message = result.fold(
                        onSuccess = { count -> "Restored $count entries." },
                        onFailure = { err -> "Import failed: ${err.message}" }
                    )
                )
            }
        }
    }

    fun cancelImport() {
        _uiState.update { it.copy(pendingImport = null) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    class Factory(
        private val repository: PushUpRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BackupViewModel(repository) as T
        }
    }
}


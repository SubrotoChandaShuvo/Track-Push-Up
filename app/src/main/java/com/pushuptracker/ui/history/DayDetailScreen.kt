package com.pushuptracker.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.ui.components.ConfirmDeleteDialog
import com.pushuptracker.ui.components.EmptyStateCard
import com.pushuptracker.ui.components.EntryRowCard
import com.pushuptracker.ui.components.LogEntryBottomSheet
import com.pushuptracker.ui.components.TypeTotalRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(
    localDate: String,
    viewModel: HistoryViewModel,
    onBack: () -> Unit
) {
    val detailFlow = remember(localDate) { viewModel.observeDayDetail(localDate) }
    val state by detailFlow.collectAsStateWithLifecycle()

    var showSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<EntryWithType?>(null) }
    var pendingDelete by remember { mutableStateOf<EntryWithType?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(DateFormatters.formatFriendlyDate(localDate)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingEntry = null
                    showSheet = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = DateFormatters.formatFullDate(localDate),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.dayTotal.toString(),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (state.dayTotal == 1) "push-up" else "push-ups",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            if (state.entries.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.FitnessCenter,
                        title = "No entries on this day",
                        message = "Tap Add to log push-ups for ${DateFormatters.formatFullDate(localDate)}."
                    )
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "By type",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.typeTotals, key = { "type_${it.typeId}" }) { typeTotal ->
                    TypeTotalRow(typeTotal = typeTotal)
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Entries",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.entries, key = { "entry_${it.id}" }) { entry ->
                    EntryRowCard(
                        entry = entry,
                        onEdit = {
                            editingEntry = entry
                            showSheet = true
                        },
                        onDelete = { pendingDelete = entry }
                    )
                }
            }
        }
    }

    if (showSheet) {
        val currentEdit = editingEntry
        val selectableTypes = if (currentEdit != null) {
            state.allTypes.filter { !it.isHidden || it.id == currentEdit.typeId }
        } else {
            state.allTypes.filter { !it.isHidden }
        }

        LogEntryBottomSheet(
            availableTypes = selectableTypes,
            customQuickIncrement = state.customQuickIncrement,
            onUpdateCustomIncrement = viewModel::updateCustomQuickIncrement,
            initialDateIso = localDate,
            editingEntry = currentEdit,
            onSave = { typeId, reps, dateIso, timestampMillis ->
                if (currentEdit != null) {
                    viewModel.updateEntry(currentEdit.id, typeId, reps, dateIso, timestampMillis)
                } else {
                    viewModel.addEntry(typeId, reps, dateIso, timestampMillis)
                }
                showSheet = false
                editingEntry = null
            },
            onDelete = { entry ->
                viewModel.deleteEntry(entry.id)
                showSheet = false
                editingEntry = null
            },
            onDismiss = {
                showSheet = false
                editingEntry = null
            }
        )
    }

    pendingDelete?.let { entry ->
        ConfirmDeleteDialog(
            title = "Delete entry?",
            message = "Delete ${entry.reps} ${entry.typeName} push-ups?",
            onConfirm = {
                viewModel.deleteEntry(entry.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}


package com.pushuptracker.ui.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.domain.model.DurationUtils
import com.pushuptracker.ui.components.ConfirmDeleteDialog
import com.pushuptracker.ui.components.EmptyStateCard
import com.pushuptracker.ui.components.EntryRowCard
import com.pushuptracker.ui.components.LogEntryBottomSheet
import com.pushuptracker.ui.components.TypeTotalRow

@Composable
fun TodayScreen(
    viewModel: TodayViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<EntryWithType?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<EntryWithType?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingEntry = null
                    showAddSheet = true
                },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("LOG SET", fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.height(56.dp)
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
                top = 16.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = DateFormatters.formatFullDate(uiState.todayIso),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = viewModel::toggleDarkMode,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = if (uiState.isDarkMode) "Switch to Light mode" else "Switch to Night mode",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Gym Scoreboard Hero Total Card
            item {
                val heroGradient = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surface
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(heroGradient)
                        .padding(vertical = 30.dp, horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TODAY'S VOLUME",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AnimatedContent(
                            targetState = uiState.todayTotal,
                            transitionSpec = {
                                (fadeIn() + slideInVertically { it / 2 }) togetherWith
                                    (fadeOut() + slideOutVertically { -it / 2 })
                            },
                            label = "today_total_anim"
                        ) { count ->
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        val setsCount = uiState.todayEntries.size
                        val repsLabel = if (uiState.todayTotal == 1) "REP" else "REPS"
                        val setsLabel = when (setsCount) {
                            0 -> "READY FOR SET #1"
                            1 -> "1 SET LOGGED"
                            else -> "$setsCount SETS LOGGED"
                        }
                        Text(
                            text = "$repsLabel  ·  $setsLabel",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (uiState.todayExerciseSeconds > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "EXERCISE TIME: ${DurationUtils.formatCompact(uiState.todayExerciseSeconds)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (uiState.typeTotals.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Outlined.FitnessCenter,
                        title = "No push-ups logged today",
                        message = "Tap Add to log your first set and kick off today's streak.",
                        actionLabel = "Add push-ups",
                        onActionClick = {
                            editingEntry = null
                            showAddSheet = true
                        }
                    )
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "By type",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(uiState.typeTotals, key = { "type_${it.typeId}" }) { typeTotal ->
                    TypeTotalRow(typeTotal = typeTotal)
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Today's entries",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(uiState.todayEntries, key = { "entry_${it.id}" }) { entry ->
                    EntryRowCard(
                        entry = entry,
                        onEdit = {
                            editingEntry = entry
                            showAddSheet = true
                        },
                        onDelete = { pendingDeleteEntry = entry }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        val currentEdit = editingEntry
        val selectableTypes = if (currentEdit != null) {
            uiState.allTypes.filter { !it.isHidden || it.id == currentEdit.typeId }
        } else {
            uiState.allTypes.filter { !it.isHidden }
        }

        LogEntryBottomSheet(
            availableTypes = selectableTypes,
            customQuickIncrement = uiState.customQuickIncrement,
            onUpdateCustomIncrement = viewModel::updateCustomQuickIncrement,
            initialDateIso = uiState.todayIso,
            editingEntry = currentEdit,
            onSave = { typeId, reps, dateIso, timestampMillis ->
                if (currentEdit != null) {
                    viewModel.updateEntry(currentEdit.id, typeId, reps, dateIso, timestampMillis)
                } else {
                    viewModel.addEntry(typeId, reps, dateIso, timestampMillis)
                }
                showAddSheet = false
                editingEntry = null
            },
            onDelete = { entry ->
                viewModel.deleteEntry(entry.id)
                showAddSheet = false
                editingEntry = null
            },
            onDismiss = {
                showAddSheet = false
                editingEntry = null
            }
        )
    }

    pendingDeleteEntry?.let { entry ->
        ConfirmDeleteDialog(
            title = "Delete entry?",
            message = "Delete ${entry.reps} ${entry.typeName} push-ups?",
            onConfirm = {
                viewModel.deleteEntry(entry.id)
                pendingDeleteEntry = null
            },
            onDismiss = { pendingDeleteEntry = null }
        )
    }
}

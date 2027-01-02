package com.pushuptracker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pushuptracker.data.local.entity.PushUpTypeEntity
import com.pushuptracker.data.local.model.EntryWithType
import com.pushuptracker.domain.model.DateFormatters
import com.pushuptracker.domain.model.PushUpValidation
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogEntryBottomSheet(
    availableTypes: List<PushUpTypeEntity>,
    customQuickIncrement: Int,
    onUpdateCustomIncrement: (Int) -> Unit,
    initialDateIso: String = DateFormatters.todayIso(),
    editingEntry: EntryWithType? = null,
    onSave: (typeId: Long, reps: Int, localDateIso: String, timestampMillis: Long) -> Unit,
    onDelete: ((EntryWithType) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { LocalDate.now() }

    val initialTypeId = editingEntry?.typeId
        ?: availableTypes.firstOrNull { !it.isHidden }?.id
        ?: availableTypes.firstOrNull()?.id
        ?: 0L

    var selectedTypeId by remember { mutableStateOf(initialTypeId) }
    var repsText by remember { mutableStateOf(editingEntry?.reps?.toString() ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val initialDate = remember(editingEntry, initialDateIso) {
        val raw = editingEntry?.localDate ?: initialDateIso
        runCatching { DateFormatters.parseIsoDate(raw) }.getOrDefault(today)
    }
    val initialTime = remember(editingEntry) {
        if (editingEntry != null) {
            DateFormatters.millisToLocalTime(editingEntry.timestampMillis)
        } else {
            LocalTime.now().withSecond(0).withNano(0)
        }
    }

    var selectedDate by remember { mutableStateOf(initialDate) }
    var selectedTime by remember { mutableStateOf(initialTime) }

    var typeMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val selectedType = availableTypes.find { it.id == selectedTypeId }

    fun applyQuickAdd(increment: Int) {
        val current = repsText.trim().toIntOrNull() ?: 0
        val next = (current + increment).coerceAtMost(PushUpValidation.MAX_REPS)
        repsText = next.toString()
        errorMessage = null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingEntry != null) "Edit Entry" else "Log Push-Ups",
                    style = MaterialTheme.typography.titleLarge
                )
                if (editingEntry != null && onDelete != null) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete entry",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Type dropdown selector
            ExposedDropdownMenuBox(
                expanded = typeMenuExpanded,
                onExpandedChange = { typeMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedType?.let {
                        if (it.isHidden) "${it.name} (hidden)" else it.name
                    } ?: "Select type",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Push-up type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeMenuExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = typeMenuExpanded,
                    onDismissRequest = { typeMenuExpanded = false }
                ) {
                    availableTypes.forEach { type ->
                        DropdownMenuItem(
                            leadingIcon = { PushUpTypeIcon(typeName = type.name, size = 30.dp) },
                            text = {
                                Text(if (type.isHidden) "${type.name} (hidden)" else type.name)
                            },
                            onClick = {
                                selectedTypeId = type.id
                                typeMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Reps input
            OutlinedTextField(
                value = repsText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 4) {
                        repsText = input
                        errorMessage = null
                    }
                },
                label = { Text("Reps (1–1000)") },
                placeholder = { Text("e.g. 20") },
                singleLine = true,
                isError = errorMessage != null,
                supportingText = errorMessage?.let { msg -> { Text(msg) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Quick increment buttons: +5, +10, +20, +Custom (with edit button)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(5, 10, 20).forEach { inc ->
                    FilledTonalButton(onClick = { applyQuickAdd(inc) }) {
                        Text("+$inc")
                    }
                }
                FilledTonalButton(onClick = { applyQuickAdd(customQuickIncrement) }) {
                    Text("+$customQuickIncrement")
                }
                IconButton(onClick = { showCustomDialog = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit custom quick button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Date and Time selectors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    val dateIso = DateFormatters.toIsoDate(selectedDate)
                    Text(DateFormatters.formatFriendlyDate(dateIso, today))
                }
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    val millis = DateFormatters.combineDateAndTimeToMillis(selectedDate, selectedTime)
                    Text(DateFormatters.formatTime(millis))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        if (selectedType == null) {
                            errorMessage = "Please select a push-up type."
                            return@Button
                        }
                        val reps = PushUpValidation.parseAndValidateReps(repsText)
                            .getOrElse {
                                errorMessage = it.message
                                return@Button
                            }
                        if (!PushUpValidation.isAllowedDate(selectedDate, today)) {
                            errorMessage = "Future dates are not allowed."
                            return@Button
                        }
                        val dateIso = DateFormatters.toIsoDate(selectedDate)
                        val timestamp = DateFormatters.combineDateAndTimeToMillis(selectedDate, selectedTime)
                        onSave(selectedType.id, reps, dateIso, timestamp)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (editingEntry != null) "Update" else "Save")
                }
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = DateFormatters.localDateToUtcMillis(today)
        val initialUtcMillis = DateFormatters.localDateToUtcMillis(selectedDate)
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = DateFormatters.utcMillisToLocalDate(millis)
                            if (PushUpValidation.isAllowedDate(picked, today)) {
                                selectedDate = picked
                            }
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select Time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    if (showCustomDialog) {
        CustomIncrementDialog(
            currentValue = customQuickIncrement,
            onSave = { newValue ->
                onUpdateCustomIncrement(newValue)
                showCustomDialog = false
            },
            onDismiss = { showCustomDialog = false }
        )
    }

    if (showDeleteConfirm && editingEntry != null && onDelete != null) {
        ConfirmDeleteDialog(
            title = "Delete entry?",
            message = "Delete ${editingEntry.reps} ${editingEntry.typeName} push-ups?",
            onConfirm = {
                showDeleteConfirm = false
                onDelete(editingEntry)
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
private fun CustomIncrementDialog(
    currentValue: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var valueText by remember { mutableStateOf(currentValue.toString()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom quick button") },
        text = {
            Column {
                Text(
                    text = "Set the reps added when you tap the custom button.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        if (it.all { ch -> ch.isDigit() } && it.length <= 4) {
                            valueText = it
                            error = null
                        }
                    },
                    label = { Text("Reps (1–1000)") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val valid = PushUpValidation.parseAndValidateReps(valueText)
                        .getOrElse {
                            error = it.message
                            return@Button
                        }
                    onSave(valid)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}


package com.example.expensetrackerapp.presentation.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.presentation.AddExpenseUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    uiState: AddExpenseUiState,
    onAmountChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onDateChange: (LocalDate) -> Unit,
    onEventExpenseToggle: (Boolean) -> Unit,
    onEventSelected: (Long?) -> Unit,
    onShowNewEventForm: () -> Unit,
    onCancelNewEvent: () -> Unit,
    onNewEventNameChange: (String) -> Unit,
    onNewEventCurrencyChange: (String) -> Unit,
    onNewEventStartDateChange: (LocalDate) -> Unit,
    onNewEventEndDateChange: (LocalDate) -> Unit,
    onCreateNewEvent: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.date.toEpochDay() * 86400000L
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        onDateChange(LocalDate.ofEpochDay(millis / 86400000L))
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (uiState.editingExpense != null) stringResource(R.string.edit_expense)
                       else stringResource(R.string.add_expense),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = uiState.amount,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.amount_label, uiState.defaultCurrency)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = uiState.amountError != null,
                supportingText = uiState.amountError?.let { { Text(stringResource(it)) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.date.format(dateFormatter),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.date_label)) },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.pick_date_content_desc))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                label = { Text(stringResource(R.string.description_optional)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            DropdownMenuField(
                label = stringResource(R.string.category_optional),
                selectedText = uiState.categories.find { it.id == uiState.selectedCategoryId }?.name
                    ?: stringResource(R.string.none)
            ) { dismiss ->
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.none)) },
                    onClick = { onCategorySelected(null); dismiss() }
                )
                uiState.categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category.name) },
                        onClick = { onCategorySelected(category.id); dismiss() }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = uiState.expenseTarget == AddExpenseUiState.ExpenseTarget.Regular,
                    onClick = { onEventExpenseToggle(false) },
                    label = { Text(stringResource(R.string.type_regular)) }
                )
                FilterChip(
                    selected = uiState.expenseTarget is AddExpenseUiState.ExpenseTarget.EventExpense,
                    onClick = { onEventExpenseToggle(true) },
                    label = { Text(stringResource(R.string.type_event)) }
                )
            }

            val target = uiState.expenseTarget
            if (target is AddExpenseUiState.ExpenseTarget.EventExpense) {
                val activeEvents = uiState.events.filter { it.isActive }
                val inactiveEvents = uiState.events.filter { !it.isActive }
                val selectedEvent = uiState.events.find { it.id == target.selectedEventId }

                DropdownMenuField(
                    label = stringResource(R.string.event_label),
                    selectedText = if (selectedEvent != null)
                        "${selectedEvent.name} (${selectedEvent.currency})"
                    else stringResource(R.string.select_event)
                ) { dismiss ->
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.new_event_menu_item)) },
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        onClick = { onShowNewEventForm(); dismiss() }
                    )
                    activeEvents.forEach { event ->
                        DropdownMenuItem(
                            text = { Text("${event.name} (${event.currency})") },
                            onClick = { onEventSelected(event.id); dismiss() }
                        )
                    }
                    inactiveEvents.forEach { event ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "${event.name} (${event.currency})",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            },
                            onClick = { onEventSelected(event.id); dismiss() }
                        )
                    }
                }

                AnimatedVisibility(
                    visible = target.formState is AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    val form = target.formState as? AddExpenseUiState.ExpenseTarget.EventExpense.FormState.CreatingEvent
                    if (form != null) {
                        NewEventSubForm(
                            name = form.name,
                            currency = form.currency,
                            startDate = form.startDate,
                            endDate = form.endDate,
                            nameError = form.nameError,
                            currencyError = form.currencyError,
                            dateError = form.dateError,
                            onNameChange = onNewEventNameChange,
                            onCurrencyChange = onNewEventCurrencyChange,
                            onStartDateChange = onNewEventStartDateChange,
                            onEndDateChange = onNewEventEndDateChange,
                            onCancel = onCancelNewEvent,
                            onCreate = onCreateNewEvent
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = onSave,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        if (uiState.editingExpense != null) stringResource(R.string.update)
                        else stringResource(R.string.save)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewEventSubForm(
    name: String,
    currency: String,
    startDate: LocalDate?,
    endDate: LocalDate?,
    @StringRes nameError: Int?,
    @StringRes currencyError: Int?,
    @StringRes dateError: Int?,
    onNameChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onCancel: () -> Unit,
    onCreate: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }

    if (showStartDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate?.toEpochDay()?.times(86400000L)
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onStartDateChange(LocalDate.ofEpochDay(millis / 86400000L))
                    }
                    showStartDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showEndDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = endDate?.toEpochDay()?.times(86400000L)
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onEndDateChange(LocalDate.ofEpochDay(millis / 86400000L))
                    }
                    showEndDatePicker = false
                }) { Text(stringResource(R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            }
        ) {
            DatePicker(state = state)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.new_event_title), style = MaterialTheme.typography.titleSmall)

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.event_name_label)) },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(stringResource(it)) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = currency,
                onValueChange = onCurrencyChange,
                label = { Text(stringResource(R.string.currency_input_label)) },
                isError = currencyError != null,
                supportingText = currencyError?.let { { Text(stringResource(it)) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = startDate?.format(dateFormatter) ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.start_date_label)) },
                isError = dateError != null,
                trailingIcon = {
                    IconButton(onClick = { showStartDatePicker = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.pick_start_date_content_desc))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = endDate?.format(dateFormatter) ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.end_date_label)) },
                isError = dateError != null,
                supportingText = dateError?.let { { Text(stringResource(it)) } },
                trailingIcon = {
                    IconButton(onClick = { showEndDatePicker = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = stringResource(R.string.pick_end_date_content_desc))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = onCreate,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(stringResource(R.string.create))
                }
            }
        }
    }
}

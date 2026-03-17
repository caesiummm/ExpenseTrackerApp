package com.example.expensetrackerapp.presentation.fixedcost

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapp.ExpenseTrackerApp
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.core.util.CurrencyFormatter
import com.example.expensetrackerapp.domain.model.Category
import com.example.expensetrackerapp.domain.model.FixedCost
import com.example.expensetrackerapp.presentation.component.ConfirmDeleteDialog
import com.example.expensetrackerapp.presentation.component.DropdownMenuField

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FixedCostScreen(modifier: Modifier = Modifier) {
    val container = (LocalContext.current.applicationContext as ExpenseTrackerApp).container
    val vm: FixedCostViewModel = viewModel(factory = FixedCostViewModel.factory(container))
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        FixedCostUiState.Loading -> Box(Modifier.fillMaxSize()) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        }
        is FixedCostUiState.Ready -> {
            state.pendingDeleteFixedCost?.let { pending ->
                ConfirmDeleteDialog(
                    title = stringResource(R.string.delete_fixed_cost),
                    message = stringResource(R.string.delete_fixed_cost_message, pending.name),
                    onConfirm = vm::confirmDelete,
                    onDismiss = vm::cancelDelete
                )
            }

            when (val sheet = state.sheetState) {
                is FixedCostUiState.Ready.SheetState.AddNew ->
                    AddEditFixedCostSheet(
                        editingFixedCost = null,
                        categories = state.categories,
                        currency = state.defaultCurrency,
                        onSave = vm::saveFixedCost,
                        onDismiss = vm::closeSheet
                    )
                is FixedCostUiState.Ready.SheetState.Editing ->
                    AddEditFixedCostSheet(
                        editingFixedCost = sheet.fixedCost,
                        categories = state.categories,
                        currency = state.defaultCurrency,
                        onSave = vm::saveFixedCost,
                        onDismiss = vm::closeSheet
                    )
                FixedCostUiState.Ready.SheetState.Closed -> Unit
            }

            val categoryById = remember(state.categories) { state.categories.associateBy { it.id } }

            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.fixedCosts.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.no_fixed_costs),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        items(state.fixedCosts, key = { it.id }) { fixedCost ->
                            FixedCostRow(
                                fixedCost = fixedCost,
                                currency = state.defaultCurrency,
                                categoryName = categoryById[fixedCost.categoryId]?.name,
                                onToggle = { vm.toggleActive(fixedCost.id, it) },
                                onEdit = { vm.openEditSheet(fixedCost) },
                                onDelete = { vm.requestDelete(fixedCost) }
                            )
                        }
                    }
                    item { Spacer(Modifier.height(88.dp)) }
                }

                FloatingActionButton(
                    onClick = vm::openAddSheet,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_fixed_cost))
                }
            }
        }
    }
}

@Composable
private fun FixedCostRow(
    fixedCost: FixedCost,
    currency: String,
    categoryName: String?,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (fixedCost.isActive)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fixedCost.name,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (categoryName != null) {
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = CurrencyFormatter.format(fixedCost.amount, currency),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Switch(checked = fixedCost.isActive, onCheckedChange = onToggle)
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit_content_desc))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_content_desc), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditFixedCostSheet(
    editingFixedCost: FixedCost?,
    categories: List<Category>,
    currency: String,
    onSave: (name: String, amount: Double, categoryId: Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    var name by remember { mutableStateOf(editingFixedCost?.name ?: "") }
    var amount by remember { mutableStateOf(editingFixedCost?.amount?.toString() ?: "") }
    var selectedCategoryId by remember { mutableStateOf(editingFixedCost?.categoryId) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val errorNameRequired = stringResource(R.string.error_name_required)
    val errorInvalidAmount = stringResource(R.string.error_invalid_amount)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingFixedCost == null) stringResource(R.string.add_fixed_cost) else stringResource(R.string.edit_fixed_cost),
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; nameError = null },
                label = { Text(stringResource(R.string.name_label)) },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it; amountError = null },
                label = { Text(stringResource(R.string.amount_label, currency)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = amountError != null,
                supportingText = amountError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            DropdownMenuField(
                label = stringResource(R.string.category_optional),
                selectedText = categories.find { it.id == selectedCategoryId }?.name ?: stringResource(R.string.none)
            ) { dismiss ->
                DropdownMenuItem(text = { Text(stringResource(R.string.none)) }, onClick = { selectedCategoryId = null; dismiss() })
                categories.forEach { cat ->
                    DropdownMenuItem(text = { Text(cat.name) }, onClick = { selectedCategoryId = cat.id; dismiss() })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = {
                        val amountDouble = amount.toDoubleOrNull()
                        var hasError = false
                        if (name.isBlank()) { nameError = errorNameRequired; hasError = true }
                        if (amountDouble == null || amountDouble <= 0) { amountError = errorInvalidAmount; hasError = true }
                        if (!hasError && amountDouble != null) {
                            onSave(name.trim(), amountDouble, selectedCategoryId)
                        }
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

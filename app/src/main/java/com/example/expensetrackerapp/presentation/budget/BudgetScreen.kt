package com.example.expensetrackerapp.presentation.budget

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapp.ExpenseTrackerApp
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.core.util.CategoryIconMap
import com.example.expensetrackerapp.core.util.CurrencyFormatter
import com.example.expensetrackerapp.domain.model.BudgetSummaryItem
import com.example.expensetrackerapp.domain.model.Category
import com.example.expensetrackerapp.presentation.component.ConfirmDeleteDialog

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BudgetScreen(modifier: Modifier = Modifier) {
    val container = (LocalContext.current.applicationContext as ExpenseTrackerApp).container
    val vm: BudgetViewModel = viewModel(factory = BudgetViewModel.factory(container))
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        BudgetUiState.Loading -> Box(Modifier.fillMaxSize()) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        }
        is BudgetUiState.Ready -> {
            when (val modal = state.modalState) {
                is BudgetUiState.Ready.ModalState.EditBudget ->
                    SetBudgetSheet(
                        categoryName = modal.categoryName,
                        currentLimit = modal.currentLimit,
                        currency = state.defaultCurrency,
                        onLimitChange = vm::onLimitChange,
                        onSave = vm::saveBudget,
                        onDismiss = vm::closeSheet
                    )
                is BudgetUiState.Ready.ModalState.AddCategory ->
                    AddCategorySheet(
                        name = modal.name,
                        selectedIconKey = modal.iconKey,
                        nameError = modal.nameError,
                        onNameChange = vm::onNewCategoryNameChange,
                        onIconSelected = vm::onNewCategoryIconSelected,
                        onSave = vm::saveNewCategory,
                        onDismiss = vm::closeAddCategorySheet
                    )
                is BudgetUiState.Ready.ModalState.DeleteCategory ->
                    ConfirmDeleteDialog(
                        title = stringResource(R.string.delete_category),
                        message = stringResource(R.string.delete_category_message, modal.category.name),
                        onConfirm = vm::confirmDeleteCategory,
                        onDismiss = vm::cancelDeleteCategory
                    )
                BudgetUiState.Ready.ModalState.None -> Unit
            }

            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.budgetSummaryItems.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stringResource(R.string.budgeted), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = stringResource(R.string.budget_total, CurrencyFormatter.format(state.totalBudget, state.defaultCurrency)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        items(state.budgetSummaryItems, key = { it.category.id }) { item ->
                            BudgetProgressTile(
                                item = item,
                                currency = state.defaultCurrency,
                                onClick = {
                                    vm.openSetBudgetSheet(item.category.id, item.category.name, item.monthlyLimit)
                                },
                                onDelete = { vm.requestDeleteCategory(item.category) }
                            )
                        }
                    }

                    if (state.unbudgetedCategories.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.unbudgeted), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                        }
                        items(state.unbudgetedCategories, key = { it.id }) { category ->
                            UnbudgetedCategoryTile(
                                category = category,
                                onClick = { vm.openSetBudgetSheet(category.id, category.name, null) },
                                onDelete = { vm.requestDeleteCategory(category) }
                            )
                        }
                    }

                    if (state.budgetSummaryItems.isEmpty() && state.unbudgetedCategories.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.no_categories),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    item { Spacer(Modifier.height(88.dp)) }
                }

                FloatingActionButton(
                    onClick = vm::openAddCategorySheet,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_category))
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressTile(
    item: BudgetSummaryItem,
    currency: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isOverBudget = item.progressFraction >= 1f
    val progressColor = if (isOverBudget) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.category.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(
                    text = "${CurrencyFormatter.format(item.spent, currency)} / ${CurrencyFormatter.format(item.monthlyLimit, currency)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOverBudget) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.category.isDefault) {
                    IconButton(onClick = {}, enabled = false) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = stringResource(R.string.default_category_content_desc),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                } else {
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.delete_category_content_desc),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { item.progressFraction },
                modifier = Modifier.fillMaxWidth(),
                color = progressColor
            )
        }
    }
}

@Composable
private fun UnbudgetedCategoryTile(
    category: Category,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(category.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                text = stringResource(R.string.tap_to_set_budget),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (category.isDefault) {
                IconButton(onClick = {}, enabled = false) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = stringResource(R.string.default_category_content_desc),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            } else {
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete_category_content_desc),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCategorySheet(
    name: String,
    selectedIconKey: String,
    nameError: String?,
    onNameChange: (String) -> Unit,
    onIconSelected: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.add_category), style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.category_name_label)) },
                isError = nameError != null,
                supportingText = nameError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                stringResource(R.string.select_icon),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                modifier = Modifier.height(240.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CategoryIconMap.ALL_CATEGORY_ICONS) { iconKey ->
                    val isSelected = iconKey == selectedIconKey
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onIconSelected(iconKey) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(CategoryIconMap.resolve(iconKey)),
                            contentDescription = iconKey,
                            modifier = Modifier.size(28.dp),
                            tint = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = onSave,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetBudgetSheet(
    categoryName: String,
    currentLimit: String,
    currency: String,
    onLimitChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.set_budget_for, categoryName),
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = currentLimit,
                onValueChange = onLimitChange,
                label = { Text(stringResource(R.string.monthly_limit_label, currency)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                Button(
                    onClick = onSave,
                    enabled = (currentLimit.toDoubleOrNull() ?: 0.0) > 0,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}

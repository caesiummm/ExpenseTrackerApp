package com.example.expensetrackerapp.presentation.overview

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetrackerapp.ExpenseTrackerApp
import com.example.expensetrackerapp.R
import com.example.expensetrackerapp.core.util.CurrencyFormatter
import com.example.expensetrackerapp.domain.model.Event
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import com.example.expensetrackerapp.domain.model.TrendPoint
import com.example.expensetrackerapp.presentation.component.ConfirmDeleteDialog
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OverviewScreen(
    modifier: Modifier = Modifier,
    onExpenseClick: (ExpenseEntry) -> Unit = {}
) {
    val container = (LocalContext.current.applicationContext as ExpenseTrackerApp).container
    val vm: OverviewViewModel = viewModel(factory = OverviewViewModel.factory(container))
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        OverviewUiState.Loading -> Box(Modifier.fillMaxSize()) {
            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
        }
        is OverviewUiState.Ready -> {
            val vs = state.viewState
            if (vs is OverviewUiState.Ready.ViewState.EventDetail && vs.showDeleteDialog) {
                ConfirmDeleteDialog(
                    title = stringResource(R.string.delete_event),
                    message = stringResource(R.string.delete_event_message, vs.event.name, vs.expenses.size),
                    onConfirm = vm::confirmDeleteEvent,
                    onDismiss = vm::cancelDeleteEvent
                )
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    ViewSelectorDropdown(
                        allEvents = state.allEvents,
                        selectedEventId = (state.viewState as? OverviewUiState.Ready.ViewState.EventDetail)?.event?.id,
                        onViewSelected = vm::onViewSelected
                    )
                }

                when (vs) {
                    is OverviewUiState.Ready.ViewState.RegularExpenses -> {
                        item {
                            AvailableToSpendCard(
                                amount = vs.availableToSpend,
                                currency = state.defaultCurrency
                            )
                        }

                        item {
                            SectionHeader(stringResource(R.string.monthly_trend))
                            Spacer(Modifier.height(8.dp))
                            if (vs.trendPoints.isEmpty()) {
                                EmptyStateText(stringResource(R.string.no_expense_data))
                            } else {
                                TrendChart(
                                    trendPoints = vs.trendPoints,
                                    currency = state.defaultCurrency
                                )
                            }
                        }

                        item {
                            SectionHeader(stringResource(R.string.recent_expenses))
                            Spacer(Modifier.height(8.dp))
                        }

                        if (vs.recentExpenses.isEmpty()) {
                            item {
                                EmptyStateText(stringResource(R.string.no_expenses_this_month))
                            }
                        } else {
                            items(vs.recentExpenses, key = { it.id }) { expense ->
                                ExpenseEntryRow(
                                    expense = expense,
                                    currency = state.defaultCurrency,
                                    onClick = { onExpenseClick(expense) }
                                )
                            }
                        }
                    }

                    is OverviewUiState.Ready.ViewState.EventDetail -> {
                        item {
                            EventTotalCard(
                                expenses = vs.expenses,
                                currency = vs.event.currency
                            )
                        }

                        item {
                            EventInfoRow(event = vs.event, expenseCount = vs.expenses.size)
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionHeader(stringResource(R.string.expenses_section_header))
                                EventOverflowMenu(
                                    onDeleteEvent = { vm.requestDeleteEvent() }
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                        }

                        if (vs.expenses.isEmpty()) {
                            item {
                                EmptyStateText(stringResource(R.string.no_expenses_for_event))
                            }
                        } else {
                            val sortedExpenses = vs.expenses.sortedByDescending { it.date }
                            items(sortedExpenses, key = { it.id }) { expense ->
                                EventExpenseRow(
                                    expense = expense,
                                    currency = vs.event.currency,
                                    onDelete = { vm.deleteEventExpense(expense) },
                                    onClick = { onExpenseClick(expense) }
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(88.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewSelectorDropdown(
    allEvents: List<Event>,
    selectedEventId: Long?,
    onViewSelected: (Long?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val regularExpensesLabel = stringResource(R.string.regular_expenses)
    val selectedLabel = if (selectedEventId == null) {
        regularExpensesLabel
    } else {
        allEvents.find { it.id == selectedEventId }?.name ?: regularExpensesLabel
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        Row(
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .clip(RoundedCornerShape(50.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50.dp))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(selectedLabel, style = MaterialTheme.typography.bodyMedium)
            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
        }
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(regularExpensesLabel) },
                onClick = { onViewSelected(null); expanded = false },
                leadingIcon = if (selectedEventId == null) {
                    { Icon(Icons.Filled.Check, contentDescription = null) }
                } else null
            )

            val activeEvents = allEvents.filter { it.isActive }
            val inactiveEvents = allEvents.filter { !it.isActive }

            if (activeEvents.isNotEmpty()) {
                HorizontalDivider()
                activeEvents.forEach { event ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(event.name, modifier = Modifier.weight(1f))
                                Text(
                                    stringResource(R.string.active_indicator),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        onClick = { onViewSelected(event.id); expanded = false },
                        leadingIcon = if (selectedEventId == event.id) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null
                    )
                }
            }

            if (inactiveEvents.isNotEmpty()) {
                HorizontalDivider()
                inactiveEvents.forEach { event ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                event.name,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        },
                        onClick = { onViewSelected(event.id); expanded = false },
                        leadingIcon = if (selectedEventId == event.id) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun EventTotalCard(expenses: List<ExpenseEntry>, currency: String) {
    val total = expenses.sumOf { it.amount }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.total_spent),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = CurrencyFormatter.format(total, currency),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun EventInfoRow(event: Event, expenseCount: Int) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InfoCard(
            label = stringResource(R.string.entries_label),
            value = expenseCount.toString(),
            modifier = Modifier.weight(1f)
        )
        InfoCard(
            label = stringResource(R.string.dates_label),
            value = "${event.startDate.format(dateFormatter)} – ${event.endDate.format(dateFormatter)}",
            modifier = Modifier.weight(2f)
        )
        InfoCard(
            label = stringResource(R.string.status_label),
            value = if (event.isActive) stringResource(R.string.status_active) else stringResource(R.string.status_inactive),
            valueColor = if (event.isActive) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = valueColor,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EventOverflowMenu(onDeleteEvent: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { showMenu = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.event_options_content_desc))
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = {
                    Text(stringResource(R.string.delete_event), color = MaterialTheme.colorScheme.error)
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                onClick = { showMenu = false; onDeleteEvent() }
            )
        }
    }
}

@Composable
private fun EventExpenseRow(
    expense: ExpenseEntry,
    currency: String,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    val expenseFallback = stringResource(R.string.expense_fallback)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.description.ifBlank { expenseFallback },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = expense.date.format(dateFormatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = CurrencyFormatter.format(expense.amount, currency),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.delete_expense_content_desc),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun AvailableToSpendCard(amount: Double, currency: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.available_to_spend),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = CurrencyFormatter.format(amount, currency),
                style = MaterialTheme.typography.headlineLarge,
                color = if (amount < 0) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TrendChart(trendPoints: List<TrendPoint>, currency: String) {
    val maxSpent = trendPoints.maxOfOrNull { it.totalSpent } ?: 1.0
    val barColor = MaterialTheme.colorScheme.primary
    val monthFormatter = DateTimeFormatter.ofPattern("MMM")

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            val totalBars = trendPoints.size
            if (totalBars == 0) return@Canvas
            val spacing = 8.dp.toPx()
            val barWidth = (size.width - spacing * (totalBars - 1)) / totalBars

            trendPoints.forEachIndexed { index, point ->
                val fraction = if (maxSpent > 0) (point.totalSpent / maxSpent).toFloat() else 0f
                val barHeight = size.height * fraction
                val left = index * (barWidth + spacing)
                val top = size.height - barHeight

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            trendPoints.forEach { point ->
                Text(
                    text = point.month.format(monthFormatter),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ExpenseEntryRow(expense: ExpenseEntry, currency: String, onClick: () -> Unit) {
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
    val expenseFallback = stringResource(R.string.expense_fallback)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.description.ifBlank { expenseFallback },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = expense.date.format(dateFormatter),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = CurrencyFormatter.format(expense.amount, currency),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun EmptyStateText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

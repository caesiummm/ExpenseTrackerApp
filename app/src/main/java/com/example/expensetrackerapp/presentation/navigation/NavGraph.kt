package com.example.expensetrackerapp.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.expensetrackerapp.presentation.SharedAddExpenseViewModel
import com.example.expensetrackerapp.presentation.budget.BudgetScreen
import com.example.expensetrackerapp.presentation.component.AddExpenseBottomSheet
import com.example.expensetrackerapp.presentation.component.GlobalFab
import com.example.expensetrackerapp.presentation.fixedcost.FixedCostScreen
import com.example.expensetrackerapp.presentation.overview.OverviewScreen
import com.example.expensetrackerapp.presentation.settings.SettingsScreen

@Composable
fun NavGraph(
    sharedAddExpenseViewModel: SharedAddExpenseViewModel
) {
    val backStack = rememberNavBackStack(Overview)
    val currentKey by remember { derivedStateOf { backStack.lastOrNull() } }
    val addExpenseState by sharedAddExpenseViewModel.uiState.collectAsStateWithLifecycle()

    if (addExpenseState.isSheetOpen) {
        AddExpenseBottomSheet(
            uiState = addExpenseState,
            onAmountChange = sharedAddExpenseViewModel::onAmountChange,
            onDescriptionChange = sharedAddExpenseViewModel::onDescriptionChange,
            onCategorySelected = sharedAddExpenseViewModel::onCategorySelected,
            onDateChange = sharedAddExpenseViewModel::onDateChange,
            onEventExpenseToggle = sharedAddExpenseViewModel::onEventExpenseToggle,
            onEventSelected = sharedAddExpenseViewModel::onEventSelected,
            onShowNewEventForm = sharedAddExpenseViewModel::onShowNewEventForm,
            onCancelNewEvent = sharedAddExpenseViewModel::onCancelNewEvent,
            onNewEventNameChange = sharedAddExpenseViewModel::onNewEventNameChange,
            onNewEventCurrencyChange = sharedAddExpenseViewModel::onNewEventCurrencyChange,
            onNewEventStartDateChange = sharedAddExpenseViewModel::onNewEventStartDateChange,
            onNewEventEndDateChange = sharedAddExpenseViewModel::onNewEventEndDateChange,
            onCreateNewEvent = sharedAddExpenseViewModel::createNewEvent,
            onSave = sharedAddExpenseViewModel::saveExpense,
            onDismiss = sharedAddExpenseViewModel::closeSheet
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    val isSelected = currentKey?.let { it::class == item.route::class } ?: false
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                backStack.removeAll { true }
                                backStack.add(item.route)
                            }
                        },
                        icon = {
                            Icon(imageVector = item.icon, contentDescription = stringResource(item.labelRes))
                        },
                        label = { Text(stringResource(item.labelRes)) }
                    )
                }
            }
        },
        floatingActionButton = {
            GlobalFab(onClick = { sharedAddExpenseViewModel.openSheet() })
        }
    ) { innerPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.padding(innerPadding)
        ) { key: NavKey ->
            when (key) {
                Overview -> NavEntry(key = key) { OverviewScreen(onExpenseClick = sharedAddExpenseViewModel::openSheetForEdit) }
                FixedCosts -> NavEntry(key = key) { FixedCostScreen() }
                Budget -> NavEntry(key = key) { BudgetScreen() }
                Settings -> NavEntry(key = key) { SettingsScreen() }
                else -> NavEntry(key = key) { }
            }
        }
    }
}

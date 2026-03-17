package com.example.expensetrackerapp.core

import android.app.Application
import com.example.expensetrackerapp.data.datastore.AppSettingsDataStore
import com.example.expensetrackerapp.data.local.AppDatabase
import com.example.expensetrackerapp.data.repository.AppSettingsRepository
import com.example.expensetrackerapp.data.repository.AppSettingsRepositoryImpl
import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.data.repository.CategoryBudgetRepositoryImpl
import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.data.repository.CategoryRepositoryImpl
import com.example.expensetrackerapp.data.repository.EventRepository
import com.example.expensetrackerapp.data.repository.EventRepositoryImpl
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepositoryImpl
import com.example.expensetrackerapp.data.repository.FixedCostRepository
import com.example.expensetrackerapp.data.repository.FixedCostRepositoryImpl
import com.example.expensetrackerapp.domain.usecase.budget.DeleteBudgetUseCase
import com.example.expensetrackerapp.domain.usecase.budget.GetBudgetSummaryUseCase
import com.example.expensetrackerapp.domain.usecase.budget.SetBudgetUseCase
import com.example.expensetrackerapp.domain.usecase.category.AddCategoryUseCase
import com.example.expensetrackerapp.domain.usecase.category.DeleteCategoryUseCase
import com.example.expensetrackerapp.domain.usecase.category.GetAllCategoriesUseCase
import com.example.expensetrackerapp.domain.usecase.event.AddEventUseCase
import com.example.expensetrackerapp.domain.usecase.event.DeleteEventWithExpensesUseCase
import com.example.expensetrackerapp.domain.usecase.event.GetActiveEventsUseCase
import com.example.expensetrackerapp.domain.usecase.event.GetAllEventsUseCase
import com.example.expensetrackerapp.domain.usecase.event.UpdateEventUseCase
import com.example.expensetrackerapp.domain.usecase.expense.AddExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.expense.DeleteExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.expense.GetExpensesByEventUseCase
import com.example.expensetrackerapp.domain.usecase.expense.UpdateExpenseUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.AddFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.DeleteFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.GetAllFixedCostsUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.ToggleFixedCostActiveUseCase
import com.example.expensetrackerapp.domain.usecase.fixedcost.UpdateFixedCostUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetAvailableToSpendUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetMonthlyTrendUseCase
import com.example.expensetrackerapp.domain.usecase.overview.GetRecentExpensesUseCase
import com.example.expensetrackerapp.domain.usecase.settings.ExportDataUseCase
import com.example.expensetrackerapp.domain.usecase.settings.GetSettingsUseCase
import com.example.expensetrackerapp.domain.usecase.settings.SetColorPaletteUseCase
import com.example.expensetrackerapp.domain.usecase.settings.SetCurrencyUseCase

class AppContainer(app: Application) {
    private val db = AppDatabase.getInstance(app)
    private val dataStore = AppSettingsDataStore(app)

    val categoryRepository: CategoryRepository = CategoryRepositoryImpl(db.categoryDao())
    val fixedCostRepository: FixedCostRepository = FixedCostRepositoryImpl(db.fixedCostDao())
    val eventRepository: EventRepository = EventRepositoryImpl(db.eventDao())
    val expenseRepository: ExpenseEntryRepository = ExpenseEntryRepositoryImpl(db.expenseEntryDao())
    val budgetRepository: CategoryBudgetRepository = CategoryBudgetRepositoryImpl(db.categoryBudgetDao())
    val settingsRepository: AppSettingsRepository = AppSettingsRepositoryImpl(dataStore)

    // Overview use cases
    val getAvailableToSpend get() = GetAvailableToSpendUseCase(budgetRepository, fixedCostRepository, expenseRepository)
    val getMonthlyTrend get() = GetMonthlyTrendUseCase(expenseRepository)
    val getRecentExpenses get() = GetRecentExpensesUseCase(expenseRepository)

    // Fixed cost use cases
    val getAllFixedCosts get() = GetAllFixedCostsUseCase(fixedCostRepository)
    val addFixedCost get() = AddFixedCostUseCase(fixedCostRepository)
    val updateFixedCost get() = UpdateFixedCostUseCase(fixedCostRepository)
    val deleteFixedCost get() = DeleteFixedCostUseCase(fixedCostRepository)
    val toggleFixedCostActive get() = ToggleFixedCostActiveUseCase(fixedCostRepository)

    // Category use cases
    val getAllCategories get() = GetAllCategoriesUseCase(categoryRepository)
    val addCategory get() = AddCategoryUseCase(categoryRepository)
    val deleteCategory get() = DeleteCategoryUseCase(categoryRepository)

    // Budget use cases
    val setBudget get() = SetBudgetUseCase(budgetRepository)
    val deleteBudget get() = DeleteBudgetUseCase(budgetRepository)
    val getBudgetSummary get() = GetBudgetSummaryUseCase(categoryRepository, budgetRepository, expenseRepository)

    // Expense use cases
    val addExpense get() = AddExpenseUseCase(expenseRepository)
    val updateExpense get() = UpdateExpenseUseCase(expenseRepository)
    val deleteExpense get() = DeleteExpenseUseCase(expenseRepository)
    val getExpensesByEvent get() = GetExpensesByEventUseCase(expenseRepository)

    // Event use cases
    val getAllEvents get() = GetAllEventsUseCase(eventRepository)
    val getActiveEvents get() = GetActiveEventsUseCase(eventRepository)
    val addEvent get() = AddEventUseCase(eventRepository)
    val updateEvent get() = UpdateEventUseCase(eventRepository)
    val deleteEventWithExpenses get() = DeleteEventWithExpensesUseCase(eventRepository)

    // Settings use cases
    val getSettings get() = GetSettingsUseCase(settingsRepository)
    val setCurrency get() = SetCurrencyUseCase(settingsRepository)
    val setColorPalette get() = SetColorPaletteUseCase(settingsRepository)
    val exportData get() = ExportDataUseCase(expenseRepository, categoryRepository)
}

package com.example.expensetrackerapp.domain.usecase.budget

import com.example.expensetrackerapp.core.util.DateUtils
import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.BudgetSummaryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetBudgetSummaryUseCase(
    private val categoryRepo: CategoryRepository,
    private val budgetRepo: CategoryBudgetRepository,
    private val expenseRepo: ExpenseEntryRepository
) {
    operator fun invoke(): Flow<List<BudgetSummaryItem>> {
        val (monthStart, monthEnd) = DateUtils.currentMonthRange()
        return combine(
            categoryRepo.observeAll(),
            budgetRepo.observeAll(),
            expenseRepo.observeRegularThisMonth(monthStart, monthEnd)
        ) { categories, budgets, expenses ->
            budgets.mapNotNull { budget ->
                val category = categories.find { it.id == budget.categoryId } ?: return@mapNotNull null
                val spent = expenses.filter { it.categoryId == budget.categoryId }.sumOf { it.amount }
                BudgetSummaryItem(
                    category = category,
                    monthlyLimit = budget.monthlyLimit,
                    spent = spent
                )
            }
        }
    }
}

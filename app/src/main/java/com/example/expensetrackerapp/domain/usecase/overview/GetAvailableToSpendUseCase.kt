package com.example.expensetrackerapp.domain.usecase.overview

import com.example.expensetrackerapp.core.util.DateUtils
import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.data.repository.FixedCostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetAvailableToSpendUseCase(
    private val budgetRepo: CategoryBudgetRepository,
    private val fixedCostRepo: FixedCostRepository,
    private val expenseRepo: ExpenseEntryRepository
) {
    operator fun invoke(): Flow<Double> {
        val (monthStart, monthEnd) = DateUtils.currentMonthRange()
        return combine(
            budgetRepo.observeTotalBudget(),
            fixedCostRepo.observeActiveTotalAmount(),
            expenseRepo.observeRegularSumThisMonth(monthStart, monthEnd)
        ) { budget, fixed, spent ->
            (budget ?: 0.0) - (fixed ?: 0.0) - (spent ?: 0.0)
        }
    }
}

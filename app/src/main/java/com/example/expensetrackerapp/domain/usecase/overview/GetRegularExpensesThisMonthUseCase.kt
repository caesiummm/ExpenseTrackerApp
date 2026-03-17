package com.example.expensetrackerapp.domain.usecase.overview

import com.example.expensetrackerapp.core.util.DateUtils
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

class GetRegularExpensesThisMonthUseCase(
    private val expenseRepo: ExpenseEntryRepository
) {
    operator fun invoke(): Flow<List<ExpenseEntry>> {
        val (monthStart, monthEnd) = DateUtils.currentMonthRange()
        return expenseRepo.observeRegularThisMonth(monthStart, monthEnd)
    }
}

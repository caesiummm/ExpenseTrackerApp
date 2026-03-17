package com.example.expensetrackerapp.domain.usecase.overview

import com.example.expensetrackerapp.core.util.Constants
import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

class GetRecentExpensesUseCase(
    private val expenseRepo: ExpenseEntryRepository
) {
    operator fun invoke(): Flow<List<ExpenseEntry>> =
        expenseRepo.observeRecentRegular(Constants.RECENT_EXPENSES_LIMIT)
}

package com.example.expensetrackerapp.domain.usecase.expense

import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

class GetExpensesByEventUseCase(private val repo: ExpenseEntryRepository) {
    operator fun invoke(eventId: Long): Flow<List<ExpenseEntry>> = repo.observeByEvent(eventId)
}

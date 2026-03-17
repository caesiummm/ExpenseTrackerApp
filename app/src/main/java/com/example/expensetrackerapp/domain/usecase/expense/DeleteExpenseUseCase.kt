package com.example.expensetrackerapp.domain.usecase.expense

import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry

class DeleteExpenseUseCase(private val repo: ExpenseEntryRepository) {
    suspend operator fun invoke(entry: ExpenseEntry) = repo.delete(entry)
}

package com.example.expensetrackerapp.domain.usecase.expense

import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry

class UpdateExpenseUseCase(private val repo: ExpenseEntryRepository) {
    suspend operator fun invoke(expense: ExpenseEntry) = repo.update(expense)
}

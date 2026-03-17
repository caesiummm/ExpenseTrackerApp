package com.example.expensetrackerapp.domain.usecase.expense

import com.example.expensetrackerapp.data.repository.ExpenseEntryRepository
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import java.time.LocalDate

class AddExpenseUseCase(private val repo: ExpenseEntryRepository) {
    suspend operator fun invoke(
        amount: Double,
        currency: String,
        date: LocalDate,
        description: String,
        categoryId: Long?,
        eventId: Long?
    ): Long = repo.insert(
        ExpenseEntry(
            id = 0,
            amount = amount,
            currency = currency,
            date = date,
            description = description,
            categoryId = categoryId,
            eventId = eventId
        )
    )
}

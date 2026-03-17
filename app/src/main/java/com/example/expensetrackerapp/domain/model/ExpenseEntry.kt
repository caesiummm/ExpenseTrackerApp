package com.example.expensetrackerapp.domain.model

import java.time.LocalDate

data class ExpenseEntry(
    val id: Long,
    val amount: Double,
    val currency: String,
    val date: LocalDate,
    val description: String,
    val categoryId: Long?,
    val eventId: Long?
)

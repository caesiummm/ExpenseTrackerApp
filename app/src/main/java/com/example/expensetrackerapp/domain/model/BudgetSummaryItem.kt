package com.example.expensetrackerapp.domain.model

data class BudgetSummaryItem(
    val category: Category,
    val monthlyLimit: Double,
    val spent: Double
) {
    val remaining: Double get() = monthlyLimit - spent
    val progressFraction: Float
        get() = if (monthlyLimit > 0.0) (spent / monthlyLimit).toFloat().coerceIn(0f, 1f) else 0f
}

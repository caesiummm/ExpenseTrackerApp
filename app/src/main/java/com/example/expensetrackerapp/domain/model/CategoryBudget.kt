package com.example.expensetrackerapp.domain.model

data class CategoryBudget(
    val id: Long,
    val categoryId: Long,
    val monthlyLimit: Double
)

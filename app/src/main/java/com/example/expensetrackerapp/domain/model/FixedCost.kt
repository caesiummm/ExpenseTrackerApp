package com.example.expensetrackerapp.domain.model

data class FixedCost(
    val id: Long,
    val name: String,
    val amount: Double,
    val categoryId: Long?,
    val isActive: Boolean
)

package com.example.expensetrackerapp.domain.model

import java.time.LocalDate

data class TrendPoint(
    val month: LocalDate,
    val totalSpent: Double
)

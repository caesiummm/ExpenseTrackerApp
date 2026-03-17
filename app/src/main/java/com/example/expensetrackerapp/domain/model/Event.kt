package com.example.expensetrackerapp.domain.model

import java.time.LocalDate

data class Event(
    val id: Long,
    val name: String,
    val currency: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val createdAt: LocalDate
) {
    val isActive: Boolean
        get() = !LocalDate.now().isBefore(startDate) && !LocalDate.now().isAfter(endDate)
}

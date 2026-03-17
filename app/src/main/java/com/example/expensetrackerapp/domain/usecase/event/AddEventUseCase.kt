package com.example.expensetrackerapp.domain.usecase.event

import com.example.expensetrackerapp.data.repository.EventRepository
import com.example.expensetrackerapp.domain.model.Event
import java.time.LocalDate

class AddEventUseCase(private val repo: EventRepository) {
    suspend operator fun invoke(
        name: String,
        currency: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): Long = repo.insert(
        Event(
            id = 0,
            name = name,
            currency = currency,
            startDate = startDate,
            endDate = endDate,
            createdAt = LocalDate.now()
        )
    )
}

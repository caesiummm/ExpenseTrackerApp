package com.example.expensetrackerapp.domain.usecase.event

import com.example.expensetrackerapp.data.repository.EventRepository
import com.example.expensetrackerapp.domain.model.Event

class UpdateEventUseCase(private val repo: EventRepository) {
    suspend operator fun invoke(event: Event) = repo.update(event)
}

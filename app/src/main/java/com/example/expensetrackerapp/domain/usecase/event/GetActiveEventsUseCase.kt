package com.example.expensetrackerapp.domain.usecase.event

import com.example.expensetrackerapp.data.repository.EventRepository
import com.example.expensetrackerapp.domain.model.Event
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GetActiveEventsUseCase(private val repo: EventRepository) {
    operator fun invoke(): Flow<List<Event>> =
        repo.observeActive(LocalDate.now().toEpochDay())
}

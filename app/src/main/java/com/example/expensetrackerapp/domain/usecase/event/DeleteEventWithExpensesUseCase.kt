package com.example.expensetrackerapp.domain.usecase.event

import com.example.expensetrackerapp.data.repository.EventRepository
import com.example.expensetrackerapp.domain.model.Event

class DeleteEventWithExpensesUseCase(private val repo: EventRepository) {
    // Cascade delete of linked expenses is handled by Room FK constraint (onDelete = CASCADE)
    suspend operator fun invoke(event: Event) = repo.delete(event)
}

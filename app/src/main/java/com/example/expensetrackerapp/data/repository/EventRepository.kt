package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.Event
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun observeAll(): Flow<List<Event>>
    fun observeActive(today: Long): Flow<List<Event>>
    suspend fun insert(event: Event): Long
    suspend fun update(event: Event)
    suspend fun delete(event: Event)
}

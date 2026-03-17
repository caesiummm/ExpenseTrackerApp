package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.local.dao.EventDao
import com.example.expensetrackerapp.data.mapper.toDomain
import com.example.expensetrackerapp.data.mapper.toEntity
import com.example.expensetrackerapp.domain.model.Event
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class EventRepositoryImpl(private val dao: EventDao) : EventRepository {
    override fun observeAll(): Flow<List<Event>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override fun observeActive(today: Long): Flow<List<Event>> = dao.observeActive(today).map { list -> list.map { it.toDomain() } }
    override suspend fun insert(event: Event): Long = dao.insert(event.toEntity())
    override suspend fun update(event: Event) = dao.update(event.toEntity())
    override suspend fun delete(event: Event) = dao.delete(event.toEntity())
}

package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.local.dao.ExpenseEntryDao
import com.example.expensetrackerapp.data.mapper.toDomain
import com.example.expensetrackerapp.data.mapper.toEntity
import com.example.expensetrackerapp.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ExpenseEntryRepositoryImpl(private val dao: ExpenseEntryDao) : ExpenseEntryRepository {
    override fun observeRegularThisMonth(monthStart: Long, monthEnd: Long): Flow<List<ExpenseEntry>> =
        dao.observeRegularThisMonth(monthStart, monthEnd).map { list -> list.map { it.toDomain() } }
    override fun observeAllRegular(): Flow<List<ExpenseEntry>> = dao.observeAllRegular().map { list -> list.map { it.toDomain() } }
    override fun observeByEvent(eventId: Long): Flow<List<ExpenseEntry>> = dao.observeByEvent(eventId).map { list -> list.map { it.toDomain() } }
    override fun observeRegularSumThisMonth(monthStart: Long, monthEnd: Long): Flow<Double?> = dao.observeRegularSumThisMonth(monthStart, monthEnd)
    override fun observeRegularSumByCategory(categoryId: Long, monthStart: Long, monthEnd: Long): Flow<Double?> = dao.observeRegularSumByCategory(categoryId, monthStart, monthEnd)
    override fun observeRecentRegular(limit: Int): Flow<List<ExpenseEntry>> = dao.observeRecentRegular(limit).map { list -> list.map { it.toDomain() } }
    override fun observeByCategory(categoryId: Long): Flow<List<ExpenseEntry>> = dao.observeByCategory(categoryId).map { list -> list.map { it.toDomain() } }
    override suspend fun insert(entry: ExpenseEntry): Long = dao.insert(entry.toEntity())
    override suspend fun delete(entry: ExpenseEntry) = dao.delete(entry.toEntity())
    override suspend fun update(entry: ExpenseEntry) = dao.update(entry.toEntity())
}

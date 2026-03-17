package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

interface ExpenseEntryRepository {
    fun observeRegularThisMonth(monthStart: Long, monthEnd: Long): Flow<List<ExpenseEntry>>
    fun observeAllRegular(): Flow<List<ExpenseEntry>>
    fun observeByEvent(eventId: Long): Flow<List<ExpenseEntry>>
    fun observeRegularSumThisMonth(monthStart: Long, monthEnd: Long): Flow<Double?>
    fun observeRegularSumByCategory(categoryId: Long, monthStart: Long, monthEnd: Long): Flow<Double?>
    fun observeRecentRegular(limit: Int): Flow<List<ExpenseEntry>>
    fun observeByCategory(categoryId: Long): Flow<List<ExpenseEntry>>
    suspend fun insert(entry: ExpenseEntry): Long
    suspend fun delete(entry: ExpenseEntry)
    suspend fun update(entry: ExpenseEntry)
}

package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.CategoryBudget
import kotlinx.coroutines.flow.Flow

interface CategoryBudgetRepository {
    fun observeAll(): Flow<List<CategoryBudget>>
    fun observeTotalBudget(): Flow<Double?>
    suspend fun getForCategory(categoryId: Long): CategoryBudget?
    suspend fun upsert(budget: CategoryBudget): Long
    suspend fun delete(budget: CategoryBudget)
    suspend fun deleteForCategory(categoryId: Long)
}

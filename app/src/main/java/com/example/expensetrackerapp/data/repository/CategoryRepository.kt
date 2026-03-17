package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeAll(): Flow<List<Category>>
    suspend fun getById(id: Long): Category?
    suspend fun insert(category: Category): Long
    suspend fun delete(category: Category)
}

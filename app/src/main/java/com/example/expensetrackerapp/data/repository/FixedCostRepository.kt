package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.domain.model.FixedCost
import kotlinx.coroutines.flow.Flow

interface FixedCostRepository {
    fun observeAll(): Flow<List<FixedCost>>
    fun observeActive(): Flow<List<FixedCost>>
    fun observeActiveTotalAmount(): Flow<Double?>
    suspend fun insert(fixedCost: FixedCost): Long
    suspend fun update(fixedCost: FixedCost)
    suspend fun delete(fixedCost: FixedCost)
    suspend fun setActive(id: Long, isActive: Boolean)
}

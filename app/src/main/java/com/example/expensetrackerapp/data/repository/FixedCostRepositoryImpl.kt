package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.local.dao.FixedCostDao
import com.example.expensetrackerapp.data.mapper.toDomain
import com.example.expensetrackerapp.data.mapper.toEntity
import com.example.expensetrackerapp.domain.model.FixedCost
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class FixedCostRepositoryImpl(private val dao: FixedCostDao) : FixedCostRepository {
    override fun observeAll(): Flow<List<FixedCost>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override fun observeActive(): Flow<List<FixedCost>> = dao.observeActive().map { list -> list.map { it.toDomain() } }
    override fun observeActiveTotalAmount(): Flow<Double?> = dao.observeActiveTotalAmount()
    override suspend fun insert(fixedCost: FixedCost): Long = dao.insert(fixedCost.toEntity())
    override suspend fun update(fixedCost: FixedCost) = dao.update(fixedCost.toEntity())
    override suspend fun delete(fixedCost: FixedCost) = dao.delete(fixedCost.toEntity())
    override suspend fun setActive(id: Long, isActive: Boolean) = dao.setActive(id, isActive)
}

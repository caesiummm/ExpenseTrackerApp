package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.local.dao.CategoryBudgetDao
import com.example.expensetrackerapp.data.mapper.toDomain
import com.example.expensetrackerapp.data.mapper.toEntity
import com.example.expensetrackerapp.domain.model.CategoryBudget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class CategoryBudgetRepositoryImpl(private val dao: CategoryBudgetDao) : CategoryBudgetRepository {
    override fun observeAll(): Flow<List<CategoryBudget>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override fun observeTotalBudget(): Flow<Double?> = dao.observeTotalBudget()
    override suspend fun getForCategory(categoryId: Long): CategoryBudget? = dao.getForCategory(categoryId)?.toDomain()
    override suspend fun upsert(budget: CategoryBudget): Long = dao.upsert(budget.toEntity())
    override suspend fun delete(budget: CategoryBudget) = dao.delete(budget.toEntity())
    override suspend fun deleteForCategory(categoryId: Long) = dao.deleteForCategory(categoryId)
}

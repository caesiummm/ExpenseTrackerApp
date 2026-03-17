package com.example.expensetrackerapp.data.repository

import com.example.expensetrackerapp.data.local.dao.CategoryDao
import com.example.expensetrackerapp.data.mapper.toDomain
import com.example.expensetrackerapp.data.mapper.toEntity
import com.example.expensetrackerapp.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class CategoryRepositoryImpl(private val dao: CategoryDao) : CategoryRepository {
    override fun observeAll(): Flow<List<Category>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: Long): Category? = dao.getById(id)?.toDomain()
    override suspend fun insert(category: Category): Long = dao.insert(category.toEntity())
    override suspend fun delete(category: Category) = dao.delete(category.toEntity())
}

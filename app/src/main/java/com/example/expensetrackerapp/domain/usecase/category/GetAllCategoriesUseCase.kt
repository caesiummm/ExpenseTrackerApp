package com.example.expensetrackerapp.domain.usecase.category

import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.domain.model.Category
import kotlinx.coroutines.flow.Flow

class GetAllCategoriesUseCase(private val repo: CategoryRepository) {
    operator fun invoke(): Flow<List<Category>> = repo.observeAll()
}

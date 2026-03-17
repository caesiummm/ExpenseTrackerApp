package com.example.expensetrackerapp.domain.usecase.category

import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.domain.model.Category

class AddCategoryUseCase(private val repo: CategoryRepository) {
    suspend operator fun invoke(name: String, iconKey: String): Long =
        repo.insert(Category(id = 0, name = name, iconKey = iconKey, isDefault = false))
}

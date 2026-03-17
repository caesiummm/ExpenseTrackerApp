package com.example.expensetrackerapp.domain.usecase.category

import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.domain.model.Category

class DeleteCategoryUseCase(private val repo: CategoryRepository) {
    suspend operator fun invoke(category: Category) {
        if (category.isDefault) return // Cannot delete default categories
        repo.delete(category)
    }
}

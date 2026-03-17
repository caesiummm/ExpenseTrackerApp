package com.example.expensetrackerapp.domain.usecase.budget

import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository

class DeleteBudgetUseCase(private val repo: CategoryBudgetRepository) {
    suspend operator fun invoke(categoryId: Long) = repo.deleteForCategory(categoryId)
}

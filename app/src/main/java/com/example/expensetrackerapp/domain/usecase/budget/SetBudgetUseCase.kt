package com.example.expensetrackerapp.domain.usecase.budget

import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.domain.model.CategoryBudget

class SetBudgetUseCase(private val repo: CategoryBudgetRepository) {
    suspend operator fun invoke(categoryId: Long, monthlyLimit: Double): Long {
        val existing = repo.getForCategory(categoryId)
        return repo.upsert(
            CategoryBudget(
                id = existing?.id ?: 0,
                categoryId = categoryId,
                monthlyLimit = monthlyLimit
            )
        )
    }
}

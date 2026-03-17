package com.example.expensetrackerapp.domain.usecase.budget

import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.domain.model.CategoryBudget
import kotlinx.coroutines.flow.Flow

class GetBudgetsUseCase(private val repo: CategoryBudgetRepository) {
    operator fun invoke(): Flow<List<CategoryBudget>> = repo.observeAll()
}

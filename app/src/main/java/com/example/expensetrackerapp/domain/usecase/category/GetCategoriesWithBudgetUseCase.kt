package com.example.expensetrackerapp.domain.usecase.category

import com.example.expensetrackerapp.data.repository.CategoryBudgetRepository
import com.example.expensetrackerapp.data.repository.CategoryRepository
import com.example.expensetrackerapp.domain.model.CategoryWithBudget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetCategoriesWithBudgetUseCase(
    private val categoryRepo: CategoryRepository,
    private val budgetRepo: CategoryBudgetRepository
) {
    operator fun invoke(): Flow<List<CategoryWithBudget>> = combine(
        categoryRepo.observeAll(),
        budgetRepo.observeAll()
    ) { categories, budgets ->
        categories.map { category ->
            CategoryWithBudget(
                category = category,
                budget = budgets.find { it.categoryId == category.id }
            )
        }
    }
}

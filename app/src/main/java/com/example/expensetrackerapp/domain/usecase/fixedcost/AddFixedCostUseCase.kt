package com.example.expensetrackerapp.domain.usecase.fixedcost

import com.example.expensetrackerapp.data.repository.FixedCostRepository
import com.example.expensetrackerapp.domain.model.FixedCost

class AddFixedCostUseCase(private val repo: FixedCostRepository) {
    suspend operator fun invoke(name: String, amount: Double, categoryId: Long?): Long =
        repo.insert(FixedCost(id = 0, name = name, amount = amount, categoryId = categoryId, isActive = true))
}

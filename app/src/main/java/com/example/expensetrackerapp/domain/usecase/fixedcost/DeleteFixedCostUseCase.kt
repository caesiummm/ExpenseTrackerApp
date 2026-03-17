package com.example.expensetrackerapp.domain.usecase.fixedcost

import com.example.expensetrackerapp.data.repository.FixedCostRepository
import com.example.expensetrackerapp.domain.model.FixedCost

class DeleteFixedCostUseCase(private val repo: FixedCostRepository) {
    suspend operator fun invoke(fixedCost: FixedCost) = repo.delete(fixedCost)
}

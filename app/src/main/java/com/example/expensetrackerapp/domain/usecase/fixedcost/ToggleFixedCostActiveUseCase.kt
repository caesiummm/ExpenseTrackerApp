package com.example.expensetrackerapp.domain.usecase.fixedcost

import com.example.expensetrackerapp.data.repository.FixedCostRepository

class ToggleFixedCostActiveUseCase(private val repo: FixedCostRepository) {
    suspend operator fun invoke(id: Long, isActive: Boolean) = repo.setActive(id, isActive)
}

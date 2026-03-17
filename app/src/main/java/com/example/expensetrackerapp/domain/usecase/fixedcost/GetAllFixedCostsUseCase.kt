package com.example.expensetrackerapp.domain.usecase.fixedcost

import com.example.expensetrackerapp.data.repository.FixedCostRepository
import com.example.expensetrackerapp.domain.model.FixedCost
import kotlinx.coroutines.flow.Flow

class GetAllFixedCostsUseCase(private val repo: FixedCostRepository) {
    operator fun invoke(): Flow<List<FixedCost>> = repo.observeAll()
}

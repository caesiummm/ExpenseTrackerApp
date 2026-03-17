package com.example.expensetrackerapp.data.mapper

import com.example.expensetrackerapp.data.local.entity.FixedCostEntity
import com.example.expensetrackerapp.domain.model.FixedCost

fun FixedCostEntity.toDomain() = FixedCost(
    id = id,
    name = name,
    amount = amount,
    categoryId = categoryId,
    isActive = isActive
)

fun FixedCost.toEntity() = FixedCostEntity(
    id = id,
    name = name,
    amount = amount,
    categoryId = categoryId,
    isActive = isActive
)

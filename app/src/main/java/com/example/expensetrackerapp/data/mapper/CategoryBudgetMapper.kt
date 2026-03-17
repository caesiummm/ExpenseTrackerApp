package com.example.expensetrackerapp.data.mapper

import com.example.expensetrackerapp.data.local.entity.CategoryBudgetEntity
import com.example.expensetrackerapp.domain.model.CategoryBudget

fun CategoryBudgetEntity.toDomain() = CategoryBudget(
    id = id,
    categoryId = categoryId,
    monthlyLimit = monthlyLimit
)

fun CategoryBudget.toEntity() = CategoryBudgetEntity(
    id = id,
    categoryId = categoryId,
    monthlyLimit = monthlyLimit
)

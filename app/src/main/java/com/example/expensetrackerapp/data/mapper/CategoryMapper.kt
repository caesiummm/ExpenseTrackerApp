package com.example.expensetrackerapp.data.mapper

import com.example.expensetrackerapp.data.local.entity.CategoryEntity
import com.example.expensetrackerapp.domain.model.Category

fun CategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    iconKey = iconKey,
    isDefault = isDefault
)

fun Category.toEntity() = CategoryEntity(
    id = id,
    name = name,
    iconKey = iconKey,
    isDefault = isDefault
)

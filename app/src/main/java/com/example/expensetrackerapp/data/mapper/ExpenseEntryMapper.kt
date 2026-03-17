package com.example.expensetrackerapp.data.mapper

import com.example.expensetrackerapp.data.local.entity.ExpenseEntryEntity
import com.example.expensetrackerapp.domain.model.ExpenseEntry

fun ExpenseEntryEntity.toDomain() = ExpenseEntry(
    id = id,
    amount = amount,
    currency = currency,
    date = date,
    description = description,
    categoryId = categoryId,
    eventId = eventId
)

fun ExpenseEntry.toEntity() = ExpenseEntryEntity(
    id = id,
    amount = amount,
    currency = currency,
    date = date,
    description = description,
    categoryId = categoryId,
    eventId = eventId
)

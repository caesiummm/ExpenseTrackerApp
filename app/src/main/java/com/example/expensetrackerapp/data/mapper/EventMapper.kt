package com.example.expensetrackerapp.data.mapper

import com.example.expensetrackerapp.data.local.entity.EventEntity
import com.example.expensetrackerapp.domain.model.Event

fun EventEntity.toDomain() = Event(
    id = id,
    name = name,
    currency = currency,
    startDate = startDate,
    endDate = endDate,
    createdAt = createdAt
)

fun Event.toEntity() = EventEntity(
    id = id,
    name = name,
    currency = currency,
    startDate = startDate,
    endDate = endDate,
    createdAt = createdAt
)

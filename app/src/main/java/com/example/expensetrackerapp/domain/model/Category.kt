package com.example.expensetrackerapp.domain.model

data class Category(
    val id: Long,
    val name: String,
    val iconKey: String,
    val isDefault: Boolean
)

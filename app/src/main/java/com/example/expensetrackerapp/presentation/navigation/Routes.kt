package com.example.expensetrackerapp.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Overview : NavKey
@Serializable data object FixedCosts : NavKey
@Serializable data object Budget : NavKey
@Serializable data object Settings : NavKey

package com.example.expensetrackerapp.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.example.expensetrackerapp.R

data class BottomNavItem(
    val route: NavKey,
    @StringRes val labelRes: Int,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(route = Overview, labelRes = R.string.nav_overview, icon = Icons.Filled.Home),
    BottomNavItem(route = FixedCosts, labelRes = R.string.nav_fixed_costs, icon = Icons.Filled.Lock),
    BottomNavItem(route = Budget, labelRes = R.string.nav_budget, icon = Icons.Filled.ShoppingCart),
    BottomNavItem(route = Settings, labelRes = R.string.nav_settings, icon = Icons.Filled.Settings),
)

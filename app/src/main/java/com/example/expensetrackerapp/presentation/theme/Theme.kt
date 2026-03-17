package com.example.expensetrackerapp.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.expensetrackerapp.domain.model.ColorPalette

@Composable
fun ExpenseTrackerAppTheme(
    colorPalette: ColorPalette = ColorPalette.SLATE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeForPalette(colorPalette, darkTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

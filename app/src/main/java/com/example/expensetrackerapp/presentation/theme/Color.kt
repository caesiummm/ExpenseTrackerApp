package com.example.expensetrackerapp.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.expensetrackerapp.domain.model.ColorPalette

// ===== SLATE (Blue Grey) =====
private val SlateLight = lightColorScheme(
    primary              = Color(0xFF37474F),
    onPrimary            = Color(0xFFFFFFFF),
    primaryContainer     = Color(0xFFCFD8DC),
    onPrimaryContainer   = Color(0xFF263238),
    secondary            = Color(0xFF546E7A),
    onSecondary          = Color(0xFFFFFFFF),
    secondaryContainer   = Color(0xFFB0BEC5),
    onSecondaryContainer = Color(0xFF263238),
    tertiary             = Color(0xFF78909C),
    onTertiary           = Color(0xFFFFFFFF),
    tertiaryContainer    = Color(0xFFECEFF1),
    onTertiaryContainer  = Color(0xFF263238),
)

private val SlateDark = darkColorScheme(
    primary              = Color(0xFF90A4AE),
    onPrimary            = Color(0xFF1C313A),
    primaryContainer     = Color(0xFF37474F),
    onPrimaryContainer   = Color(0xFFCFD8DC),
    secondary            = Color(0xFF78909C),
    onSecondary          = Color(0xFF0D1F27),
    secondaryContainer   = Color(0xFF455A64),
    onSecondaryContainer = Color(0xFFCFD8DC),
    tertiary             = Color(0xFFB0BEC5),
    onTertiary           = Color(0xFF263238),
    tertiaryContainer    = Color(0xFF546E7A),
    onTertiaryContainer  = Color(0xFFECEFF1),
)

// ===== FOREST (Green) =====
private val ForestLight = lightColorScheme(
    primary              = Color(0xFF1B5E20),
    onPrimary            = Color(0xFFFFFFFF),
    primaryContainer     = Color(0xFFC8E6C9),
    onPrimaryContainer   = Color(0xFF1B5E20),
    secondary            = Color(0xFF388E3C),
    onSecondary          = Color(0xFFFFFFFF),
    secondaryContainer   = Color(0xFFA5D6A7),
    onSecondaryContainer = Color(0xFF1B5E20),
    tertiary             = Color(0xFF558B2F),
    onTertiary           = Color(0xFFFFFFFF),
    tertiaryContainer    = Color(0xFFDCEDC8),
    onTertiaryContainer  = Color(0xFF33691E),
)

private val ForestDark = darkColorScheme(
    primary              = Color(0xFF81C784),
    onPrimary            = Color(0xFF003300),
    primaryContainer     = Color(0xFF1B5E20),
    onPrimaryContainer   = Color(0xFFC8E6C9),
    secondary            = Color(0xFF66BB6A),
    onSecondary          = Color(0xFF003300),
    secondaryContainer   = Color(0xFF2E7D32),
    onSecondaryContainer = Color(0xFFC8E6C9),
    tertiary             = Color(0xFF9CCC65),
    onTertiary           = Color(0xFF1B3300),
    tertiaryContainer    = Color(0xFF33691E),
    onTertiaryContainer  = Color(0xFFDCEDC8),
)

// ===== EMBER (Deep Orange) =====
private val EmberLight = lightColorScheme(
    primary              = Color(0xFFBF360C),
    onPrimary            = Color(0xFFFFFFFF),
    primaryContainer     = Color(0xFFFFCCBC),
    onPrimaryContainer   = Color(0xFF7F1F00),
    secondary            = Color(0xFFE64A19),
    onSecondary          = Color(0xFFFFFFFF),
    secondaryContainer   = Color(0xFFFFAB91),
    onSecondaryContainer = Color(0xFF7F1F00),
    tertiary             = Color(0xFFFF6D00),
    onTertiary           = Color(0xFFFFFFFF),
    tertiaryContainer    = Color(0xFFFFE0B2),
    onTertiaryContainer  = Color(0xFF7F3300),
)

private val EmberDark = darkColorScheme(
    primary              = Color(0xFFFF8A65),
    onPrimary            = Color(0xFF590000),
    primaryContainer     = Color(0xFFBF360C),
    onPrimaryContainer   = Color(0xFFFFCCBC),
    secondary            = Color(0xFFFF7043),
    onSecondary          = Color(0xFF450000),
    secondaryContainer   = Color(0xFFE64A19),
    onSecondaryContainer = Color(0xFFFFCCBC),
    tertiary             = Color(0xFFFFAB91),
    onTertiary           = Color(0xFF590000),
    tertiaryContainer    = Color(0xFFBF360C),
    onTertiaryContainer  = Color(0xFFFFCCBC),
)

// ===== VIOLET (Deep Purple) =====
private val VioletLight = lightColorScheme(
    primary              = Color(0xFF4527A0),
    onPrimary            = Color(0xFFFFFFFF),
    primaryContainer     = Color(0xFFD1C4E9),
    onPrimaryContainer   = Color(0xFF311B92),
    secondary            = Color(0xFF512DA8),
    onSecondary          = Color(0xFFFFFFFF),
    secondaryContainer   = Color(0xFFB39DDB),
    onSecondaryContainer = Color(0xFF311B92),
    tertiary             = Color(0xFF7B1FA2),
    onTertiary           = Color(0xFFFFFFFF),
    tertiaryContainer    = Color(0xFFE1BEE7),
    onTertiaryContainer  = Color(0xFF4A148C),
)

private val VioletDark = darkColorScheme(
    primary              = Color(0xFFB39DDB),
    onPrimary            = Color(0xFF1A0047),
    primaryContainer     = Color(0xFF4527A0),
    onPrimaryContainer   = Color(0xFFEDE7F6),
    secondary            = Color(0xFF9575CD),
    onSecondary          = Color(0xFF1A0047),
    secondaryContainer   = Color(0xFF512DA8),
    onSecondaryContainer = Color(0xFFD1C4E9),
    tertiary             = Color(0xFFCE93D8),
    onTertiary           = Color(0xFF2D0040),
    tertiaryContainer    = Color(0xFF7B1FA2),
    onTertiaryContainer  = Color(0xFFF3E5F5),
)

fun paletteDisplayColor(palette: ColorPalette): Color = when (palette) {
    ColorPalette.SLATE -> Color(0xFF455A64)
    ColorPalette.FOREST -> Color(0xFF2E7D32)
    ColorPalette.EMBER -> Color(0xFFBF360C)
    ColorPalette.VIOLET -> Color(0xFF4527A0)
}

internal fun colorSchemeForPalette(palette: ColorPalette, darkTheme: Boolean) = when (palette) {
    ColorPalette.SLATE -> if (darkTheme) SlateDark else SlateLight
    ColorPalette.FOREST -> if (darkTheme) ForestDark else ForestLight
    ColorPalette.EMBER -> if (darkTheme) EmberDark else EmberLight
    ColorPalette.VIOLET -> if (darkTheme) VioletDark else VioletLight
}

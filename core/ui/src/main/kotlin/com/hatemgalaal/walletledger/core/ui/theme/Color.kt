package com.hatemgalaal.walletledger.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Palette taken from the approved mockups (Phase 0): dark teal primary, green income, red expense.
// Every Material 3 role used by components is set here, so no default (purple) colour can appear.
internal val LightColors = lightColorScheme(
    primary = Color(0xFF0E5C60),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3EEEC),
    onPrimaryContainer = Color(0xFF0B4245),
    secondary = Color(0xFF4A6365),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3EEEC),
    onSecondaryContainer = Color(0xFF0B4245),
    tertiary = Color(0xFF4A6365),
    surfaceTint = Color(0xFF0E5C60),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF4F7F7),
    surfaceContainerHighest = Color(0xFFEEF3F3),
    outline = Color(0xFF8A9A9C),
    background = Color(0xFFF4F7F7),
    onBackground = Color(0xFF151D1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF151D1E),
    surfaceVariant = Color(0xFFEEF3F3),
    onSurfaceVariant = Color(0xFF5B6B6D),
    outlineVariant = Color(0xFFE1E8E8),
    error = Color(0xFFC2342B),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD3CC),
    onPrimary = Color(0xFF00332F),
    primaryContainer = Color(0xFF14484A),
    onPrimaryContainer = Color(0xFFB9EDE8),
    secondary = Color(0xFFB1CBCD),
    onSecondary = Color(0xFF1C3436),
    secondaryContainer = Color(0xFF14484A),
    onSecondaryContainer = Color(0xFFB9EDE8),
    tertiary = Color(0xFFB1CBCD),
    surfaceTint = Color(0xFF7FD3CC),
    surfaceContainerLowest = Color(0xFF0A1011),
    surfaceContainerLow = Color(0xFF131C1E),
    surfaceContainer = Color(0xFF162022),
    surfaceContainerHigh = Color(0xFF1D2A2C),
    surfaceContainerHighest = Color(0xFF253336),
    outline = Color(0xFF6F8385),
    background = Color(0xFF0D1314),
    onBackground = Color(0xFFE3ECEC),
    surface = Color(0xFF162022),
    onSurface = Color(0xFFE3ECEC),
    surfaceVariant = Color(0xFF1D2A2C),
    onSurfaceVariant = Color(0xFF97A9AB),
    outlineVariant = Color(0xFF263436),
    error = Color(0xFFFF8A80),
)

/** Colours with a money meaning (never used alone: always with a sign or icon — standards §7). */
@Immutable
data class MoneyColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

internal val LightMoneyColors = MoneyColors(
    income = Color(0xFF1A7F3C),
    incomeContainer = Color(0xFFE2F4E8),
    expense = Color(0xFFC2342B),
    expenseContainer = Color(0xFFFBE6E4),
    warning = Color(0xFF9A6200),
    warningContainer = Color(0xFFFFF1D6),
)

internal val DarkMoneyColors = MoneyColors(
    income = Color(0xFF6FD38E),
    incomeContainer = Color(0xFF143322),
    expense = Color(0xFFFF8A80),
    expenseContainer = Color(0xFF3A1A18),
    warning = Color(0xFFF2C062),
    warningContainer = Color(0xFF3A2D10),
)

val LocalMoneyColors = staticCompositionLocalOf { LightMoneyColors }

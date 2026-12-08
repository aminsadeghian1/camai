package com.camai.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val FixedPrimary = CamaiPrimitives.Lime100
private val FixedPrimaryDim = CamaiPrimitives.Lime200
private val OnFixedPrimary = CamaiPrimitives.Forest950
private val OnFixedPrimaryVariant = CamaiPrimitives.Forest800

private val FixedSecondary = CamaiPrimitives.Sage100
private val FixedSecondaryDim = CamaiPrimitives.Sage200
private val OnFixedSecondary = CamaiPrimitives.Forest950
private val OnFixedSecondaryVariant = CamaiPrimitives.Forest800

private val FixedTertiary = CamaiPrimitives.Eucalyptus200
private val FixedTertiaryDim = CamaiPrimitives.Eucalyptus300
private val OnFixedTertiary = CamaiPrimitives.Forest950
private val OnFixedTertiaryVariant = CamaiPrimitives.Eucalyptus900

internal val CamaiDarkColorScheme: ColorScheme = darkColorScheme(
    primary = CamaiPrimitives.Lime300,
    onPrimary = CamaiPrimitives.Forest950,
    primaryContainer = CamaiPrimitives.Lime100,
    onPrimaryContainer = CamaiPrimitives.Forest900,
    inversePrimary = CamaiPrimitives.Lime600,
    secondary = CamaiPrimitives.Sage300,
    onSecondary = CamaiPrimitives.Forest950,
    secondaryContainer = CamaiPrimitives.Forest600,
    onSecondaryContainer = CamaiPrimitives.Cream100,
    tertiary = CamaiPrimitives.Eucalyptus300,
    onTertiary = Color(0xFF0A1F18),
    tertiaryContainer = CamaiPrimitives.Eucalyptus900,
    onTertiaryContainer = CamaiPrimitives.Eucalyptus200,
    background = CamaiPrimitives.Forest900,
    onBackground = CamaiPrimitives.Cream50,
    surface = CamaiPrimitives.Forest900,
    onSurface = CamaiPrimitives.Cream50,
    surfaceVariant = CamaiPrimitives.Forest700,
    onSurfaceVariant = CamaiPrimitives.Mist300,
    surfaceTint = CamaiPrimitives.Lime300,
    inverseSurface = CamaiPrimitives.Cream50,
    inverseOnSurface = CamaiPrimitives.Forest900,
    error = Color(0xFFFF9A8F),
    onError = Color(0xFF3A0A0A),
    errorContainer = Color(0xFF4A1D1D),
    onErrorContainer = Color(0xFFFFD9D9),
    outline = CamaiPrimitives.Mist500,
    outlineVariant = CamaiPrimitives.Forest600,
    scrim = Color(0x99000000),
    surfaceBright = CamaiPrimitives.Forest650,
    surfaceDim = CamaiPrimitives.Forest950,
    surfaceContainer = CamaiPrimitives.Forest750,
    surfaceContainerHigh = CamaiPrimitives.Forest700,
    surfaceContainerHighest = CamaiPrimitives.Forest650,
    surfaceContainerLow = CamaiPrimitives.Forest850,
    surfaceContainerLowest = CamaiPrimitives.Forest950,
    primaryFixed = FixedPrimary,
    primaryFixedDim = FixedPrimaryDim,
    onPrimaryFixed = OnFixedPrimary,
    onPrimaryFixedVariant = OnFixedPrimaryVariant,
    secondaryFixed = FixedSecondary,
    secondaryFixedDim = FixedSecondaryDim,
    onSecondaryFixed = OnFixedSecondary,
    onSecondaryFixedVariant = OnFixedSecondaryVariant,
    tertiaryFixed = FixedTertiary,
    tertiaryFixedDim = FixedTertiaryDim,
    onTertiaryFixed = OnFixedTertiary,
    onTertiaryFixedVariant = OnFixedTertiaryVariant,
)

internal val CamaiLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF2F5233),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD7E4C2),
    onPrimaryContainer = Color(0xFF17301F),
    inversePrimary = CamaiPrimitives.Lime300,
    secondary = Color(0xFF3F5B3A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6D5),
    onSecondaryContainer = Color(0xFF17301F),
    tertiary = Color(0xFF2F6152),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFE8DB),
    onTertiaryContainer = Color(0xFF0A1F18),
    background = Color(0xFFF2F4EC),
    onBackground = Color(0xFF1A2A20),
    surface = Color(0xFFFAFBF6),
    onSurface = Color(0xFF1A2A20),
    surfaceVariant = Color(0xFFE4E9DC),
    onSurfaceVariant = Color(0xFF3E5347),
    surfaceTint = Color(0xFF2F5233),
    inverseSurface = CamaiPrimitives.Forest900,
    inverseOnSurface = CamaiPrimitives.Cream50,
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFD9D9),
    onErrorContainer = Color(0xFF3A0A0A),
    outline = Color(0xFF6B7F70),
    outlineVariant = Color(0xFFC8D1C3),
    scrim = Color(0x99000000),
    surfaceBright = Color(0xFFFAFBF6),
    surfaceDim = Color(0xFFDAE1D2),
    surfaceContainer = Color(0xFFEEF1E7),
    surfaceContainerHigh = Color(0xFFE4E9DC),
    surfaceContainerHighest = Color(0xFFDAE1D2),
    surfaceContainerLow = Color(0xFFF7F9F2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    primaryFixed = FixedPrimary,
    primaryFixedDim = FixedPrimaryDim,
    onPrimaryFixed = OnFixedPrimary,
    onPrimaryFixedVariant = OnFixedPrimaryVariant,
    secondaryFixed = FixedSecondary,
    secondaryFixedDim = FixedSecondaryDim,
    onSecondaryFixed = OnFixedSecondary,
    onSecondaryFixedVariant = OnFixedSecondaryVariant,
    tertiaryFixed = FixedTertiary,
    tertiaryFixedDim = FixedTertiaryDim,
    onTertiaryFixed = OnFixedTertiary,
    onTertiaryFixedVariant = OnFixedTertiaryVariant,
)

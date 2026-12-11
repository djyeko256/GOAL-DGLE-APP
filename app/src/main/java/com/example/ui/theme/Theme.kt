package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GoalEdgeSemanticColors(
    val bankerGold: Color,
    val bankerOnGold: Color,
    val bankerGoldContainer: Color,
    val highConfidenceEmerald: Color,
    val balancedSky: Color,
    val wonBadge: Color,
    val lostBadge: Color,
    val cardBorder: Color,
    val mutedText: Color,
    val heroScrimBottom: Color
)

private val DarkSemanticColors = GoalEdgeSemanticColors(
    bankerGold = FloodlightGold,
    bankerOnGold = FloodlightOnGold,
    bankerGoldContainer = FloodlightGoldContainer,
    highConfidenceEmerald = EmeraldPrimary,
    balancedSky = SkyCyan,
    wonBadge = EmeraldPrimary,
    lostBadge = CoralError,
    cardBorder = TurfOutline,
    mutedText = ChalkMuted,
    heroScrimBottom = PitchBlack
)

private val LightSemanticColors = GoalEdgeSemanticColors(
    bankerGold = LightGoldSecondary,
    bankerOnGold = Color.White,
    bankerGoldContainer = LightGoldContainer,
    highConfidenceEmerald = LightEmeraldPrimary,
    balancedSky = LightSkyTertiary,
    wonBadge = LightEmeraldPrimary,
    lostBadge = LightError,
    cardBorder = LightOutline,
    mutedText = LightTextSecondary,
    heroScrimBottom = LightTextPrimary
)

val LocalGoalEdgeColors = staticCompositionLocalOf { DarkSemanticColors }

private val GoalEdgeDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = FloodlightGold,
    onSecondary = FloodlightOnGold,
    secondaryContainer = FloodlightGoldContainer,
    onSecondaryContainer = FloodlightOnGoldContainer,
    tertiary = SkyCyan,
    onTertiary = OnSkyCyan,
    tertiaryContainer = SkyCyanContainer,
    onTertiaryContainer = OnSkyCyanContainer,
    background = PitchBlack,
    onBackground = ChalkWhite,
    surface = TurfSurface,
    onSurface = ChalkWhite,
    surfaceVariant = TurfSurfaceElevated,
    onSurfaceVariant = ChalkMuted,
    surfaceContainerLow = TurfSurface,
    surfaceContainer = TurfSurfaceElevated,
    surfaceContainerHigh = TurfSurfaceHighest,
    outline = TurfOutline,
    outlineVariant = TurfOutlineVariant,
    error = CoralError,
    onError = OnCoralError,
    errorContainer = CoralErrorContainer,
    onErrorContainer = OnCoralErrorContainer
)

private val GoalEdgeLightColorScheme = lightColorScheme(
    primary = LightEmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = LightEmeraldContainer,
    onPrimaryContainer = LightEmeraldOnContainer,
    secondary = LightGoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightGoldContainer,
    onSecondaryContainer = LightGoldOnContainer,
    tertiary = LightSkyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightSkyContainer,
    onTertiaryContainer = LightSkyOnContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightSurfaceVariant,
    error = LightError,
    onError = Color.White,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

val GoalEdgeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GoalEdgeTheme(
    themeMode: com.example.data.local.AppThemeMode = com.example.data.local.AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        com.example.data.local.AppThemeMode.DARK -> true
        com.example.data.local.AppThemeMode.LIGHT -> false
        com.example.data.local.AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) GoalEdgeDarkColorScheme else GoalEdgeLightColorScheme
    val semanticColors = if (useDark) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalGoalEdgeColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GoalEdgeTypography,
            shapes = GoalEdgeShapes,
            content = content
        )
    }
}

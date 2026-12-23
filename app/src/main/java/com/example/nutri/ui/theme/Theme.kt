package com.example.nutri.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NutriExtendedColors(
    val canvas: Color = NutriCanvas,
    val surface: Color = NutriSurface,
    val surfaceElevated: Color = NutriSurfaceElevated,
    val surfaceMuted: Color = NutriSurfaceMuted,
    val surfaceGlass: Color = NutriSurfaceGlass,
    val border: Color = NutriBorder,
    val borderStrong: Color = NutriBorderStrong,
    val divider: Color = NutriDivider,
    val textPrimary: Color = NutriTextPrimary,
    val textSecondary: Color = NutriTextSecondary,
    val textTertiary: Color = NutriTextTertiary,
    val brandOrange: Color = NutriOrange,
    val brandOrangeSoft: Color = NutriOrangeSoft,
    val brandOrangeGlow: Color = NutriOrangeGlow,
    val trackNeutral: Color = NutriOrangeTrack,
    val successGreen: Color = NutriGreen,
    val successGreenText: Color = NutriGreenText,
    val successGreenSoft: Color = NutriGreenSoft,
    val premiumPeach: Color = NutriPeach,
    val premiumSky: Color = NutriSkyBlue,
    val amber: Color = NutriAmber
)

@Immutable
data class NutriSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val cardCorner: Dp = 26.dp,
    val cardCornerLarge: Dp = 28.dp,
    val rowCorner: Dp = 18.dp,
    val minTouchTarget: Dp = 48.dp,
    val bottomBarClearance: Dp = 104.dp
)

val LocalNutriColors = staticCompositionLocalOf { NutriExtendedColors() }
val LocalNutriSpacing = staticCompositionLocalOf { NutriSpacing() }

private val NutriLightColorScheme = lightColorScheme(
    primary = NutriOrange,
    onPrimary = Color.White,
    primaryContainer = NutriOrangeSoft,
    onPrimaryContainer = NutriOrangePressed,
    secondary = NutriTextPrimary,
    onSecondary = Color.White,
    secondaryContainer = NutriSurfaceMuted,
    onSecondaryContainer = NutriTextPrimary,
    tertiary = NutriGreenText,
    onTertiary = Color.White,
    tertiaryContainer = NutriGreenSoft,
    onTertiaryContainer = NutriGreenText,
    background = NutriCanvas,
    onBackground = NutriTextPrimary,
    surface = NutriSurface,
    onSurface = NutriTextPrimary,
    surfaceVariant = NutriSurfaceMuted,
    onSurfaceVariant = NutriTextSecondary,
    outline = NutriBorder,
    outlineVariant = NutriDivider,
    error = NutriRose,
    onError = Color.White
)

private val NutriShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object NutriThemeDefaults {
    val colors: NutriExtendedColors
        @Composable get() = LocalNutriColors.current

    val spacing: NutriSpacing
        @Composable get() = LocalNutriSpacing.current
}

/**
 * Light-first minimalist theme for Nutri AI.
 * Dynamic color is intentionally disabled by default to preserve exact brand palette fidelity.
 */
@Composable
fun NutriTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalNutriColors provides NutriExtendedColors(),
        LocalNutriSpacing provides NutriSpacing()
    ) {
        MaterialTheme(
            colorScheme = NutriLightColorScheme,
            typography = NutriTypography,
            shapes = NutriShapes,
            content = content
        )
    }
}


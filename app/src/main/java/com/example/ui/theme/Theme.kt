package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MiliLightColorScheme = lightColorScheme(
    primary = MiliTealPrimary,
    onPrimary = MiliSurfaceWhite,
    primaryContainer = MiliTealGlow,
    onPrimaryContainer = MiliDeepOceanDark,
    secondary = MiliPinkCard,
    onSecondary = MiliSurfaceWhite,
    secondaryContainer = MiliBlushBg,
    onSecondaryContainer = MiliInkDark,
    tertiary = MiliIndigo,
    onTertiary = MiliSurfaceWhite,
    tertiaryContainer = MiliCreamYellow,
    onTertiaryContainer = MiliInkDark,
    background = MiliBlushSoft,
    onBackground = MiliInkDark,
    surface = MiliSurfaceWhite,
    onSurface = MiliInkDark,
    surfaceVariant = MiliSurfaceTint,
    onSurfaceVariant = MiliInkMuted,
    outline = MiliOutlineSoft
)

val MiliShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MiliTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MiliLightColorScheme,
        typography = MiliTypography,
        shapes = MiliShapes,
        content = content
    )
}

package com.gghez.game2048.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightScheme = lightColorScheme(
    background = AppBackgroundLight,
    surface = SurfaceLight,
    onBackground = BodyTextLight,
    onSurface = BodyTextLight,
    primary = Accent,
    onPrimary = Snow,
    secondaryContainer = Color(0xFFFBD5DF),
    onSecondaryContainer = Color(0xFF6B1F3A),
)

private val DarkScheme = darkColorScheme(
    background = AppBackgroundDark,
    surface = SurfaceDark,
    onBackground = BodyTextDark,
    onSurface = BodyTextDark,
    primary = Accent,
    onPrimary = Snow,
    secondaryContainer = Color(0xFF4A4B82),
    onSecondaryContainer = Color(0xFFF1EDFF),
)

// Slightly squared corners: wooden plaques and washi paper, not bubbly.
private val YokaiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun Game2048Theme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography,
        shapes = YokaiShapes,
        content = content,
    )
}
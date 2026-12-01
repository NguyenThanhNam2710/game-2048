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
    secondaryContainer = Color(0xFFFFD9DB),
    onSecondaryContainer = Color(0xFF7A0F1A),
)

private val DarkScheme = darkColorScheme(
    background = AppBackgroundDark,
    surface = SurfaceDark,
    onBackground = BodyTextDark,
    onSurface = BodyTextDark,
    primary = Accent,
    onPrimary = Snow,
    secondaryContainer = Color(0xFF4A1A20),
    onSecondaryContainer = Color(0xFFFFD9DB),
)

// Sportier, tighter corners than the soft/kawaii branches.
private val GarageShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun Game2048Theme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography,
        shapes = GarageShapes,
        content = content,
    )
}

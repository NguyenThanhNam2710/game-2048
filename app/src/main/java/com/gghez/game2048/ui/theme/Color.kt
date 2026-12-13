package com.gghez.game2048.ui.theme

import androidx.compose.ui.graphics.Color

// "Midnight Garage": asphalt, carbon, chrome, racing red, neon amber.
val Asphalt = Color(0xFF0F1115)
val Carbon = Color(0xFF181B21)
val Steel = Color(0xFF2A2F38)
val Chrome = Color(0xFFE6E9EF)
val Silver = Color(0xFF9AA3B2)
val RacingRed = Color(0xFFE5232E)
val NeonAmber = Color(0xFFFFB020)
val Ice = Color(0xFF3DD6F5)
val Pearl = Color(0xFFF4F5F7)

// Light theme: cool "twilight" slate-blue instead of near-white, so it still feels like Midnight Garage.
val AppBackgroundLight = Color(0xFFDCE3EE)
val SurfaceLight = Color(0xFFF3F6FB)
val BodyTextLight = Color(0xFF263041)

val AppBackgroundDark = Asphalt
val SurfaceDark = Carbon
val BodyTextDark = Color(0xFFB8C0CC)

// Board & empty cells
val BoardLight = Color(0xFF9FAABD)
val EmptyCellLight = Color(0xFFBBC5D5)
val BoardDark = Color(0xFF23272F)
val EmptyCellDark = Color(0xFF14171C)

val Accent = RacingRed
val Snow = Color(0xFFFFFFFF)

object TileColors {
    // Cool -> hot ramp: ice blue, amber, orange, red, deep burgundy, gold.
    // Pair = (background, text).
    private val accents = mapOf(
        8 to (Color(0xFF7FD3EA) to Color(0xFF06303B)),
        16 to (Color(0xFF3FA7D6) to Color.White),
        32 to (Color(0xFFFFB020) to Color(0xFF3A2400)),
        64 to (Color(0xFFF0801E) to Color.White),
        128 to (Color(0xFFEC5B2B) to Color.White),
        256 to (Color(0xFFE5232E) to Color.White),
        512 to (Color(0xFFB3122D) to Color.White),
        1024 to (Color(0xFF7A0F2E) to Color.White),
        2048 to (Color(0xFFFFC83D) to Color(0xFF3A2A00)),
    )
    private val fallback = Color(0xFFFFC83D) to Color(0xFF3A2A00)

    fun bg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFF3A4150) else Color(0xFFF1F4F9)
        4 -> if (dark) Color(0xFF4A5264) else Color(0xFFDCE2EC)
        else -> (accents[value] ?: fallback).first
    }

    fun fg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFFD3D9E4) else Color(0xFF4A5264)
        4 -> if (dark) Color(0xFFE6E9EF) else Color(0xFF3A414D)
        else -> (accents[value] ?: fallback).second
    }

    /** Tiny vehicle shown in the corner of each tile. */
    fun emoji(value: Int): String = when (value) {
        2 -> "🔧"
        4 -> "🛞"
        8 -> "🚗"
        16 -> "🚙"
        32 -> "🛻"
        64 -> "🚓"
        128 -> "🚕"
        256 -> "🚌"
        512 -> "🏍️"
        1024 -> "🏎️"
        else -> if (value >= 2048) "🏆" else ""
    }
}

package com.gghez.game2048.ui.theme

import androidx.compose.ui.graphics.Color

// "Mist & Sage" palette: soft misty greens/teals for a calm, relaxing feel.
// Base tones (names kept so Theme.kt / GameGrid.kt need no changes)
val Base03 = Color(0xFF14201F) // darkest background (dark mode)
val Base02 = Color(0xFF1D2D2B) // dark surface
val Base01 = Color(0xFF4F625A) // light-mode emphasized text
val Base00 = Color(0xFF5F746B) // light-mode body text
val Base0 = Color(0xFFA9C2BC)  // dark-mode body text
val Base1 = Color(0xFFC3D6D0)  // dark-mode emphasized text
val Base2 = Color(0xFFE3EBE2)  // light surface
val Base3 = Color(0xFFF4F7F3)  // lightest background (light mode)

// Semantic aliases used by the Material color scheme
val AppBackgroundLight = Base3
val SurfaceLight = Base2
val BodyTextLight = Base00
val EmphasizedTextLight = Base01

val AppBackgroundDark = Base03
val SurfaceDark = Base02
val BodyTextDark = Base0
val EmphasizedTextDark = Base1

// Board & empty cells.
// Light mode: the board is a clearly darker sage and the empty cells sit between the
// board and the tiles, so low-value tiles (2, 4, 8) no longer blend into the board.
val BoardLight = Color(0xFFA9BCAE)
val EmptyCellLight = Color(0xFFC4D3C7)
val BoardDark = Color(0xFF243634)
val EmptyCellDark = Color(0xFF1A2927)

// Shared accent for primary controls
val Accent = Color(0xFF5FA8A0)

// Text/icon colour on top of the accent (buttons, switches)
val Snow = Color(0xFFFAFCFA)

object TileColors {
    // Pastel gradient from sage green -> teal -> blue -> violet -> pink -> warm gold.
    // Pair = (background, text). Dark text on light tiles, white on deep tiles.
    // 8 and 16 are deliberately different hues (green vs teal) so they read apart.
    private val accents = mapOf(
        8 to (Color(0xFF8FD1A1) to Color(0xFF0F3A22)),
        16 to (Color(0xFF78BFB6) to Color(0xFF12403A)),
        32 to (Color(0xFF6FB1C4) to Color(0xFF0E2F3A)),
        64 to (Color(0xFF7F9FD6) to Color(0xFF0E2250)),
        128 to (Color(0xFF8575CF) to Color.White),
        256 to (Color(0xFFB77FC9) to Color.White),
        512 to (Color(0xFFD9708F) to Color.White),
        1024 to (Color(0xFFF2A07B) to Color(0xFF3A1F12)),
        2048 to (Color(0xFFF0C75E) to Color(0xFF3A2C08)),
    )
    // Gold emphasis for anything beyond 2048.
    private val fallback = Color(0xFFF0C75E) to Color(0xFF3A2C08)

    // 2 / 4 / 8 are the hardest to tell apart, so they get distinct hue AND lightness:
    //   2 = white       (light) / teal-grey  (dark)
    //   4 = warm sand   (light) / soft amber (dark), never close to the sage board
    //   8 = mint green  (both)
    fun bg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFF4F7470) else Color(0xFFFFFFFF)
        4 -> if (dark) Color(0xFFC49A5C) else Color(0xFFF6DFA0)
        else -> (accents[value] ?: fallback).first
    }

    fun fg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFFDCEBE7) else Color(0xFF4A5A50)
        4 -> if (dark) Color(0xFF2A1B07) else Color(0xFF4A3A0E)
        else -> (accents[value] ?: fallback).second
    }
}
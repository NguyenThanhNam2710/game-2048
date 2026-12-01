package com.gghez.game2048.ui.theme

import androidx.compose.ui.graphics.Color

// "Yokai Matsuri" palette: washi paper, sumi ink, vermillion, sakura, wisteria.
val Base03 = Color(0xFF14142B) // indigo night (dark bg)
val Base02 = Color(0xFF1F2040) // dark surface
val Base01 = Color(0xFF1F1F2E) // light emphasized text (sumi)
val Base00 = Color(0xFF3A3A4A) // light body text
val Base0 = Color(0xFFD8D4EA)  // dark body text
val Base1 = Color(0xFFF4EFFF)  // dark emphasized text
val Base2 = Color(0xFFEFE4CC)  // light surface
val Base3 = Color(0xFFF7F1E3)  // washi background

val AppBackgroundLight = Base3
val SurfaceLight = Base2
val BodyTextLight = Base00
val EmphasizedTextLight = Base01

val AppBackgroundDark = Base03
val SurfaceDark = Base02
val BodyTextDark = Base0
val EmphasizedTextDark = Base1

val BoardLight = Color(0xFFCDBD9C)
val EmptyCellLight = Color(0xFFE4D8BD)
val BoardDark = Color(0xFF2A2B55)
val EmptyCellDark = Color(0xFF1D1E3E)

val Accent = Color(0xFFD9453D) // shu (vermillion)
val Snow = Color(0xFFFFFAF2)

// Names kept so GameScreen/ScoreCard gradients still compile.
val Bubblegum = Color(0xFFF7B6C8) // sakura
val Lavender = Color(0xFFA99BE0)  // fuji (wisteria)
val Peach = Color(0xFFFFB07A)

object TileColors {
    private val accents = mapOf(
        8 to (Color(0xFFF9B4C6) to Color(0xFF6B1F3A)),
        16 to (Color(0xFFF58FA9) to Color(0xFF5A1230)),
        32 to (Color(0xFFE8604F) to Color.White),
        64 to (Color(0xFFD9453D) to Color.White),
        128 to (Color(0xFFA99BE0) to Color.White),
        256 to (Color(0xFF8574D1) to Color.White),
        512 to (Color(0xFF8DBF8B) to Color(0xFF1E4A2A)),
        1024 to (Color(0xFF3F5EA8) to Color.White),
        2048 to (Color(0xFFE6B422) to Color(0xFF4A3300)),
    )
    private val fallback = Color(0xFFE6B422) to Color(0xFF4A3300)

    fun bg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFF3A3B6B) else Color(0xFFFFF4E0)
        4 -> if (dark) Color(0xFF4A4B82) else Color(0xFFFBE3C4)
        else -> (accents[value] ?: fallback).first
    }

    fun fg(value: Int, dark: Boolean): Color = when (value) {
        2 -> if (dark) Color(0xFFE9E4FF) else Color(0xFF7A5C3A)
        4 -> if (dark) Color(0xFFF1EDFF) else Color(0xFF6B4A2A)
        else -> (accents[value] ?: fallback).second
    }

    /** Folklore / Japanese-culture mascot in each tile's corner (all public domain themes). */
    fun emoji(value: Int): String = when (value) {
        2 -> "🍙"
        4 -> "🍡"
        8 -> "🍵"
        16 -> "🍜"
        32 -> "🎐"
        64 -> "🏮"
        128 -> "🦊"   // kitsune
        256 -> "🦝"   // tanuki
        512 -> "🐉"   // ryu
        1024 -> "⛩️"
        else -> if (value >= 2048) "🌕" else "" // Kaguya-hime's moon
    }
}
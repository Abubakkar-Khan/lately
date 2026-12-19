package com.lately.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Solid surfaces only. Three looks: Black, Dusk (muted dark) and Light. */
@Immutable
data class LatelyPalette(
    val bg: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val ink: Color,
    val inkSoft: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color,
    val isDark: Boolean
)

val BlackPalette = LatelyPalette(
    bg = Color(0xFF09090B),
    surface = Color(0xFF141417),
    surfaceHigh = Color(0xFF1F1F24),
    ink = Color(0xFFF5F2EA),
    inkSoft = Color(0xFFA09DA6),
    line = Color(0xFF2B2B31),
    accent = Color(0xFFD9F36B),
    onAccent = Color(0xFF14160A),
    isDark = true
)

val DuskPalette = LatelyPalette(
    bg = Color(0xFF17141D),
    surface = Color(0xFF211D2A),
    surfaceHigh = Color(0xFF2D2838),
    ink = Color(0xFFEFE8F3),
    inkSoft = Color(0xFFA9A1B8),
    line = Color(0xFF3B3548),
    accent = Color(0xFFF0BBA9),
    onAccent = Color(0xFF2B1D18),
    isDark = true
)

val LightPalette = LatelyPalette(
    bg = Color(0xFFFBF6EE),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF2EBDD),
    ink = Color(0xFF1E1C21),
    inkSoft = Color(0xFF6A656E),
    line = Color(0xFFE7DECE),
    accent = Color(0xFF2F5D3A),
    onAccent = Color(0xFFFFFFFF),
    isDark = false
)

/** The flower's face, the same in every theme. */
val FaceYellow = Color(0xFFFFD166)
val FaceInk = Color(0xFF2A2230)

fun paletteFor(mode: String): LatelyPalette = when (mode) {
    "LIGHT" -> LightPalette
    "DUSK" -> DuskPalette
    else -> BlackPalette
}

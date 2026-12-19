package com.lately.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.lately.app.domain.model.parseHexColor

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
    val accentShade: Color,
    val onAccent: Color,
    val isDark: Boolean,
    // How area colors are re-toned for this theme (HSL saturation factor and lightness).
    val petalSat: Float,
    val petalLight: Float
)

val BlackPalette = LatelyPalette(
    bg = Color(0xFF0B0B0E),
    surface = Color(0xFF16161B),
    surfaceHigh = Color(0xFF212128),
    ink = Color(0xFFF6F3EC),
    inkSoft = Color(0xFFA3A0AA),
    line = Color(0xFF2C2C34),
    accent = Color(0xFFD7F26E),
    accentShade = Color(0xFF9DB63A),
    onAccent = Color(0xFF15170B),
    isDark = true,
    petalSat = 0.88f,
    petalLight = 0.70f
)

val DuskPalette = LatelyPalette(
    bg = Color(0xFF18151E),
    surface = Color(0xFF221E2B),
    surfaceHigh = Color(0xFF2E2939),
    ink = Color(0xFFF0E9F4),
    inkSoft = Color(0xFFAAA2B9),
    line = Color(0xFF3B3548),
    accent = Color(0xFFF2BFAE),
    accentShade = Color(0xFFC48C7A),
    onAccent = Color(0xFF2B1D18),
    isDark = true,
    petalSat = 0.52f,
    petalLight = 0.74f
)

val LightPalette = LatelyPalette(
    bg = Color(0xFFFBF6EE),
    surface = Color(0xFFFFFFFF),
    surfaceHigh = Color(0xFFF1EADC),
    ink = Color(0xFF1F1C22),
    inkSoft = Color(0xFF68636C),
    line = Color(0xFFE6DCCB),
    accent = Color(0xFF2F6B40),
    accentShade = Color(0xFF1D4729),
    onAccent = Color(0xFFFFFFFF),
    isDark = false,
    petalSat = 0.80f,
    petalLight = 0.66f
)

/** The flower's face, the same in every theme. */
val FaceYellow = Color(0xFFFFD166)
val FaceShade = Color(0xFFE5A93C)
val FaceInk = Color(0xFF2A2230)
val CheekPink = Color(0xFFFF8FA8)
val LeafGreen = Color(0xFF7CC97F)

fun paletteFor(mode: String): LatelyPalette = when (mode) {
    "LIGHT" -> LightPalette
    "DUSK" -> DuskPalette
    else -> BlackPalette
}

/** One area color, re-toned so it sits right on the current theme. */
@Immutable
data class AreaTone(
    val fill: Color,   // main petal / badge color
    val shade: Color,  // the darker lip under poppy shapes
    val light: Color,  // highlights and liquid surface
    val empty: Color,  // unfilled part of a petal
    val line: Color    // outlines that must read on the background
)

private fun hsl(h: Float, s: Float, l: Float): Color =
    Color(ColorUtils.HSLToColor(floatArrayOf(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))))

fun LatelyPalette.tone(base: Color): AreaTone {
    val out = FloatArray(3)
    ColorUtils.colorToHSL(base.toArgb(), out)
    val h = out[0]
    val s = out[1] * petalSat
    val fill = hsl(h, s, petalLight)
    val shade = hsl(h, s * 1.05f, petalLight - 0.16f)
    val light = hsl(h, s * 0.85f, minOf(petalLight + 0.15f, 0.93f))
    val empty = lerp(surfaceHigh, fill, if (isDark) 0.2f else 0.28f)
    return AreaTone(fill, shade, light, empty, if (isDark) light else shade)
}

@Composable
@ReadOnlyComposable
fun areaTone(hex: String): AreaTone = Lately.palette.tone(parseHexColor(hex))

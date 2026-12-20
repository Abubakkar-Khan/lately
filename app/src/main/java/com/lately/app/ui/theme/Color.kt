package com.lately.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
    onAccent = Color(0xFFFFFFFF),
    isDark = false,
    petalSat = 0.80f,
    petalLight = 0.66f
)

/** The flower's face, the same in every theme. */
val FaceYellow = Color(0xFFFFD166)
val FaceInk = Color(0xFF2A2230)
val CheekPink = Color(0xFFFF8FA8)
val LeafGreen = Color(0xFF7CC97F)

val OceanPalette = BlackPalette.copy(
    bg = Color(0xFF0A1620), surface = Color(0xFF112331), surfaceHigh = Color(0xFF1A3347),
    ink = Color(0xFFE9F4FA), inkSoft = Color(0xFF93AFC2), line = Color(0xFF213C52),
    accent = Color(0xFF6FD3F0), onAccent = Color(0xFF06202B)
)

val ForestPalette = BlackPalette.copy(
    bg = Color(0xFF0C1510), surface = Color(0xFF15221A), surfaceHigh = Color(0xFF1F3226),
    ink = Color(0xFFEAF3EA), inkSoft = Color(0xFF9AB5A0), line = Color(0xFF2A4332),
    accent = Color(0xFF9BE58A), onAccent = Color(0xFF0E2210)
)

val BerryPalette = BlackPalette.copy(
    bg = Color(0xFF170B14), surface = Color(0xFF24121F), surfaceHigh = Color(0xFF351B2E),
    ink = Color(0xFFF8E9F1), inkSoft = Color(0xFFBD98AE), line = Color(0xFF4A2640),
    accent = Color(0xFFFF8FBF), onAccent = Color(0xFF3A0E24)
)

val SandPalette = LightPalette.copy(
    bg = Color(0xFFF6EEDF), surface = Color(0xFFFFFBF2), surfaceHigh = Color(0xFFEBDFC8),
    ink = Color(0xFF2A2118), inkSoft = Color(0xFF7A6B58), line = Color(0xFFDDCFB6),
    accent = Color(0xFFB5532B), onAccent = Color(0xFFFFFFFF)
)

val SkyPalette = LightPalette.copy(
    bg = Color(0xFFEEF5FB), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFDCE9F5),
    ink = Color(0xFF14202C), inkSoft = Color(0xFF5A6B7C), line = Color(0xFFCFDDEB),
    accent = Color(0xFF2F6FD0), onAccent = Color(0xFFFFFFFF)
)

val MintPalette = LightPalette.copy(
    bg = Color(0xFFEDF7F0), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFD8EBDD),
    ink = Color(0xFF14241A), inkSoft = Color(0xFF5A7262), line = Color(0xFFC8E0CF),
    accent = Color(0xFF197A49), onAccent = Color(0xFFFFFFFF)
)

/** Every theme, in the order the picker shows them. */
val ThemeOptions: List<Pair<String, String>> = listOf(
    "DARK" to "Black", "DUSK" to "Dusk", "OCEAN" to "Ocean",
    "FOREST" to "Forest", "BERRY" to "Berry", "LIGHT" to "Light",
    "SAND" to "Sand", "SKY" to "Sky", "MINT" to "Mint"
)

fun paletteFor(mode: String): LatelyPalette = when (mode) {
    "LIGHT" -> LightPalette
    "DUSK" -> DuskPalette
    "OCEAN" -> OceanPalette
    "FOREST" -> ForestPalette
    "BERRY" -> BerryPalette
    "SAND" -> SandPalette
    "SKY" -> SkyPalette
    "MINT" -> MintPalette
    else -> BlackPalette
}

/** A custom accent: a light version for dark themes and a deeper one for light themes. */
enum class AccentChoice(val label: String, val onDark: Color, val onLight: Color) {
    AUTO("Theme", Color.Unspecified, Color.Unspecified),
    LIME("Lime", Color(0xFFD7F26E), Color(0xFF4F7A12)),
    PEACH("Peach", Color(0xFFF2BFAE), Color(0xFFB5532B)),
    SKY("Sky", Color(0xFF7DC4F5), Color(0xFF2F6FD0)),
    LAVENDER("Lavender", Color(0xFFC9B3FF), Color(0xFF6B49C8)),
    ROSE("Rose", Color(0xFFFF9EC0), Color(0xFFC23B75)),
    MINT("Mint", Color(0xFF8FE0BF), Color(0xFF197A49)),
    GOLD("Gold", Color(0xFFFFD166), Color(0xFF9A6A00))
}

fun accentFor(key: String): AccentChoice = AccentChoice.entries.firstOrNull { it.name == key } ?: AccentChoice.AUTO

/** [palette] with the chosen accent swapped in, and text on it picked for contrast. */
fun LatelyPalette.withAccent(choice: AccentChoice): LatelyPalette {
    if (choice == AccentChoice.AUTO) return this
    val color = if (isDark) choice.onDark else choice.onLight
    val onAccent = if (color.luminance() > 0.4f) Color(0xFF15170B) else Color.White
    return copy(accent = color, onAccent = onAccent)
}
/** One area color, re-toned so it sits right on the current theme. */
@Immutable
data class AreaTone(
    val fill: Color,   // main petal / badge color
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
    val light = hsl(h, s * 0.85f, minOf(petalLight + 0.15f, 0.93f))
    val empty = lerp(surfaceHigh, fill, if (isDark) 0.2f else 0.28f)
    return AreaTone(fill, light, empty, if (isDark) light else hsl(h, s * 1.05f, petalLight - 0.2f))
}

@Composable
@ReadOnlyComposable
fun areaTone(hex: String): AreaTone = Lately.palette.tone(parseHexColor(hex))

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

val AmoledPalette = BlackPalette.copy(
    bg = Color(0xFF000000), surface = Color(0xFF080808), surfaceHigh = Color(0xFF151515),
    ink = Color(0xFFFFFFFF), inkSoft = Color(0xFFA8A8A8), line = Color(0xFF262626),
    accent = Color(0xFFB6FF3B), onAccent = Color(0xFF0C1400)
)

val NeonPalette = BlackPalette.copy(
    bg = Color(0xFF07040F), surface = Color(0xFF12091F), surfaceHigh = Color(0xFF211036),
    ink = Color(0xFFF4EEFF), inkSoft = Color(0xFFA99BC9), line = Color(0xFF3A1F66),
    accent = Color(0xFF00F5D4), onAccent = Color(0xFF06231F), petalSat = 1f, petalLight = 0.62f
)

val CoffeePalette = BlackPalette.copy(
    bg = Color(0xFF1C1410), surface = Color(0xFF271C16), surfaceHigh = Color(0xFF35271E),
    ink = Color(0xFFF3E6D6), inkSoft = Color(0xFFB79F88), line = Color(0xFF4A372A),
    accent = Color(0xFFD9A066), onAccent = Color(0xFF2B1A0B), petalSat = 0.7f, petalLight = 0.68f
)

val PopPalette = LightPalette.copy(
    bg = Color(0xFFFFF3C4), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFFFDD66),
    ink = Color(0xFF111111), inkSoft = Color(0xFF4B4B4B), line = Color(0xFF111111),
    accent = Color(0xFFE5202A), onAccent = Color(0xFFFFFFFF), petalSat = 1f, petalLight = 0.58f
)

val NoirPalette = BlackPalette.copy(
    bg = Color(0xFF0E0E0E), surface = Color(0xFF1A1A1A), surfaceHigh = Color(0xFF262626),
    ink = Color(0xFFEDEDED), inkSoft = Color(0xFF9A9A9A), line = Color(0xFF3A3A3A),
    accent = Color(0xFFE34234), onAccent = Color(0xFFFFFFFF), petalSat = 0.4f, petalLight = 0.72f
)

val SpiderPalette = BlackPalette.copy(
    bg = Color(0xFF12082B), surface = Color(0xFF1D0F42), surfaceHigh = Color(0xFF2D1766),
    ink = Color(0xFFFFFFFF), inkSoft = Color(0xFFB7A6E8), line = Color(0xFF4B2AA8),
    accent = Color(0xFFFF1F4B), onAccent = Color(0xFFFFFFFF), petalSat = 1f, petalLight = 0.6f
)

val PaperPalette = LightPalette.copy(
    bg = Color(0xFFF4EFE6), surface = Color(0xFFFBF8F2), surfaceHigh = Color(0xFFE8E0D0),
    ink = Color(0xFF2B2620), inkSoft = Color(0xFF6E6559), line = Color(0xFFD8CEBB),
    accent = Color(0xFF3C5A8A), onAccent = Color(0xFFFFFFFF), petalSat = 0.7f, petalLight = 0.6f
)

val PastelPalette = LightPalette.copy(
    bg = Color(0xFFFFF1F6), surface = Color(0xFFFFFFFF), surfaceHigh = Color(0xFFFBDCE8),
    ink = Color(0xFF3D2B3A), inkSoft = Color(0xFF85708A), line = Color(0xFFF3C6D8),
    accent = Color(0xFF9A5BD0), onAccent = Color(0xFFFFFFFF), petalSat = 0.6f, petalLight = 0.7f
)

val GlassPalette = BlackPalette.copy(
    bg = Color(0xFF0F1B2D), surface = Color(0xFF1B2C45), surfaceHigh = Color(0xFF2A4166),
    ink = Color(0xFFF0F6FF), inkSoft = Color(0xFF9FB6D6), line = Color(0xFF4A6C9E),
    accent = Color(0xFF7FD6FF), onAccent = Color(0xFF062033), petalSat = 0.8f, petalLight = 0.72f
)

val SunsetPalette = BlackPalette.copy(
    bg = Color(0xFF2A1020), surface = Color(0xFF3A1830), surfaceHigh = Color(0xFF502342),
    ink = Color(0xFFFFEDE3), inkSoft = Color(0xFFD6A9A4), line = Color(0xFF6B2E55),
    accent = Color(0xFFFF9A5B), onAccent = Color(0xFF3A1305)
)

val ContrastPalette = BlackPalette.copy(
    bg = Color(0xFF000000), surface = Color(0xFF000000), surfaceHigh = Color(0xFF1F1F1F),
    ink = Color(0xFFFFFFFF), inkSoft = Color(0xFFE0E0E0), line = Color(0xFFFFFFFF),
    accent = Color(0xFFFFEB3B), onAccent = Color(0xFF000000), petalSat = 1f, petalLight = 0.7f
)
/** Every theme, in the order the picker shows them. */
val ThemeOptions: List<Pair<String, String>> = listOf(
    "AUTO" to "Auto", "DARK" to "Black", "AMOLED" to "AMOLED", "DUSK" to "Dusk", "OCEAN" to "Ocean",
    "FOREST" to "Forest", "BERRY" to "Berry", "COFFEE" to "Coffee", "SUNSET" to "Sunset", "GLASS" to "Glass",
    "NEON" to "Neon", "SPIDER" to "Spider", "NOIR" to "Noir", "CONTRAST" to "High contrast",
    "LIGHT" to "Light", "SAND" to "Sand", "SKY" to "Sky", "MINT" to "Mint",
    "PAPER" to "Paper", "PASTEL" to "Pastel", "POP" to "Pop art"
)

fun paletteFor(mode: String): LatelyPalette = if (mode.startsWith("C:")) customPaletteFromKey(mode) else when (mode) {
    "LIGHT" -> LightPalette
    "DUSK" -> DuskPalette
    "OCEAN" -> OceanPalette
    "FOREST" -> ForestPalette
    "BERRY" -> BerryPalette
    "SAND" -> SandPalette
    "SKY" -> SkyPalette
    "MINT" -> MintPalette
    "AMOLED" -> AmoledPalette
    "NEON" -> NeonPalette
    "COFFEE" -> CoffeePalette
    "POP" -> PopPalette
    "NOIR" -> NoirPalette
    "SPIDER" -> SpiderPalette
    "PAPER" -> PaperPalette
    "PASTEL" -> PastelPalette
    "GLASS" -> GlassPalette
    "SUNSET" -> SunsetPalette
    "CONTRAST" -> ContrastPalette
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

/** WCAG contrast ratio between two colors, 1 to 21. */
fun contrastRatio(a: Color, b: Color): Float {
    val la = a.luminance() + 0.05f
    val lb = b.luminance() + 0.05f
    return maxOf(la, lb) / minOf(la, lb)
}

private fun hsl(h: Float, s: Float, l: Float): Color =
    Color(ColorUtils.HSLToColor(floatArrayOf(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))))

fun LatelyPalette.tone(base: Color): AreaTone {
    val out = FloatArray(3)
    ColorUtils.colorToHSL(base.toArgb(), out)
    val h = out[0]
    val s = out[1] * petalSat
    // Petals must stand out from the page: nudge the lightness away from the background until they do.
    var lightness = petalLight
    var fill = hsl(h, s, lightness)
    var tries = 0
    while (contrastRatio(fill, bg) < 2.2f && tries++ < 10) {
        lightness += if (bg.luminance() < 0.5f) 0.04f else -0.04f
        fill = hsl(h, s, lightness)
    }
    val petalLight = lightness
    val light = hsl(h, s * 0.85f, minOf(petalLight + 0.15f, 0.93f))
    val empty = lerp(surfaceHigh, fill, if (isDark) 0.2f else 0.28f)
    return AreaTone(fill, light, empty, if (isDark) light else hsl(h, s * 1.05f, petalLight - 0.2f))
}

@Composable
@ReadOnlyComposable
fun areaTone(hex: String): AreaTone = Lately.palette.tone(parseHexColor(hex))


// ---- Custom themes --------------------------------------------------------

/** A saved theme made by the person: three colors, everything else is derived from them. */
data class CustomTheme(val name: String, val bg: String, val ink: String, val accent: String) {
    val key: String get() = "C:${bg.removePrefix("#")}:${ink.removePrefix("#")}:${accent.removePrefix("#")}"

    companion object {
        /** Saved as one line per theme: name|bg|ink|accent. */
        fun parseAll(raw: String): List<CustomTheme> = raw.lines().mapNotNull { line ->
            val p = line.split('|')
            if (p.size == 4) CustomTheme(p[0], p[1], p[2], p[3]) else null
        }

        fun encodeAll(list: List<CustomTheme>): String =
            list.joinToString("\n") { "${it.name.replace('|', ' ').replace('\n', ' ')}|${it.bg}|${it.ink}|${it.accent}" }

        /** Why these colors cannot be saved, or null when they are fine. */
        fun problem(bg: String, ink: String, accent: String): String? {
            val b = com.lately.app.domain.model.parseHexColor(bg)
            val i = com.lately.app.domain.model.parseHexColor(ink)
            val a = com.lately.app.domain.model.parseHexColor(accent)
            return when {
                com.lately.app.domain.ColorRules.tooClose(bg, ink) ||
                    com.lately.app.domain.ColorRules.tooClose(bg, accent) ||
                    com.lately.app.domain.ColorRules.tooClose(ink, accent) -> "Two of these colors are too alike. Every color needs to be its own."
                contrastRatio(i, b) < 4.5f -> "Text needs more contrast with the background."
                contrastRatio(a, b) < 3f -> "The accent is hard to see on this background."
                else -> null
            }
        }
    }
}

/** Builds a full palette from three chosen colors; surfaces and soft ink are blended from them. */
fun customPalette(bg: Color, ink: Color, accent: Color): LatelyPalette {
    val dark = bg.luminance() < 0.5f
    return LatelyPalette(
        bg = bg,
        surface = lerp(bg, ink, 0.07f),
        surfaceHigh = lerp(bg, ink, 0.14f),
        ink = ink,
        inkSoft = lerp(bg, ink, 0.66f),
        line = lerp(bg, ink, 0.24f),
        accent = accent,
        onAccent = if (accent.luminance() > 0.4f) Color(0xFF15170B) else Color.White,
        isDark = dark,
        petalSat = if (dark) 0.88f else 0.8f,
        petalLight = if (dark) 0.7f else 0.62f
    )
}

private fun customPaletteFromKey(key: String): LatelyPalette {
    val p = key.split(':')
    fun c(i: Int) = com.lately.app.domain.model.parseHexColor("#" + p.getOrElse(i) { "000000" })
    return customPalette(c(1), c(2), c(3))
}
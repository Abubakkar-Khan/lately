package com.lately.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import com.lately.app.domain.ColorRules
import com.lately.app.domain.model.parseHexColor

/**
 * How Blossom's petals are colored. NATURAL uses each area's own color; the others recolor every
 * petal from one family, so the whole flower looks like one theme (neon, coffee, pop art...).
 * Within a scheme no two petals share a color, and the theme's contrast guard keeps them readable.
 */
enum class PetalScheme(val label: String, val colors: List<String>) {
    NATURAL("Natural", emptyList()),
    MONO("One color", emptyList()),
    NEON("Neon", listOf("#FF2E97", "#00F5D4", "#FEE440", "#9B5DE5", "#00BBF9", "#7CFF4F", "#FF8A00", "#FF4D4D", "#4DFFB8", "#F15BB5")),
    COFFEE("Coffee", listOf("#C69C6D", "#E4C9A8", "#7B5236", "#D9A066", "#A67B5B", "#F0DDC2", "#8C6A4A", "#B5835A", "#5E3B26", "#D2B48C")),
    POP("Pop art", listOf("#FF2A2A", "#FFD400", "#0A5CFF", "#FF70C8", "#00C2A8", "#FF8A00", "#7A2BFF", "#37D67A", "#00B7FF", "#FF5EA8")),
    NOIR("Noir", listOf("#F2F2F2", "#8E8E8E", "#C8C8C8", "#E34234", "#6B6B6B", "#AEAEAE", "#DADADA", "#7C7C7C", "#B8B8B8", "#9E9E9E")),
    SPIDER("Spider-verse", listOf("#FF1F4B", "#00E5FF", "#FFE600", "#7B2CFF", "#FF4DCC", "#00FF9C", "#FF7A00", "#2B7BFF", "#C6FF00", "#FF6B9A")),
    SUNSET("Sunset", listOf("#FF5E5B", "#FFB86B", "#E56B9A", "#FFD97D", "#C74B8B", "#FF8A5B", "#8E3B9E", "#FFE9A8", "#FF7E8B", "#B05FC4")),
    CANDY("Candy", listOf("#FFB3D9", "#B3E5FF", "#FFF3A8", "#C9B3FF", "#B3FFD9", "#FFC9A8", "#E5B3FF", "#A8FFF0", "#FFB3B3", "#D9FFA8")),
    OCEAN("Ocean", listOf("#0077B6", "#00B4D8", "#90E0EF", "#48CAE4", "#023E8A", "#ADE8F4", "#0096C7", "#CAF0F8", "#3A86FF", "#5EEAD4"));

    companion object {
        const val KEY = "petalScheme"
        const val MONO_KEY = "petalMono"
        fun from(key: String): PetalScheme = entries.firstOrNull { it.name == key } ?: NATURAL
    }
}

object PetalSchemes {
    /** One color per petal for [scheme], or null for NATURAL (use each area's own color). */
    fun colors(scheme: PetalScheme, monoHex: String, count: Int): List<Color>? = when (scheme) {
        PetalScheme.NATURAL -> null
        PetalScheme.MONO -> shades(monoHex, count)
        else -> distinct(scheme.colors, count)
    }

    /** Lighter and darker shades of one color, nudged in hue and saturation so neighbors differ. */
    private fun shades(hex: String, count: Int): List<Color> {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(parseHexColor(hex).toArgb(), hsl)
        val n = count.coerceAtLeast(1)
        return List(n) { i ->
            val t = if (n == 1) 0.5f else i / (n - 1f)
            // Alternate light and dark so neighbouring petals never blend into each other.
            val order = if (i % 2 == 0) t else 1f - t
            val l = 0.34f + 0.5f * order
            val h = (hsl[0] + (if (i % 2 == 0) 7f else -7f) * (i / 2)) % 360f
            val s = (hsl[1] * (0.85f + 0.25f * (1f - order))).coerceIn(0.15f, 1f)
            Color(ColorUtils.HSLToColor(floatArrayOf((h + 360f) % 360f, s, l)))
        }
    }

    /** The scheme's colors in order; when more petals than colors exist, extra ones are found by hue. */
    private fun distinct(base: List<String>, count: Int): List<Color> {
        val chosen = ArrayList<String>()
        for (i in 0 until count) {
            val wanted = base.getOrNull(i)
            chosen += if (wanted != null && ColorRules.conflict(wanted, chosen) == null) wanted
            else ColorRules.pickFree(chosen, base)
        }
        return chosen.map { parseHexColor(it) }
    }
}

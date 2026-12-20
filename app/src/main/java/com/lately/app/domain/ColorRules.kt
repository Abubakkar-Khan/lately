package com.lately.app.domain

import kotlin.math.sqrt

/**
 * Rules that keep every color in the app distinct: no two areas (or any two things shown
 * together) may share a color, or one that is too close to tell apart.
 * Pure Kotlin, so it is easy to test.
 */
object ColorRules {
    /** Perceptual-ish distance on a 0..765 scale. Below this, two colors are "the same". */
    const val TOO_CLOSE = 55.0

    fun parse(hex: String): Int? {
        val h = hex.trim().removePrefix("#")
        if (h.length != 6) return null
        return h.toIntOrNull(16)
    }

    fun toHex(rgb: Int): String = "#%06X".format(rgb and 0xFFFFFF)

    /** The "redmean" color distance: cheap and close enough to what eyes see. */
    fun distance(a: Int, b: Int): Double {
        val r1 = (a shr 16) and 0xFF
        val g1 = (a shr 8) and 0xFF
        val b1 = a and 0xFF
        val r2 = (b shr 16) and 0xFF
        val g2 = (b shr 8) and 0xFF
        val b2 = b and 0xFF
        val rm = (r1 + r2) / 2.0
        val dr = (r1 - r2).toDouble()
        val dg = (g1 - g2).toDouble()
        val db = (b1 - b2).toDouble()
        return sqrt((2 + rm / 256) * dr * dr + 4 * dg * dg + (2 + (255 - rm) / 256) * db * db)
    }

    fun tooClose(a: String, b: String): Boolean {
        val x = parse(a) ?: return false
        val y = parse(b) ?: return false
        return distance(x, y) < TOO_CLOSE
    }

    /** The first of [taken] that [candidate] collides with, or null when it is free to use. */
    fun conflict(candidate: String, taken: Collection<String>): String? = taken.firstOrNull { tooClose(candidate, it) }

    /** A fresh color not close to anything in [taken]: tries [preferred] first, then walks the hue wheel. */
    fun pickFree(taken: Collection<String>, preferred: List<String> = emptyList()): String {
        preferred.firstOrNull { conflict(it, taken) == null }?.let { return it }
        for (sat in listOf(0.55f, 0.75f, 0.4f)) {
            for (step in 0 until 24) {
                val candidate = hsvToHex((step * 15f + 7f) % 360f, sat, 0.95f)
                if (conflict(candidate, taken) == null) return candidate
            }
        }
        return preferred.firstOrNull() ?: "#7DB4F5"
    }

    fun hsvToHex(h: Float, s: Float, v: Float): String {
        val c = v * s
        val x = c * (1 - kotlin.math.abs((h / 60f) % 2 - 1))
        val m = v - c
        val (r, g, b) = when {
            h < 60 -> Triple(c, x, 0f)
            h < 120 -> Triple(x, c, 0f)
            h < 180 -> Triple(0f, c, x)
            h < 240 -> Triple(0f, x, c)
            h < 300 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        fun ch(f: Float) = ((f + m) * 255f + 0.5f).toInt().coerceIn(0, 255)
        return toHex((ch(r) shl 16) or (ch(g) shl 8) or ch(b))
    }
}

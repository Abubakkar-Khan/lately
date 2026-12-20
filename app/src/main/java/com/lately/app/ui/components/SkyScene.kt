package com.lately.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.lately.app.domain.Mood
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val TwoPi = (2 * PI).toFloat()

private enum class Weather { Clear, Rain, Sparkle, Wind }

private fun weatherFor(mood: Mood?): Weather = when (mood) {
    Mood.SAD, Mood.TIRED -> Weather.Rain
    Mood.HAPPY, Mood.EXCITED, Mood.GRATEFUL -> Weather.Sparkle
    Mood.ANXIOUS, Mood.FRUSTRATED -> Weather.Wind
    else -> Weather.Clear
}

/**
 * A calm, flat sky behind Today. Its colors follow the time of day, a small sun or moon travels
 * across it, and clouds drift. The weather follows the mood: gentle rain when sad or tired,
 * twinkles when happy, wind streaks when tense. It is deliberately quiet and sits at the top of
 * the page, never behind Blossom.
 */
@Composable
fun SkyScene(
    hour: Int,
    mood: Mood?,
    modifier: Modifier = Modifier,
    pull: () -> Float = { 0f }
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val clock = rememberInfiniteTransition(label = "sky").animateFloat(
        0f, 1f, infiniteRepeatable(tween(40_000, easing = LinearEasing), RepeatMode.Restart), label = "skyClock"
    )
    val weather = weatherFor(mood)
    val night = hour >= 20 || hour < 5

    // Sky color by time of day, pulled toward the page color so it stays soft in every theme.
    val sky = when {
        hour in 5..8 -> Color(0xFFF7C6B0)
        hour in 9..16 -> Color(0xFF9CCBFF)
        hour in 17..19 -> Color(0xFFC7A6F0)
        else -> Color(0xFF2A2F5A)
    }
    val strength = if (palette.isDark) 0.3f else 0.5f
    val back = remember(palette, sky) { lerp(palette.bg, sky, strength * 0.65f) }
    val front = remember(palette, sky) { lerp(palette.bg, sky, strength) }
    val cloud = remember(palette, mood) {
        val base = if (weather == Weather.Rain) Color(0xFF9AA6C0) else Color.White
        lerp(palette.bg, base, if (palette.isDark) 0.18f else 0.55f)
    }
    val star = if (palette.isDark) Color.White else palette.inkSoft

    Spacer(
        modifier.drawBehind {
            val t = if (motion) clock.value else 0f
            val w = size.width
            val h = size.height
            val lift = -pull() * h * 0.05f

            // Two soft layers with wavy lower edges.
            drawWave(back, w, h * 0.86f, h * 0.05f, 1.1f, t * TwoPi, lift)
            drawWave(front, w, h * 0.7f, h * 0.045f, 1.6f, -t * TwoPi + 1f, lift)

            // Sun or moon, small, travelling along the top of the sky.
            val day = ((hour - 5) / 16f).coerceIn(0f, 1f)
            val bx = w * (0.14f + 0.72f * (if (night) ((hour + 4) % 24) / 9f else day).coerceIn(0f, 1f))
            val by = h * 0.2f - sin(PI.toFloat() * day) * h * 0.06f + lift
            if (night) {
                drawCircle(Color(0xFFFFF3C4), w * 0.035f, Offset(bx, by))
                drawCircle(front, w * 0.03f, Offset(bx + w * 0.014f, by - w * 0.008f))
            } else {
                drawCircle(Color(0xFFFFE08A), w * 0.04f, Offset(bx, by))
            }

            // Clouds drift slowly from left to right and wrap.
            for (i in 0 until 3) {
                val x = ((t * w * (0.6f + 0.1f * i) + i * w * 0.38f) % (w * 1.4f)) - w * 0.2f
                drawCloud(cloud, Offset(x, h * (0.3f + 0.12f * i) + lift), w * (0.16f - 0.015f * i))
            }

            // Weather and stars.
            when (weather) {
                Weather.Rain -> for (i in 0 until 16) {
                    val f = (t * 6f + i * 0.0625f) % 1f
                    val x = w * (((i * 53) % 100) / 100f)
                    val y = h * 0.25f + f * h * 0.55f
                    drawLine(
                        Color(0xFF8EC5FF).copy(alpha = 0.55f * (1f - f)), Offset(x, y), Offset(x - w * 0.01f, y + h * 0.05f),
                        strokeWidth = w * 0.006f, cap = StrokeCap.Round
                    )
                }

                Weather.Sparkle -> for (i in 0 until 9) {
                    val f = (t * 5f + i * 0.11f) % 1f
                    val x = w * (0.08f + 0.84f * (((i * 37) % 100) / 100f))
                    val y = h * (0.12f + 0.5f * (((i * 61) % 100) / 100f)) + lift
                    drawSpark(Color(0xFFFFE27A).copy(alpha = sin(f * PI.toFloat()) * 0.9f), Offset(x, y), w * (0.012f + 0.006f * (i % 3)))
                }

                Weather.Wind -> for (i in 0 until 5) {
                    val f = (t * 4f + i * 0.2f) % 1f
                    val y = h * (0.26f + 0.1f * i) + lift
                    val x = -w * 0.2f + f * w * 1.4f
                    val streak = Path().apply {
                        moveTo(x, y)
                        quadraticBezierTo(x + w * 0.06f, y - h * 0.02f, x + w * 0.12f, y)
                    }
                    drawPath(streak, palette.inkSoft.copy(alpha = 0.3f * sin(f * PI.toFloat())), style = Stroke(w * 0.005f, cap = StrokeCap.Round))
                }

                Weather.Clear -> if (night) for (i in 0 until 10) {
                    val x = w * (0.06f + 0.88f * (((i * 41) % 100) / 100f))
                    val y = h * (0.08f + 0.5f * (((i * 29) % 100) / 100f)) + lift
                    val twinkle = 0.45f + 0.5f * sin(t * TwoPi * 3f + i)
                    drawCircle(star.copy(alpha = twinkle), w * 0.004f, Offset(x, y))
                }
            }
        }
    )
}

private fun DrawScope.drawWave(color: Color, w: Float, base: Float, amp: Float, freq: Float, phase: Float, lift: Float) {
    val path = Path().apply {
        moveTo(0f, 0f)
        lineTo(0f, base + lift)
        val steps = 24
        for (s in 0..steps) {
            val x = w * s / steps
            lineTo(x, base + lift + amp * sin(x / w * TwoPi * freq + phase))
        }
        lineTo(w, 0f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawCloud(color: Color, at: Offset, size: Float) {
    drawRoundRect(color, Offset(at.x, at.y), Size(size, size * 0.34f), CornerRadius(size * 0.17f))
    drawCircle(color, size * 0.2f, Offset(at.x + size * 0.32f, at.y + size * 0.04f))
    drawCircle(color, size * 0.15f, Offset(at.x + size * 0.58f, at.y + size * 0.08f))
}

private fun DrawScope.drawSpark(color: Color, c: Offset, s: Float) {
    val star = Path().apply {
        moveTo(c.x, c.y - s)
        quadraticBezierTo(c.x, c.y, c.x + s, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y + s)
        quadraticBezierTo(c.x, c.y, c.x - s, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y - s)
        close()
    }
    drawPath(star, color)
}

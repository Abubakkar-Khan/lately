package com.lately.app.ui.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import com.lately.app.domain.FaceExpression
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.FaceKind
import com.lately.app.ui.theme.LocalFlowerLook
import com.lately.app.ui.theme.CheekPink
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FaceStyle
import com.lately.app.ui.theme.LeafGreen
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val NoseColor = Color(0xFFE8788F)

/** A [FaceExpression] whose parts glide toward a target. Read [current] only while drawing. */
@Stable
class AnimatedExpression(
    private val open: State<Float>,
    private val curve: State<Float>,
    private val grin: State<Float>,
    private val cheeks: State<Float>,
    private val brow: State<Float>,
    private val happy: State<Float>,
    private val ears: State<Float>,
    private val sparkle: State<Float>
) {
    fun current() = FaceExpression(open.value, curve.value, grin.value, cheeks.value, brow.value, happy.value, ears.value, sparkle.value)
}

@Composable
fun rememberAnimatedExpression(target: FaceExpression): AnimatedExpression {
    val motion = rememberMotionEnabled()
    fun <T> spec(): FiniteAnimationSpec<T> = if (motion) Motion.soft() else snap()
    return AnimatedExpression(
        animateFloatAsState(target.open, spec(), label = "open"),
        animateFloatAsState(target.curve, spec(), label = "curve"),
        animateFloatAsState(target.grin, spec(), label = "grin"),
        animateFloatAsState(target.cheeks, spec(), label = "cheeks"),
        animateFloatAsState(target.brow, spec(), label = "brow"),
        animateFloatAsState(target.happyEyes, spec(), label = "happy"),
        animateFloatAsState(target.ears, spec(), label = "ears"),
        animateFloatAsState(target.sparkle, spec(), label = "sparkle")
    )
}

/** A face with no disc behind it, for badges that supply their own background. */
@Composable
fun MoodFace(
    expression: FaceExpression,
    modifier: Modifier = Modifier,
    ink: Color = FaceInk,
    style: FaceStyle = FaceStyle.CLASSIC,
    kind: FaceKind = LocalFlowerLook.current.kind
) {
    Canvas(modifier) {
        drawFaceFeatures(center, size.minDimension / 2f, expression, style, kind, ink, 0f, Offset.Zero)
    }
}

/**
 * Eyes, brows, cheeks and a mouth around [c], all flat shapes. A cat also gets a tiny nose and a
 * small "w" mouth; a flower gets a plain smile. [blinkT] runs 0..1 and the eyes squash shut near
 * its end; [gaze] nudges the eyes toward where it looks.
 */
fun DrawScope.drawFaceFeatures(
    c: Offset,
    r: Float,
    e: FaceExpression,
    style: FaceStyle,
    kind: FaceKind,
    ink: Color,
    blinkT: Float,
    gaze: Offset,
    time: Float = 0f
) {
    val blink = if (blinkT > 0.92f) 1f - sin((blinkT - 0.92f) / 0.08f * PI.toFloat()) * 0.95f else 1f
    val eyeY = c.y - r * 0.04f
    val closed = ((0.3f - e.open) / 0.2f).coerceIn(0f, 1f)
    val happy = e.happyEyes.coerceIn(0f, 1f)
    val normalAlpha = (1f - closed) * (1f - happy)

    for (side in listOf(-1f, 1f)) {
        val ex = c.x + side * r * 0.38f + gaze.x
        val ey = eyeY + gaze.y

        if (normalAlpha > 0.01f) {
            val a = normalAlpha
            when (style) {
                FaceStyle.CLASSIC -> {
                    // Excited eyes grow a little so the glints have room.
                    val rx = r * (0.12f + 0.035f * e.sparkle)
                    val ry = r * (0.165f + 0.045f * e.sparkle) * e.open.coerceAtLeast(0.15f) * blink
                    drawOval(ink.copy(alpha = a), Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
                    if (e.open > 0.45f && e.sparkle < 0.3f) {
                        drawCircle(Color.White.copy(alpha = a), r * 0.05f, Offset(ex - rx * 0.3f, ey - ry * 0.4f))
                    }
                }

                FaceStyle.SPARKLE -> {
                    // Big shiny eyes: the cutest setting.
                    val rx = r * 0.155f
                    val ry = r * 0.2f * e.open.coerceAtLeast(0.15f) * blink
                    drawOval(ink.copy(alpha = a), Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
                    if (e.open > 0.4f) {
                        drawCircle(Color.White.copy(alpha = a), r * 0.065f, Offset(ex - rx * 0.28f, ey - ry * 0.42f))
                        drawCircle(Color.White.copy(alpha = a * 0.9f), r * 0.03f, Offset(ex + rx * 0.35f, ey + ry * 0.38f))
                    }
                }

                FaceStyle.DOTS -> {
                    val dot = r * 0.095f * (0.55f + 0.45f * e.open.coerceAtMost(1f)) * (0.25f + 0.75f * blink)
                    drawCircle(ink.copy(alpha = a), dot, Offset(ex, ey))
                }

                FaceStyle.CHILL -> {
                    val rx = r * 0.14f
                    val ry = r * 0.16f * e.open.coerceIn(0.2f, 1.1f) * blink
                    drawArc(ink.copy(alpha = a), 0f, 180f, true, Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
                    drawLine(
                        ink.copy(alpha = a), Offset(ex - rx * 1.15f, ey), Offset(ex + rx * 1.15f, ey),
                        strokeWidth = r * 0.05f, cap = StrokeCap.Round
                    )
                }
            }
        }
        if (e.sparkle > 0.01f && normalAlpha > 0.01f) {
            // Two small twinkles inside a big dark eye: a four-point star up-left that gently pulses,
            // and a round glint down-right. Small on purpose, so the eye still reads as an eye.
            val pulse = 0.85f + 0.15f * sin(time * 8f + side)
            val rx = r * (0.12f + 0.035f * e.sparkle)
            val ry = r * (0.165f + 0.045f * e.sparkle) * e.open.coerceAtLeast(0.15f)
            val s = (minOf(rx, ry) * 0.62f) * e.sparkle * pulse
            drawPath(starPath(ex - rx * 0.28f, ey - ry * 0.32f, s), Color.White.copy(alpha = normalAlpha))
            drawCircle(Color.White.copy(alpha = normalAlpha * 0.9f), minOf(rx, ry) * 0.2f * e.sparkle, Offset(ex + rx * 0.38f, ey + ry * 0.42f))
        }
        if (closed > 0.01f && happy < 0.5f) {
            val lid = Path().apply {
                moveTo(ex - r * 0.13f, ey)
                quadraticBezierTo(ex, ey + r * 0.1f, ex + r * 0.13f, ey)
            }
            drawPath(lid, ink.copy(alpha = closed), style = Stroke(r * 0.07f, cap = StrokeCap.Round))
        }
        if (happy > 0.01f) {
            val arc = Path().apply {
                moveTo(ex - r * 0.13f, ey + r * 0.04f)
                quadraticBezierTo(ex, ey - r * 0.17f, ex + r * 0.13f, ey + r * 0.04f)
            }
            drawPath(arc, ink.copy(alpha = happy), style = Stroke(r * 0.08f, cap = StrokeCap.Round))
        }

        if (abs(e.brow) > 0.05f) {
            val browY = ey - r * 0.29f
            val inner = Offset(ex - side * r * 0.15f, browY - e.brow * r * 0.1f)
            val outer = Offset(ex + side * r * 0.15f, browY)
            drawLine(
                ink.copy(alpha = (abs(e.brow) * 1.4f).coerceAtMost(1f)), inner, outer,
                strokeWidth = r * 0.065f, cap = StrokeCap.Round
            )
        }

        drawOval(
            CheekPink.copy(alpha = 0.6f * e.cheeks.coerceIn(0f, 1f)),
            Offset(c.x + side * r * 0.64f - r * 0.14f, c.y + r * 0.13f),
            Size(r * 0.28f, r * 0.16f)
        )
    }

    val curve = e.curve.coerceIn(-1f, 1f)
    val grin = e.grin.coerceIn(0f, 1f)

    if (kind == FaceKind.MOCHI) {
        // Three soft whiskers on each cheek.
        for (side in listOf(-1f, 1f)) {
            for (k in -1..1) {
                val y0 = c.y + r * (0.2f + 0.07f * k)
                drawLine(
                    ink.copy(alpha = 0.45f),
                    Offset(c.x + side * r * 0.62f, y0),
                    Offset(c.x + side * r * 0.98f, y0 + k * r * 0.07f),
                    strokeWidth = r * 0.03f, cap = StrokeCap.Round
                )
            }
        }
    }
    if (kind != FaceKind.FLOWER) {
        // A tiny nose and a small "w" mouth: simple, and easy to read at any size.
        val noseY = c.y + r * 0.13f
        drawOval(NoseColor, Offset(c.x - r * 0.05f, noseY - r * 0.03f), Size(r * 0.1f, r * 0.07f))
        val mc = Offset(c.x, noseY + r * 0.1f)
        val mw = r * (0.11f + 0.05f * curve.coerceAtLeast(0f))
        val endLift = -curve * r * 0.05f
        val dip = r * (0.05f + 0.04f * curve.coerceAtLeast(0f))
        if (grin > 0.02f) {
            val open = Path().apply {
                moveTo(c.x - mw * 0.9f, mc.y + endLift * 0.5f)
                quadraticBezierTo(c.x, mc.y + r * (0.22f * grin + 0.08f), c.x + mw * 0.9f, mc.y + endLift * 0.5f)
                close()
            }
            drawPath(open, ink)
            if (grin > 0.4f) {
                clipPath(open) { drawCircle(CheekPink, mw * 0.5f, Offset(c.x, mc.y + r * (0.22f * grin + 0.08f))) }
            }
        }
        val mouth = Path().apply {
            moveTo(c.x, noseY + r * 0.045f)
            lineTo(mc.x, mc.y)
            moveTo(mc.x, mc.y)
            quadraticBezierTo(c.x - mw * 0.5f, mc.y + dip, c.x - mw, mc.y + endLift)
            moveTo(mc.x, mc.y)
            quadraticBezierTo(c.x + mw * 0.5f, mc.y + dip, c.x + mw, mc.y + endLift)
        }
        drawPath(mouth, ink, style = Stroke(r * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else {
        // A plain flower face: just a smile (or a soft downturn when the mood asks for it).
        val mw = r * (0.2f + 0.08f * curve.coerceAtLeast(0f))
        val my = c.y + r * 0.2f
        val depth = curve * r * 0.28f
        val mouth = Path().apply {
            moveTo(c.x - mw, my)
            quadraticBezierTo(c.x, my + depth * 2f, c.x + mw, my)
            if (grin > 0.02f) {
                quadraticBezierTo(c.x, my + depth * 2f * (1f - grin), c.x - mw, my)
                close()
            }
        }
        if (grin > 0.02f) {
            drawPath(mouth, ink)
            if (grin > 0.35f) clipPath(mouth) { drawCircle(CheekPink, mw * 0.55f, Offset(c.x, my + depth * 1.3f)) }
        }
        drawPath(mouth, ink, style = Stroke(r * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/**
 * Two small round ears. [perk] runs -1 (flat to the sides) to 1 (alert); [twitchL] and
 * [twitchR] are degrees.
 */
fun DrawScope.drawEars(c: Offset, r: Float, color: Color, inner: Color, perk: Float, twitchL: Float, twitchR: Float) {
    val p = perk.coerceIn(-1f, 1f)
    val length = r * (0.4f + 0.06f * p)
    val splay = 16f + (1f - p) * 22f
    for (side in listOf(-1f, 1f)) {
        val base = Offset(c.x + side * r * 0.6f, c.y - r * 0.7f)
        val twitch = if (side < 0) twitchL else twitchR
        val ear = Path().apply {
            moveTo(-r * 0.3f, r * 0.12f)
            cubicTo(-r * 0.3f, -length * 0.55f, -r * 0.12f, -length, 0f, -length)
            cubicTo(r * 0.12f, -length, r * 0.3f, -length * 0.55f, r * 0.3f, r * 0.12f)
            close()
        }
        withTransform({
            translate(base.x, base.y)
            rotate(side * splay + twitch * side, Offset.Zero)
        }) {
            drawPath(ear, color)
            withTransform({ scale(0.52f, 0.56f, Offset(0f, r * 0.1f)) }) { drawPath(ear, inner) }
        }
    }
}

/**
 * Mochi's long, floppy ears. [perk] -1 droops them out to the sides, 1 stands them up.
 * They sway a little with [sway] so they feel soft.
 */
fun DrawScope.drawBunnyEars(c: Offset, r: Float, color: Color, inner: Color, perk: Float, sway: Float) {
    val p = perk.coerceIn(-1f, 1f)
    val length = r * (0.95f + 0.1f * p)
    for (side in listOf(-1f, 1f)) {
        val base = Offset(c.x + side * r * 0.42f, c.y - r * 0.72f)
        val tilt = side * (14f + (1f - p) * 30f) + sway * side
        val ear = Path().apply {
            moveTo(-r * 0.2f, r * 0.15f)
            cubicTo(-r * 0.27f, -length * 0.5f, -r * 0.16f, -length, 0f, -length)
            cubicTo(r * 0.16f, -length, r * 0.27f, -length * 0.5f, r * 0.2f, r * 0.15f)
            close()
        }
        withTransform({
            translate(base.x, base.y)
            rotate(tilt, Offset.Zero)
        }) {
            drawPath(ear, color)
            withTransform({ scale(0.5f, 0.78f, Offset(0f, r * 0.05f)) }) { drawPath(ear, inner) }
        }
    }
}

internal fun starPath(cx: Float, cy: Float, s: Float) = Path().apply {
    moveTo(cx, cy - s)
    quadraticBezierTo(cx, cy, cx + s, cy)
    quadraticBezierTo(cx, cy, cx, cy + s)
    quadraticBezierTo(cx, cy, cx - s, cy)
    quadraticBezierTo(cx, cy, cx, cy - s)
    close()
}

/** Flat accessories drawn on top of the face disc of radius [r] centered at [c]. */
fun DrawScope.drawAccessory(accessory: Accessory, c: Offset, r: Float) {
    val eyeY = c.y - r * 0.04f
    when (accessory) {
        Accessory.NONE -> Unit

        Accessory.SPROUT -> {
            val base = Offset(c.x, c.y - r * 0.96f)
            val stem = Path().apply {
                moveTo(base.x, base.y + r * 0.05f)
                quadraticBezierTo(base.x - r * 0.04f, base.y - r * 0.2f, base.x, base.y - r * 0.38f)
            }
            drawPath(stem, LeafGreen, style = Stroke(r * 0.08f, cap = StrokeCap.Round))
            for (side in listOf(-1f, 1f)) {
                val leaf = Path().apply {
                    moveTo(base.x, base.y - r * 0.34f)
                    quadraticBezierTo(base.x + side * r * 0.42f, base.y - r * 0.62f, base.x + side * r * 0.4f, base.y - r * 0.2f)
                    quadraticBezierTo(base.x + side * r * 0.12f, base.y - r * 0.16f, base.x, base.y - r * 0.34f)
                    close()
                }
                drawPath(leaf, LeafGreen)
            }
        }

        Accessory.BOW -> {
            val k = Offset(c.x - r * 0.6f, c.y - r * 0.8f)
            val bow = Color(0xFFFF6F9C)
            for (side in listOf(-1f, 1f)) {
                val wing = Path().apply {
                    moveTo(k.x, k.y)
                    lineTo(k.x + side * r * 0.4f, k.y - r * 0.2f)
                    quadraticBezierTo(k.x + side * r * 0.5f, k.y, k.x + side * r * 0.4f, k.y + r * 0.2f)
                    close()
                }
                drawPath(wing, bow)
            }
            drawCircle(Color(0xFFE0507F), r * 0.1f, k)
        }

        Accessory.CROWN -> {
            val y = c.y - r * 0.9f
            val w = r * 0.34f
            val gold = Color(0xFFFFC94D)
            val crown = Path().apply {
                moveTo(c.x - w, y)
                lineTo(c.x - w, y - r * 0.3f)
                lineTo(c.x - w * 0.5f, y - r * 0.14f)
                lineTo(c.x, y - r * 0.34f)
                lineTo(c.x + w * 0.5f, y - r * 0.14f)
                lineTo(c.x + w, y - r * 0.3f)
                lineTo(c.x + w, y)
                close()
            }
            drawPath(crown, gold, style = androidx.compose.ui.graphics.drawscope.Fill)
            drawPath(crown, gold, style = Stroke(r * 0.05f, join = StrokeJoin.Round))
            for (dx in listOf(-w, 0f, w)) {
                drawCircle(Color(0xFFFF6F9C), r * 0.04f, Offset(c.x + dx, y - r * (if (dx == 0f) 0.34f else 0.3f)))
            }
        }

        Accessory.GLASSES -> {
            val rim = Color(0xFF3A2F45)
            for (side in listOf(-1f, 1f)) {
                drawCircle(rim, r * 0.22f, Offset(c.x + side * r * 0.38f, eyeY), style = Stroke(r * 0.05f))
                drawLine(rim, Offset(c.x + side * r * 0.6f, eyeY), Offset(c.x + side * r * 0.86f, eyeY - r * 0.04f), strokeWidth = r * 0.045f, cap = StrokeCap.Round)
            }
            drawLine(rim, Offset(c.x - r * 0.16f, eyeY), Offset(c.x + r * 0.16f, eyeY), strokeWidth = r * 0.045f, cap = StrokeCap.Round)
        }

        Accessory.SHADES -> {
            val lensW = r * 0.5f
            val lensH = r * 0.34f
            val glass = Color(0xFF1E1A24)
            for (side in listOf(-1f, 1f)) {
                drawRoundRect(
                    glass,
                    Offset(c.x + side * r * 0.38f - lensW / 2f, eyeY - lensH / 2f),
                    Size(lensW, lensH), CornerRadius(lensH * 0.45f)
                )
                drawLine(
                    Color.White.copy(alpha = 0.35f),
                    Offset(c.x + side * r * 0.38f - lensW * 0.25f, eyeY - lensH * 0.2f),
                    Offset(c.x + side * r * 0.38f - lensW * 0.05f, eyeY - lensH * 0.2f),
                    strokeWidth = r * 0.04f, cap = StrokeCap.Round
                )
            }
            drawLine(glass, Offset(c.x - r * 0.12f, eyeY), Offset(c.x + r * 0.12f, eyeY), strokeWidth = r * 0.06f)
        }

        Accessory.HALO -> {
            drawOval(Color(0xFFFFE27A), Offset(c.x - r * 0.45f, c.y - r * 1.2f), Size(r * 0.9f, r * 0.24f), style = Stroke(r * 0.07f))
        }

        Accessory.HEADPHONES -> {
            val band = Color(0xFF3A2F45)
            drawArc(band, 180f, 180f, false, Offset(c.x - r * 1.02f, c.y - r * 1.05f), Size(r * 2.04f, r * 2.1f), style = Stroke(r * 0.09f, cap = StrokeCap.Round))
            for (side in listOf(-1f, 1f)) {
                drawRoundRect(
                    Color(0xFFFF6F9C),
                    Offset(c.x + side * r * 1.02f - r * 0.12f, c.y - r * 0.28f), Size(r * 0.24f, r * 0.56f), CornerRadius(r * 0.1f)
                )
            }
        }

        Accessory.WIZARD -> {
            val hat = Color(0xFF5B3FD1)
            val cone = Path().apply {
                moveTo(c.x - r * 0.55f, c.y - r * 0.78f)
                quadraticBezierTo(c.x - r * 0.2f, c.y - r * 1.3f, c.x + r * 0.18f, c.y - r * 1.75f)
                quadraticBezierTo(c.x + r * 0.3f, c.y - r * 1.2f, c.x + r * 0.55f, c.y - r * 0.78f)
                close()
            }
            drawPath(cone, hat)
            drawRoundRect(hat, Offset(c.x - r * 0.8f, c.y - r * 0.86f), Size(r * 1.6f, r * 0.14f), CornerRadius(r * 0.07f))
            drawPath(starPath(c.x - r * 0.05f, c.y - r * 1.15f, r * 0.1f), Color(0xFFFFE27A))
        }

        Accessory.PARTY -> {
            val cone = Path().apply {
                moveTo(c.x - r * 0.32f, c.y - r * 0.84f)
                lineTo(c.x, c.y - r * 1.55f)
                lineTo(c.x + r * 0.32f, c.y - r * 0.84f)
                close()
            }
            drawPath(cone, Color(0xFFFF6F9C))
            drawLine(Color(0xFFFFE27A), Offset(c.x - r * 0.2f, c.y - r * 1.1f), Offset(c.x + r * 0.2f, c.y - r * 1.0f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
            drawCircle(Color(0xFFFFE27A), r * 0.08f, Offset(c.x, c.y - r * 1.55f))
        }

        Accessory.SPARKLES -> {
            val star = Color(0xFFFFE27A)
            drawPath(starPath(c.x + r * 0.95f, c.y - r * 0.8f, r * 0.17f), star)
            drawPath(starPath(c.x + r * 1.15f, c.y - r * 0.4f, r * 0.1f), star)
            drawPath(starPath(c.x - r * 1.0f, c.y - r * 0.62f, r * 0.12f), star)
        }
    }
}
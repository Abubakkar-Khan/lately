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
    private val ears: State<Float>
) {
    fun current() = FaceExpression(open.value, curve.value, grin.value, cheeks.value, brow.value, happy.value, ears.value)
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
        animateFloatAsState(target.ears, spec(), label = "ears")
    )
}

/** A face with no disc behind it, for badges that supply their own background. */
@Composable
fun MoodFace(expression: FaceExpression, modifier: Modifier = Modifier, ink: Color = FaceInk, style: FaceStyle = FaceStyle.CLASSIC) {
    Canvas(modifier) {
        drawFaceFeatures(center, size.minDimension / 2f, expression, style, ink, 0f, Offset.Zero)
    }
}

/**
 * Eyes, brows, cheeks, nose and a little cat mouth around [c], all flat shapes. [blinkT] runs
 * 0..1 and the eyes squash shut near its end; [gaze] nudges the eyes toward where it looks.
 */
fun DrawScope.drawFaceFeatures(
    c: Offset,
    r: Float,
    e: FaceExpression,
    style: FaceStyle,
    ink: Color,
    blinkT: Float,
    gaze: Offset
) {
    val blink = if (blinkT > 0.92f) 1f - sin((blinkT - 0.92f) / 0.08f * PI.toFloat()) * 0.95f else 1f
    val eyeY = c.y - r * 0.12f
    val closed = ((0.3f - e.open) / 0.2f).coerceIn(0f, 1f)
    val happy = e.happyEyes.coerceIn(0f, 1f)
    val normalAlpha = (1f - closed) * (1f - happy)

    for (side in listOf(-1f, 1f)) {
        val ex = c.x + side * r * 0.4f + gaze.x
        val ey = eyeY + gaze.y

        if (normalAlpha > 0.01f) {
            val a = normalAlpha
            when (style) {
                FaceStyle.CLASSIC -> {
                    val rx = r * 0.115f
                    val ry = r * 0.16f * e.open.coerceAtLeast(0.15f) * blink
                    drawOval(ink.copy(alpha = a), Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
                    if (e.open > 0.45f) {
                        drawCircle(Color.White.copy(alpha = a), r * 0.045f, Offset(ex - rx * 0.32f, ey - ry * 0.42f))
                    }
                }

                FaceStyle.DOTS -> {
                    val dot = r * 0.09f * (0.55f + 0.45f * e.open.coerceAtMost(1f)) * (0.25f + 0.75f * blink)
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
            val browY = ey - r * 0.28f
            val inner = Offset(ex - side * r * 0.15f, browY - e.brow * r * 0.1f)
            val outer = Offset(ex + side * r * 0.15f, browY)
            drawLine(
                ink.copy(alpha = (abs(e.brow) * 1.4f).coerceAtMost(1f)), inner, outer,
                strokeWidth = r * 0.065f, cap = StrokeCap.Round
            )
        }

        drawOval(
            CheekPink.copy(alpha = 0.55f * e.cheeks.coerceIn(0f, 1f)),
            Offset(c.x + side * r * 0.66f - r * 0.15f, c.y + r * 0.1f),
            Size(r * 0.3f, r * 0.18f)
        )
    }

    // Nose: a small rounded triangle between the eyes.
    val noseY = c.y + r * 0.06f
    val nose = Path().apply {
        moveTo(c.x - r * 0.1f, noseY)
        quadraticBezierTo(c.x, noseY - r * 0.04f, c.x + r * 0.1f, noseY)
        quadraticBezierTo(c.x + r * 0.06f, noseY + r * 0.09f, c.x, noseY + r * 0.11f)
        quadraticBezierTo(c.x - r * 0.06f, noseY + r * 0.09f, c.x - r * 0.1f, noseY)
        close()
    }
    drawPath(nose, NoseColor)

    // Cat mouth: a short line down from the nose, then a curve each way. A smile lifts the
    // outer ends; a downturn drops them. A grin opens the mouth.
    val curve = e.curve.coerceIn(-1f, 1f)
    val grin = e.grin.coerceIn(0f, 1f)
    val mc = Offset(c.x, noseY + r * 0.2f)
    val mw = r * (0.2f + 0.1f * curve.coerceAtLeast(0f))
    val endLift = -curve * r * 0.09f
    val dip = r * (0.09f + 0.07f * curve.coerceAtLeast(0f))
    if (grin > 0.02f) {
        val open = Path().apply {
            moveTo(c.x - mw * 0.9f, mc.y + endLift * 0.4f)
            quadraticBezierTo(c.x, mc.y + dip * 3.2f * grin + dip, c.x + mw * 0.9f, mc.y + endLift * 0.4f)
            quadraticBezierTo(c.x, mc.y - dip * 0.2f, c.x - mw * 0.9f, mc.y + endLift * 0.4f)
            close()
        }
        drawPath(open, ink)
        if (grin > 0.35f) {
            clipPath(open) { drawCircle(CheekPink, mw * 0.5f, Offset(c.x, mc.y + dip * 3.4f * grin + dip)) }
        }
    }
    val mouth = Path().apply {
        moveTo(c.x, noseY + r * 0.11f)
        lineTo(mc.x, mc.y)
        moveTo(mc.x, mc.y)
        quadraticBezierTo(c.x - mw * 0.5f, mc.y + dip, c.x - mw, mc.y + endLift)
        moveTo(mc.x, mc.y)
        quadraticBezierTo(c.x + mw * 0.5f, mc.y + dip, c.x + mw, mc.y + endLift)
    }
    drawPath(mouth, ink, style = Stroke(r * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Two pointed ears. [perk] runs -1 (flat back) to 1 (alert); [twitchL] and [twitchR] are degrees. */
fun DrawScope.drawEars(c: Offset, r: Float, color: Color, inner: Color, perk: Float, twitchL: Float, twitchR: Float) {
    val length = r * (0.58f + 0.14f * perk.coerceIn(-1f, 1f))
    val splay = 14f + (1f - perk.coerceIn(-1f, 1f)) * 20f
    for (side in listOf(-1f, 1f)) {
        val base = Offset(c.x + side * r * 0.66f, c.y - r * 0.68f)
        val twitch = if (side < 0) twitchL else twitchR
        val ear = Path().apply {
            moveTo(-r * 0.36f, r * 0.12f)
            quadraticBezierTo(-r * 0.34f, -length * 0.75f, 0f, -length)
            quadraticBezierTo(r * 0.34f, -length * 0.75f, r * 0.36f, r * 0.12f)
            close()
        }
        withTransform({
            translate(base.x, base.y)
            rotate(side * splay + twitch * side, Offset.Zero)
        }) {
            drawPath(ear, color)
            withTransform({ scale(0.5f, 0.55f, Offset(0f, r * 0.1f)) }) { drawPath(ear, inner) }
        }
    }
}

/** Three whiskers each side. [wiggle] is a small angle in degrees. */
fun DrawScope.drawWhiskers(c: Offset, r: Float, ink: Color, wiggle: Float) {
    for (side in listOf(-1f, 1f)) {
        for (k in 0..2) {
            val start = Offset(c.x + side * r * 0.72f, c.y + r * (0.12f + k * 0.1f))
            val spread = (k - 1) * 14f + wiggle * (1f + k * 0.4f)
            withTransform({ rotate(side * spread, start) }) {
                drawLine(
                    ink.copy(alpha = 0.55f), start, Offset(start.x + side * r * 0.48f, start.y),
                    strokeWidth = r * 0.032f, cap = StrokeCap.Round
                )
            }
        }
    }
}

/** Flat accessories drawn on top of the face disc of radius [r] centered at [c]. */
fun DrawScope.drawAccessory(accessory: Accessory, c: Offset, r: Float) {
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
            val k = Offset(c.x - r * 0.66f, c.y - r * 0.78f)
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

        Accessory.SHADES -> {
            val y = c.y - r * 0.12f
            val lensW = r * 0.52f
            val lensH = r * 0.34f
            val glass = Color(0xFF1E1A24)
            for (side in listOf(-1f, 1f)) {
                drawRoundRect(
                    glass,
                    Offset(c.x + side * r * 0.4f - lensW / 2f, y - lensH / 2f),
                    Size(lensW, lensH), CornerRadius(lensH * 0.45f)
                )
                drawLine(
                    Color.White.copy(alpha = 0.35f),
                    Offset(c.x + side * r * 0.4f - lensW * 0.25f, y - lensH * 0.2f),
                    Offset(c.x + side * r * 0.4f - lensW * 0.05f, y - lensH * 0.2f),
                    strokeWidth = r * 0.04f, cap = StrokeCap.Round
                )
            }
            drawLine(glass, Offset(c.x - r * 0.12f, y), Offset(c.x + r * 0.12f, y), strokeWidth = r * 0.06f)
        }
    }
}

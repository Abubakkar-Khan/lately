package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.domain.Insights
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FaceYellow
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val TwoPi = (2 * PI).toFloat()

/**
 * The companion. One fixed-size petal per life area. A petal never grows or shrinks:
 * how much time you gave an area shows as nested contour lines and a deeper fill.
 */
@Composable
fun LatelyFlower(
    petals: List<PetalData>,
    faceAverage: Float?,
    modifier: Modifier = Modifier,
    bloomKey: Any? = Unit,
    selectedAreaId: String? = null,
    onPetalClick: ((String) -> Unit)? = null
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()

    val bloom = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(bloomKey, motion) {
        if (motion) {
            bloom.snapTo(0f)
            bloom.animateTo(1f, tween(Motion.Bloom, easing = LinearEasing))
        } else {
            bloom.snapTo(1f)
        }
    }

    val idle = rememberInfiniteTransition(label = "flowerIdle")
    val phase = idle.animateFloat(
        0f, TwoPi,
        infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
        label = "sway"
    )
    val blinkClock = idle.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "blink"
    )
    val smile = animateFloatAsState(
        targetValue = Insights.faceCurve(faceAverage),
        animationSpec = Motion.soft(),
        label = "smile"
    )

    val description = buildString {
        append("Your flower. ")
        petals.forEach {
            append(it.area.name).append(": ")
            append(if (it.score > 0) "${it.score} of 5. " else "not rated. ")
        }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = description }
            .pointerInput(petals, onPetalClick) {
                if (onPetalClick != null) {
                    detectTapGestures { offset ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val d = offset - c
                        val radius = minOf(size.width, size.height) / 2f
                        val dist = d.getDistance()
                        if (petals.isNotEmpty() && dist > radius * 0.2f && dist <= radius) {
                            val angle = Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 90.0
                            val step = 360.0 / petals.size
                            val index = ((((angle % 360.0) + 360.0) % 360.0 + step / 2) / step).toInt() % petals.size
                            onPetalClick(petals[index].area.id)
                        }
                    }
                }
            }
    ) {
        val r = size.minDimension / 2f * 0.98f
        val c = Offset(size.width / 2f, size.height / 2f)
        val n = petals.size
        val bloomValue = bloom.value
        val p = if (motion) phase.value else 0f

        val rIn = r * 0.17f
        val rOut = r * 0.97f
        val len = rOut - rIn
        val halfW = min(r * 0.42f, r * 0.6f * sin(PI / max(n, 3)).toFloat() * 0.95f)

        petals.forEachIndexed { i, petal ->
            val angleDeg = 360f * i / max(n, 1)
            val sway = if (motion) 2.4f * sin(p + i * 0.9f) else 0f
            val widthJitter = 1f + 0.07f * sin(i * 2.1f + 0.5f)
            val tipDx = r * 0.035f * sin(i * 2.3f + 1f)
            val t = (bloomValue * 1.6f - i.toFloat() / max(n, 1) * 0.6f).coerceIn(0f, 1f)
            val s = overshoot(t)
            val path = petalPath(rIn, len, halfW * widthJitter, tipDx)
            val selected = petal.area.id == selectedAreaId
            val color = petal.color

            translate(c.x, c.y) {
                rotate(angleDeg + sway, pivot = Offset.Zero) {
                    scale(s, pivot = Offset.Zero) {
                        drawPetal(path, color, petal.score, selected, palette.ink, rIn)
                    }
                }
            }
        }

        // Center face
        val rc = r * 0.25f * (1f + if (motion) 0.03f * sin(p * 2f) else 0f) *
            overshoot((bloomValue * 1.2f).coerceIn(0f, 1f))
        translate(c.x - rc, c.y - rc) {
            drawPath(blobPath(rc * 2, rc * 2, 11, 0.07f, if (motion) p else 0f), FaceYellow)
        }
        drawFace(c, rc, smile.value, if (motion) blinkClock.value else 0f)
    }
}

private fun petalPath(rIn: Float, len: Float, halfW: Float, tipDx: Float): Path = Path().apply {
    moveTo(0f, -rIn)
    cubicTo(halfW * 1.35f, -rIn - len * 0.18f, halfW * 1.1f + tipDx, -rIn - len * 0.86f, tipDx, -rIn - len)
    cubicTo(-halfW * 1.1f + tipDx, -rIn - len * 0.86f, -halfW * 1.35f, -rIn - len * 0.18f, 0f, -rIn)
    close()
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPetal(
    path: Path,
    color: Color,
    score: Int,
    selected: Boolean,
    ink: Color,
    rIn: Float
) {
    val fillAlpha = if (score == 0) 0.08f else 0.14f + 0.13f * score
    drawPath(path, color.copy(alpha = fillAlpha))

    // Contour lines: one per point of score, nested toward the base.
    for (k in 1..score) {
        val f = k / 5f
        scale(f, pivot = Offset(0f, -rIn)) {
            drawPath(
                path,
                color.copy(alpha = 0.85f),
                style = Stroke(width = 1.5.dp.toPx() / f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }

    val outlineColor = when {
        selected -> ink
        score > 0 -> color
        else -> color.copy(alpha = 0.5f)
    }
    val width = (if (selected) 2.6f else 1.8f) * density
    drawPath(
        path,
        outlineColor,
        style = Stroke(
            width = width,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = if (score == 0) PathEffect.dashPathEffect(floatArrayOf(10f * density, 9f * density)) else null
        )
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFace(
    c: Offset,
    rc: Float,
    smile: Float,
    blinkT: Float
) {
    // Blink: eyes squash for a moment near the end of each cycle.
    val blink = if (blinkT > 0.93f) 1f - sin((blinkT - 0.93f) / 0.07f * PI.toFloat()) * 0.9f else 1f
    val rx = rc * 0.09f
    val ry = rc * 0.12f * blink
    for (side in listOf(-1f, 1f)) {
        val ex = c.x + side * rc * 0.36f
        val ey = c.y - rc * 0.1f
        drawOval(FaceInk, Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
        drawCircle(Color(0xFFF28BA8).copy(alpha = 0.45f), rc * 0.13f, Offset(c.x + side * rc * 0.62f, c.y + rc * 0.2f))
    }
    val mouth = Path().apply {
        moveTo(c.x - rc * 0.32f, c.y + rc * 0.2f)
        quadraticBezierTo(c.x, c.y + rc * 0.2f + smile * rc * 0.5f, c.x + rc * 0.32f, c.y + rc * 0.2f)
    }
    drawPath(mouth, FaceInk, style = Stroke(width = rc * 0.09f, cap = StrokeCap.Round))
}

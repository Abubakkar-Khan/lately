package com.lately.app.ui.checkin

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * One big petal. Drag up or down to fill it with liquid; on release it springs to the
 * nearest whole step and sloshes before it settles. Tapping a height jumps there.
 */
@Composable
fun PetalFillPicker(
    score: Int?,
    tone: AreaTone,
    label: String,
    valueText: String,
    onScore: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = rememberMotionEnabled()
    val scope = rememberCoroutineScope()
    val level = remember { Animatable((score ?: 0) / 5f) }
    val currentOnScore = rememberUpdatedState(onScore)

    LaunchedEffect(score) {
        val target = (score ?: 0) / 5f
        if (motion) level.animateTo(target, Motion.jelly()) else level.snapTo(target)
    }

    val wave = rememberInfiniteTransition(label = "liquid").animateFloat(
        0f, (2 * Math.PI).toFloat(),
        infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "wave"
    )

    fun levelAt(y: Float, height: Float): Float {
        val top = height * 0.04f
        val bottom = height * 0.96f
        return ((bottom - y) / (bottom - top)).coerceIn(0f, 1f)
    }

    fun commit(raw: Float) {
        val step = (raw * 5f).roundToInt().coerceIn(1, 5)
        currentOnScore.value(step)
        // Always settle, even when the step did not change.
        scope.launch { if (motion) level.animateTo(step / 5f, Motion.jelly()) else level.snapTo(step / 5f) }
    }

    Canvas(
        modifier
            .semantics {
                contentDescription = label
                stateDescription = valueText
                progressBarRangeInfo = ProgressBarRangeInfo((score ?: 0).toFloat(), 0f..5f, steps = 4)
                setProgress { v -> commit(v / 5f); true }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset -> commit(levelAt(offset.y, size.height.toFloat())) }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = { commit(level.value) },
                    onDragCancel = { commit(level.value) }
                ) { change, _ ->
                    change.consume()
                    val target = levelAt(change.position.y, size.height.toFloat())
                    scope.launch { level.snapTo(target) }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val lip = h * 0.025f
        val path = Path().apply {
            moveTo(w / 2f, h * 0.985f)
            cubicTo(w * 1.02f, h * 0.86f, w * 0.96f, h * 0.08f, w / 2f, h * 0.02f)
            cubicTo(w * 0.04f, h * 0.08f, -w * 0.02f, h * 0.86f, w / 2f, h * 0.985f)
            close()
        }
        translate(0f, lip) { drawPath(path, tone.shade) }
        drawPath(path, tone.empty)
        clipPath(path) {
            val v = level.value
            val top = h * 0.04f
            val bottom = h * 0.96f
            val surface = bottom - (bottom - top) * v
            // Sloshing: amplitude grows with how fast the level is moving, then calms.
            val amp = h * (0.012f + (kotlin.math.abs(level.velocity) * 0.02f).coerceAtMost(0.05f))
            val phase = if (motion) wave.value else 0f
            val liquid = Path().apply {
                moveTo(0f, h)
                for (s in 0..24) {
                    val x = w * s / 24f
                    lineTo(x, surface + amp * sin(phase + x / w * 6.3f))
                }
                lineTo(w, h)
                close()
            }
            if (v > 0.001f) {
                drawPath(liquid, tone.fill)
                val crest = Path().apply {
                    for (s in 0..24) {
                        val x = w * s / 24f
                        val y = surface + amp * sin(phase + x / w * 6.3f)
                        if (s == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(crest, tone.light, style = Stroke(h * 0.014f, cap = StrokeCap.Round))
                // A couple of rising bubbles.
                for (b in 0..2) {
                    val t = ((phase / (2 * Math.PI).toFloat()) + b / 3f) % 1f
                    val by = bottom - (bottom - surface) * t
                    if (by > surface + h * 0.03f) {
                        drawCircle(
                            tone.light.copy(alpha = 0.55f * (1f - t)),
                            h * 0.012f,
                            Offset(w * (0.36f + 0.14f * b) + sin(phase * 2 + b) * w * 0.03f, by)
                        )
                    }
                }
            }
            for (k in 1..4) {
                val y = bottom - (bottom - top) * k / 5f
                drawLine(
                    tone.line.copy(alpha = 0.22f),
                    Offset(w * 0.4f, y), Offset(w * 0.6f, y),
                    strokeWidth = h * 0.008f, cap = StrokeCap.Round
                )
            }
        }
        val gloss = Path().apply {
            moveTo(w * 0.26f, h * 0.5f)
            quadraticBezierTo(w * 0.22f, h * 0.22f, w * 0.38f, h * 0.12f)
        }
        drawPath(gloss, Color.White.copy(alpha = 0.3f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
    }
}

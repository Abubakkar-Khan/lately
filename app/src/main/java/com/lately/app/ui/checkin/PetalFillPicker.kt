package com.lately.app.ui.checkin

import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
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
import com.lately.app.ui.theme.rememberTick
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * One big flat petal. Drag up or down to fill it with color; on release it glides to the
 * nearest whole step. Tapping a height jumps there. A soft tick marks each step if haptics are on.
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
    val tick = rememberTick()
    val level = remember { Animatable((score ?: 0) / 5f) }
    val currentOnScore = rememberUpdatedState(onScore)
    val lastStep = remember { intArrayOf(score ?: 0) }

    LaunchedEffect(score) {
        val target = (score ?: 0) / 5f
        if (motion) level.animateTo(target, Motion.fill()) else level.snapTo(target)
    }

    fun levelAt(y: Float, height: Float): Float {
        val top = height * 0.04f
        val bottom = height * 0.96f
        return ((bottom - y) / (bottom - top)).coerceIn(0f, 1f)
    }

    fun commit(raw: Float) {
        val step = (raw * 5f).roundToInt().coerceIn(1, 5)
        currentOnScore.value(step)
        // Always settle, even when the step did not change.
        scope.launch { if (motion) level.animateTo(step / 5f, Motion.fill()) else level.snapTo(step / 5f) }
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
                detectTapGestures { offset -> tick(); commit(levelAt(offset.y, size.height.toFloat())) }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = { commit(level.value) },
                    onDragCancel = { commit(level.value) }
                ) { change, _ ->
                    change.consume()
                    val target = levelAt(change.position.y, size.height.toFloat())
                    val step = (target * 5f).roundToInt()
                    if (step != lastStep[0]) {
                        lastStep[0] = step
                        tick()
                    }
                    scope.launch { level.snapTo(target) }
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, h * 0.985f)
            cubicTo(w * 1.02f, h * 0.86f, w * 0.96f, h * 0.08f, w / 2f, h * 0.02f)
            cubicTo(w * 0.04f, h * 0.08f, -w * 0.02f, h * 0.86f, w / 2f, h * 0.985f)
            close()
        }
        drawPath(path, tone.empty)
        val v = level.value
        if (v > 0.001f) {
            val top = h * 0.04f
            val bottom = h * 0.96f
            val surface = bottom - (bottom - top) * v
            clipPath(path) {
                drawRect(tone.fill, Offset(0f, surface), Size(w, h - surface))
            }
        }
    }
}

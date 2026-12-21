package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.domain.Mood
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LocalFlowerLook
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.tone
import kotlin.math.PI
import kotlin.math.sin

/**
 * A mood as a blob of liquid. Unselected it is an outlined vessel; when picked, liquid in the
 * mood's color rises and keeps rolling, the blob squashes and wobbles like jelly, and the face
 * switches to dark ink so it stays readable on the fill in every theme.
 *
 * [clock] is shared by all blobs (see rememberFlowClock) so ten blobs cost one animation.
 */
@Composable
fun MoodBlob(
    mood: Mood,
    diameter: Dp,
    selected: Boolean,
    clock: State<Float>,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val tone = remember(palette, mood) { palette.tone(parseHexColor(mood.hex)) }
    val kind = LocalFlowerLook.current.kind

    val level by animateFloatAsState(
        if (selected) 1f else 0f,
        if (motion) Motion.fill() else snap(),
        label = "moodLevel"
    )
    // A kick on selection: the blob squashes, stretches back and settles like jelly.
    val jelly = remember { Animatable(0f) }
    LaunchedEffect(selected, motion) {
        if (selected && motion) {
            jelly.snapTo(0f)
            jelly.animateTo(0f, Motion.jelly(), initialVelocity = -9f)
        }
    }
    val grow by animateFloatAsState(if (selected) 1.1f else 1f, if (motion) Motion.tactile() else snap(), label = "moodGrow")
    val ringAlpha = if (palette.isDark) 0.75f else 0.9f

    Canvas(
        modifier
            .size(diameter)
            .graphicsLayer {
                scaleX = grow * (1f + 0.18f * jelly.value)
                scaleY = grow * (1f - 0.18f * jelly.value)
            }
    ) {
        val w: Float = diameter.toPx()
        val t = if (motion && (selected || level > 0.01f)) clock.value else 0f
        // The outline drifts a little when selected, so the blob feels alive.
        val shape = blobPath(w, w, mood.ordinal + 3, wobble = 0.07f, phase = if (selected) t * 2.4f else 0f)
        drawPath(shape, palette.surfaceHigh)
        if (level > 0.01f) {
            val surface = w * (1f - 1.12f * level)
            val amp = w * 0.035f * (1f - 0.6f * level) + w * 0.012f
            clipPath(shape) {
                for (layer in 0..1) {
                    val back = layer == 0
                    val ph = if (back) -t * 3.1f + 1.7f else t * 4.0f
                    val liquid = Path().apply {
                        moveTo(-2f, w + 2f)
                        val steps = 14
                        for (s in 0..steps) {
                            val x: Float = w * s / steps
                            val y: Float = surface + (if (back) -amp * 0.8f else 0f) +
                                amp * sin(ph + x / w * (2f * PI.toFloat() * 1.2f))
                            lineTo(x, y)
                        }
                        lineTo(w + 2f, w + 2f)
                        close()
                    }
                    drawPath(liquid, if (back) tone.light.copy(alpha = 0.7f) else tone.fill)
                }
            }
        }
        // The outline keeps the vessel readable on any background, including dark themes.
        drawPath(shape, tone.line.copy(alpha = ringAlpha), style = Stroke(1.8.dp.toPx()))

        val ink = lerp(palette.ink, FaceInk, level)
        withTransform({
            translate(w * 0.11f, w * 0.11f)
        }) {
            val r = w * 0.78f / 2f
            drawFaceFeatures(Offset(r, r), r, mood.expression, com.lately.app.ui.theme.FaceStyle.CLASSIC, kind, ink, 0f, Offset.Zero, t)
        }
    }
}

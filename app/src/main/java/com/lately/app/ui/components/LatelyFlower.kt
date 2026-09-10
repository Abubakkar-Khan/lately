package com.lately.app.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.domain.model.FlowerState
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun LatelyFlower(
    flowerState: FlowerState,
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    onPetalClick: ((String) -> Unit)? = null
) {
    // Pulse animation for non-checked in state
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Entrance / bloom animation
    val bloomProgress by animateFloatAsState(
        targetValue = 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 200f),
        label = "bloomProgress"
    )

    val petals = flowerState.petals
    val count = petals.size.coerceAtLeast(1)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(petals, onPetalClick) {
                    if (onPetalClick != null && petals.isNotEmpty()) {
                        detectTapGestures { tapOffset ->
                            val cx = size.toPx() / 2f
                            val cy = size.toPx() / 2f
                            val dx = tapOffset.x - cx
                            val dy = tapOffset.y - cy
                            val dist = sqrt(dx * dx + dy * dy)
                            val centerRadius = (size.toPx() / 2f) * 0.28f

                            if (dist > centerRadius) {
                                var angle = atan2(dy, dx) // -pi to pi
                                if (angle < 0) angle += (2 * PI).toFloat()
                                // Rotation offset: top starts at -pi/2
                                val topOffset = (1.5 * PI).toFloat()
                                val normalizedAngle = (angle - topOffset + (2 * PI).toFloat()) % (2 * PI).toFloat()
                                val anglePerPetal = (2 * PI / count).toFloat()
                                val petalIndex = ((normalizedAngle + anglePerPetal / 2f) / anglePerPetal).toInt() % count
                                if (petalIndex in petals.indices) {
                                    onPetalClick(petals[petalIndex].areaId)
                                }
                            }
                        }
                    }
                }
        ) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val maxRadius = (this.size.width / 2f) * 0.88f
            val centerRadius = maxRadius * 0.32f

            val effectiveScale = if (!flowerState.isCheckedInToday) pulseScale else 1.0f

            val angleStep = (2 * PI / count).toFloat()
            // Start at top (-PI/2)
            val startAngle = (-PI / 2).toFloat()

            // 1. Draw each Petal
            petals.forEachIndexed { i, petal ->
                val angle = startAngle + i * angleStep
                val animatedLevel = petal.level * bloomProgress * effectiveScale
                // Petal extends from centerRadius out to petalMaxR
                val petalLength = centerRadius + (maxRadius - centerRadius) * animatedLevel.coerceIn(0.2f, 1.1f)
                val petalSpread = angleStep * 0.52f

                drawPetal(
                    cx = cx,
                    cy = cy,
                    angle = angle,
                    centerRadius = centerRadius * 0.75f,
                    outerRadius = petalLength,
                    spreadAngle = petalSpread,
                    color = petal.color
                )
            }

            // 2. Draw outer icon emojis & subtle labels
            val textPaint = Paint().apply {
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                textSize = 22.sp.toPx()
            }

            petals.forEachIndexed { i, petal ->
                val angle = startAngle + i * angleStep
                val animatedLevel = petal.level * bloomProgress * effectiveScale
                val petalLength = centerRadius + (maxRadius - centerRadius) * animatedLevel.coerceIn(0.2f, 1.1f)
                // Place emoji midway through the outer part of the petal
                val iconDist = (centerRadius + petalLength) * 0.52f
                val iconX = cx + iconDist * cos(angle)
                val iconY = cy + iconDist * sin(angle) + (textPaint.textSize * 0.35f)

                drawContext.canvas.nativeCanvas.drawText(
                    petal.iconEmoji,
                    iconX,
                    iconY,
                    textPaint
                )
            }

            // 3. Draw Center Circle (Happy face & warm focal point)
            drawCircle(
                color = WarmCream,
                radius = centerRadius,
                center = Offset(cx, cy),
                style = Fill
            )
            drawCircle(
                color = WarmCard,
                radius = centerRadius * 0.92f,
                center = Offset(cx, cy),
                style = Fill
            )
            drawCircle(
                color = Color(0x22292521),
                radius = centerRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )

            // Draw center face emoji
            val centerEmojiPaint = Paint().apply {
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                textSize = 34.sp.toPx()
            }
            drawContext.canvas.nativeCanvas.drawText(
                flowerState.centerMoodEmoji,
                cx,
                cy + (centerEmojiPaint.textSize * 0.35f),
                centerEmojiPaint
            )
        }
    }
}

/**
 * Draws an organic, rounded soft petal extending from the center out along `angle`.
 */
private fun DrawScope.drawPetal(
    cx: Float,
    cy: Float,
    angle: Float,
    centerRadius: Float,
    outerRadius: Float,
    spreadAngle: Float,
    color: Color
) {
    val cosA = cos(angle)
    val sinA = sin(angle)

    // Base left and right on the inner circle
    val leftAngle = angle - spreadAngle
    val rightAngle = angle + spreadAngle

    val baseLeftX = cx + centerRadius * cos(leftAngle)
    val baseLeftY = cy + centerRadius * sin(leftAngle)
    val baseRightX = cx + centerRadius * cos(rightAngle)
    val baseRightY = cy + centerRadius * sin(rightAngle)

    // Outer tip
    val tipX = cx + outerRadius * cosA
    val tipY = cy + outerRadius * sinA

    // Control points for smooth bezier teardrop/petal shape
    val midDist = (centerRadius + outerRadius) * 0.65f
    val ctrlLeftX = cx + midDist * cos(angle - spreadAngle * 1.15f)
    val ctrlLeftY = cy + midDist * sin(angle - spreadAngle * 1.15f)

    val ctrlRightX = cx + midDist * cos(angle + spreadAngle * 1.15f)
    val ctrlRightY = cy + midDist * sin(angle + spreadAngle * 1.15f)

    // Tip rounded control points
    val tipCtrlDist = outerRadius * 0.95f
    val tipCtrlLeftX = cx + tipCtrlDist * cos(angle - spreadAngle * 0.45f)
    val tipCtrlLeftY = cy + tipCtrlDist * sin(angle - spreadAngle * 0.45f)

    val tipCtrlRightX = cx + tipCtrlDist * cos(angle + spreadAngle * 0.45f)
    val tipCtrlRightY = cy + tipCtrlDist * sin(angle + spreadAngle * 0.45f)

    val path = Path().apply {
        moveTo(baseLeftX, baseLeftY)
        cubicTo(ctrlLeftX, ctrlLeftY, tipCtrlLeftX, tipCtrlLeftY, tipX, tipY)
        cubicTo(tipCtrlRightX, tipCtrlRightY, ctrlRightX, ctrlRightY, baseRightX, baseRightY)
        close()
    }

    // Solid pastel fill
    drawPath(path = path, color = color, style = Fill)

    // Subtle soft outline for depth
    drawPath(
        path = path,
        color = Color(0x18000000),
        style = Stroke(width = 1.5.dp.toPx())
    )
}

package com.lately.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.domain.ColorRules
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Hue, saturation, brightness of a hex color. */
private fun hsvOf(hex: String): FloatArray {
    val rgb = ColorRules.parse(hex) ?: 0xFFFFFF
    val out = FloatArray(3)
    android.graphics.Color.RGBToHSV((rgb shr 16) and 0xFF, (rgb shr 8) and 0xFF, rgb and 0xFF, out)
    return out
}

/**
 * Any color on the wheel: drag in the circle for hue and saturation, and use the bar below for
 * brightness. [onColor] reports a "#RRGGBB" string while dragging. The caller decides whether a
 * color is allowed (see ColorRules), so this stays a plain picker.
 */
@Composable
fun ColorWheel(
    hex: String,
    onColor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val initial = remember { hsvOf(hex) }
    var hue by remember { mutableFloatStateOf(initial[0]) }
    var sat by remember { mutableFloatStateOf(initial[1]) }
    var value by remember { mutableFloatStateOf(initial[2].coerceAtLeast(0.2f)) }

    fun emit() = onColor(ColorRules.hsvToHex(hue, sat, value))

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .semantics { contentDescription = "Color wheel. Drag to pick a color." }
                .pointerInput(Unit) {
                    fun pick(o: Offset) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = min(size.width, size.height) / 2f
                        val d = o - c
                        val dist = d.getDistance()
                        hue = ((Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 360.0) % 360.0).toFloat()
                        sat = (dist / r).coerceIn(0f, 1f)
                        emit()
                    }
                    detectTapGestures { pick(it) }
                }
                .pointerInput(Unit) {
                    fun pick(o: Offset) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = min(size.width, size.height) / 2f
                        val d = o - c
                        hue = ((Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 360.0) % 360.0).toFloat()
                        sat = (d.getDistance() / r).coerceIn(0f, 1f)
                        emit()
                    }
                    detectDragGestures(onDragStart = { pick(it) }) { change, _ -> pick(change.position) }
                }
        ) {
            val r = min(size.width, size.height) / 2f
            val c = Offset(size.width / 2f, size.height / 2f)
            val hues = List(13) { Color.hsv((it * 30f) % 360f, 1f, 1f) }
            drawCircle(Brush.sweepGradient(hues, c), r, c)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), c, r), r, c)
            drawCircle(Color.Black.copy(alpha = 1f - value), r, c)
            // The picked spot.
            val a = (hue / 180f * PI).toFloat()
            val p = Offset(c.x + cos(a) * sat * r, c.y + sin(a) * sat * r)
            drawCircle(Color.White, 13.dp.toPx(), p, style = Stroke(3.dp.toPx()))
            drawCircle(Color.hsv(hue, sat, value), 10.dp.toPx(), p)
        }
        // Brightness bar.
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .semantics { contentDescription = "Brightness" }
                .pointerInput(Unit) {
                    detectTapGestures { value = (it.x / size.width).coerceIn(0.05f, 1f); emit() }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        value = (change.position.x / size.width).coerceIn(0.05f, 1f)
                        emit()
                    }
                }
        ) {
            val h = size.height
            drawRoundRect(
                Brush.horizontalGradient(listOf(Color.hsv(hue, sat, 0.05f), Color.hsv(hue, sat, 1f))),
                Offset(0f, h * 0.2f), Size(size.width, h * 0.6f), CornerRadius(h * 0.3f)
            )
            val x = value.coerceIn(0f, 1f) * size.width
            drawCircle(Color.White, h * 0.42f, Offset(x, h / 2f), style = Stroke(3.dp.toPx()))
            drawCircle(Color.hsv(hue, sat, value), h * 0.33f, Offset(x, h / 2f))
        }
    }
}

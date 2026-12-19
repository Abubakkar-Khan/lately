package com.lately.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** Cards: soft corners that are never quite equal. */
val CardShape = RoundedCornerShape(topStart = 30.dp, topEnd = 22.dp, bottomEnd = 30.dp, bottomStart = 24.dp)
val SheetShape = RoundedCornerShape(topStart = 36.dp, topEnd = 28.dp)
val ButtonShape = RoundedCornerShape(topStart = 26.dp, topEnd = 18.dp, bottomEnd = 26.dp, bottomStart = 20.dp)
val FieldShape = RoundedCornerShape(topStart = 22.dp, topEnd = 16.dp, bottomEnd = 22.dp, bottomStart = 18.dp)

private fun noise(seed: Int, i: Int): Float {
    val x = sin((seed * 131 + i * 57).toDouble()) * 10000.0
    return ((x - floor(x)) * 2.0 - 1.0).toFloat()
}

/**
 * A smooth, slightly lopsided closed shape that fits [w] by [h].
 * [phase] drifts the wobble so a blob can breathe.
 */
fun blobPath(w: Float, h: Float, seed: Int, wobble: Float = 0.08f, phase: Float = 0f, points: Int = 8): Path {
    val cx = w / 2f
    val cy = h / 2f
    val pts = List(points) { i ->
        val a = (2.0 * PI * i / points).toFloat()
        val r = 1f - wobble + wobble * (noise(seed, i) * 0.7f + 0.3f * sin(phase + i * 1.3f))
        Offset(cx + cx * r * cos(a), cy + cy * r * sin(a))
    }
    val path = Path()
    path.moveTo(pts[0].x, pts[0].y)
    for (i in 0 until points) {
        val p0 = pts[(i - 1 + points) % points]
        val p1 = pts[i]
        val p2 = pts[(i + 1) % points]
        val p3 = pts[(i + 2) % points]
        val c1 = Offset(p1.x + (p2.x - p0.x) / 6f, p1.y + (p2.y - p0.y) / 6f)
        val c2 = Offset(p2.x - (p3.x - p1.x) / 6f, p2.y - (p3.y - p1.y) / 6f)
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, p2.x, p2.y)
    }
    path.close()
    return path
}

class BlobShape(
    private val seed: Int = 1,
    private val wobble: Float = 0.08f,
    private val phase: Float = 0f
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(blobPath(size.width, size.height, seed, wobble, phase))
}

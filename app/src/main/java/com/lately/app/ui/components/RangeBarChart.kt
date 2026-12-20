package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.BucketScore
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Soft pill bars for any range: 7 days, 30 days, weeks or months.
 * Unchecked buckets show a small dot, not a gap that reads as failure.
 * Bars grow from the baseline one after another with a small overshoot.
 */
@Composable
fun RangeBarChart(
    buckets: List<BucketScore>,
    tone: AreaTone,
    modifier: Modifier = Modifier,
    goal: Int = 0,
    chartHeight: Dp = 132.dp
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val measurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall
    val grow = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(buckets) {
        if (motion) {
            grow.snapTo(0f)
            grow.animateTo(1f, tween(900, easing = LinearEasing))
        }
    }
    val description = buckets.joinToString(". ") { b ->
        "${b.label}: " + (b.score?.let { "%.1f of 5".format(it) } ?: "no check-in")
    }

    Canvas(
        modifier
            .fillMaxWidth()
            .height(chartHeight + 24.dp)
            .semantics { contentDescription = description }
    ) {
        val n = max(buckets.size, 1)
        val labelSpace = 22.dp.toPx()
        val h = size.height - labelSpace
        val slot = size.width / n
        val barW = min(slot * 0.62f, 26.dp.toPx())
        val radius = CornerRadius(barW / 2f)
        val labelEvery = ceil(n / 8f).toInt().coerceAtLeast(1)
        val g = grow.value
        if (goal in 1..5) {
            // The person's own aim, as a dashed line across the chart.
            val y = h - h * (goal / 5f)
            drawLine(palette.inkSoft.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx())))
        }

        buckets.forEachIndexed { i, b ->
            val x = slot * i + (slot - barW) / 2f
            val t = ((g - i.toFloat() / n * 0.45f) / 0.55f).coerceIn(0f, 1f)
            val s = overshoot(t, 1.1f)
            if (b.score == null) {
                val dot = min(barW, 7.dp.toPx())
                drawCircle(palette.surfaceHigh, dot / 2f, Offset(x + barW / 2f, h - dot / 2f))
            } else {
                drawRoundRect(tone.empty, Offset(x, 0f), Size(barW, h), radius)
                val barH = max(barW, h * (b.score / 5f) * s)
                drawRoundRect(tone.fill, Offset(x, h - barH), Size(barW, barH), radius)
            }
            if (i % labelEvery == 0 || b.isCurrent) {
                val layout = measurer.measure(
                    b.label,
                    labelStyle.copy(color = if (b.isCurrent) palette.ink else palette.inkSoft)
                )
                val lx = (x + barW / 2f - layout.size.width / 2f).coerceIn(0f, size.width - layout.size.width)
                drawText(layout, topLeft = Offset(lx, h + 6.dp.toPx()))
            }
        }
    }
}

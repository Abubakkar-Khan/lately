package com.lately.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.rememberFlowClock
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * The colorful glow that frosted glass needs behind it. Four big soft blobs drift slowly, so the
 * glass cards always have something to blur over. Only drawn in the Liquid glass style.
 */
@Composable
fun GlassBackdrop(modifier: Modifier = Modifier) {
    val palette = Lately.palette
    val clock = com.lately.app.ui.theme.rememberSlowClock(10)
    val strength = if (palette.isDark) 0.5f else 0.42f
    val colors = listOf(palette.accent, Color(0xFFF28BA8), Color(0xFF7DB4F5), Color(0xFFB79CF2))
    Canvas(modifier.fillMaxSize()) {
        val t = clock.value * 0.12f
        val big = max(size.width, size.height) * 0.6f
        colors.forEachIndexed { i, c ->
            val cx = size.width * (0.2f + 0.6f * ((i * 37 % 100) / 100f)) + cos(t + i * 1.7f) * size.width * 0.12f
            val cy = size.height * (0.15f + 0.7f * (((i * 53 + 20) % 100) / 100f)) + sin(t * 1.3f + i) * size.height * 0.08f
            drawCircle(
                Brush.radialGradient(listOf(c.copy(alpha = strength), Color.Transparent), Offset(cx, cy), big),
                big, Offset(cx, cy)
            )
        }
    }
}
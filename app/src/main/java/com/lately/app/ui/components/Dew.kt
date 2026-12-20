package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled

private val CoinRim = Color(0xFFE9A31B)
private val CoinFace = Color(0xFFFFCB45)
private val CoinShine = Color(0xFFFFE9A6)

/**
 * The Dew coin: a gold coin with a water drop punched out of its face, so it reads as "Lately
 * money" at any size. Flat, three colors, no text.
 */
@Composable
fun DewCoin(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = center
        drawCircle(CoinRim, r, c)
        drawCircle(CoinFace, r * 0.8f, c)
        // A shine along the top-left edge.
        drawArc(
            CoinShine, 200f, 70f, false,
            topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.62f),
            size = androidx.compose.ui.geometry.Size(r * 1.24f, r * 1.24f),
            style = Stroke(r * 0.12f, cap = StrokeCap.Round)
        )
        // The drop, cut out in the rim color.
        val drop = Path().apply {
            moveTo(c.x, c.y - r * 0.5f)
            cubicTo(c.x + r * 0.12f, c.y - r * 0.22f, c.x + r * 0.38f, c.y - r * 0.02f, c.x + r * 0.38f, c.y + r * 0.18f)
            cubicTo(c.x + r * 0.38f, c.y + r * 0.42f, c.x + r * 0.2f, c.y + r * 0.56f, c.x, c.y + r * 0.56f)
            cubicTo(c.x - r * 0.2f, c.y + r * 0.56f, c.x - r * 0.38f, c.y + r * 0.42f, c.x - r * 0.38f, c.y + r * 0.18f)
            cubicTo(c.x - r * 0.38f, c.y - r * 0.02f, c.x - r * 0.12f, c.y - r * 0.22f, c.x, c.y - r * 0.5f)
            close()
        }
        drawPath(drop, CoinRim)
        drawCircle(CoinShine, r * 0.08f, Offset(c.x - r * 0.14f, c.y + r * 0.16f))
    }
}

/** A coin and a number side by side, like "(coin) 120". [prefix] can be "+" for rewards. */
@Composable
fun DewAmount(
    amount: Int,
    modifier: Modifier = Modifier,
    coin: Dp = 18.dp,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    color: Color = Lately.palette.ink,
    prefix: String = ""
) {
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = "$prefix$amount Dew" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(coin * 0.3f)
    ) {
        DewCoin(coin)
        Text("$prefix$amount", style = style, color = color, maxLines = 1)
    }
}

/**
 * Your Dew balance in a pill. The number counts up or down, and the pill pops when it changes,
 * so earning feels like something happened.
 */
@Composable
fun DewChip(amount: Int, modifier: Modifier = Modifier) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val shown by animateIntAsState(amount, if (motion) tween(700, easing = Motion.EaseOut) else tween(0), label = "dewCount")
    val pop = remember { Animatable(0f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(amount) {
        if (first[0]) { first[0] = false; return@LaunchedEffect }
        if (motion) pop.animateTo(0f, Motion.jelly(), initialVelocity = 6f)
    }
    Row(
        modifier
            .graphicsLayer {
                scaleX = 1f + 0.12f * pop.value
                scaleY = 1f + 0.12f * pop.value
            }
            .background(palette.surfaceHigh, CircleShape)
            .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DewAmount(shown, coin = 22.dp, style = LocalTextStyle.current.merge(MaterialTheme.typography.titleMedium))
    }
}

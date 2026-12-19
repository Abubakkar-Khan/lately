package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.DayScore
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlinx.coroutines.delay

/** Seven soft bars. Unchecked days show a small dot, not a gap that reads as failure. */
@Composable
fun WeeklyBarChart(
    days: List<DayScore>,
    color: Color,
    modifier: Modifier = Modifier,
    chartHeight: androidx.compose.ui.unit.Dp = 120.dp
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        days.forEachIndexed { index, day ->
            DayBar(day, color, index, chartHeight, Modifier.weight(1f))
        }
    }
}

@Composable
private fun DayBar(
    day: DayScore,
    color: Color,
    index: Int,
    chartHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val target = (day.score ?: 0) / 5f
    val grow = remember { Animatable(if (motion) 0f else target) }
    LaunchedEffect(target) {
        if (motion) {
            delay(index * 45L)
            grow.animateTo(target, tween(520, easing = FastOutSlowInEasing))
        } else grow.snapTo(target)
    }
    val description = "${day.dayLabel}: " + (day.score?.let { "$it of 5" } ?: "no check-in")

    Column(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .height(chartHeight)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (day.score == null) {
                Box(Modifier.size(8.dp).background(palette.line, CircleShape))
            } else {
                Box(
                    Modifier
                        .fillMaxWidth(0.72f)
                        .fillMaxHeight()
                        .background(palette.surfaceHigh, RoundedCornerShape(50))
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.72f)
                        .height(chartHeight * grow.value.coerceAtLeast(0.001f))
                        .background(color, RoundedCornerShape(50))
                )
            }
        }
        Text(
            text = day.dayLabel.take(3),
            style = MaterialTheme.typography.labelSmall,
            color = if (day.isToday) palette.ink else palette.inkSoft
        )
    }
}

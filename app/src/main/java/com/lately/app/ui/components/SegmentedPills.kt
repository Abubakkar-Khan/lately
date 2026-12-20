package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.abs

private val Pill = RoundedCornerShape(50)

/**
 * A row of options with one flat blob that glides to the selection. While it travels it
 * stretches along the direction of motion and squashes back when it lands.
 */
@Composable
fun SegmentedPills(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val position = remember { Animatable(selected.toFloat()) }
    LaunchedEffect(selected, motion) {
        if (motion) position.animateTo(selected.toFloat(), Motion.soft()) else position.snapTo(selected.toFloat())
    }
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(56.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.5f))
            .background(palette.surface, Pill)
            .padding(4.dp)
    ) {
        val slot = maxWidth / options.size
        Box(
            Modifier
                .offset { IntOffset((slot.toPx() * position.value).toInt(), 0) }
                .width(slot)
                .fillMaxHeight()
                .graphicsLayer {
                    val stretch = (abs(position.velocity) * 0.04f).coerceAtMost(0.18f)
                    scaleX = 1f + stretch
                    scaleY = 1f - stretch * 0.5f
                }
                .background(palette.accent, Pill)
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selected
                val color by animateColorAsState(
                    if (isSelected) palette.onAccent else palette.inkSoft,
                    if (motion) Motion.color() else snap(), label = "pillText"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .semantics { this.selected = isSelected; contentDescription = label }
                        .bouncy(role = Role.Tab, pressScale = 0.94f) { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1)
                }
            }
        }
    }
}

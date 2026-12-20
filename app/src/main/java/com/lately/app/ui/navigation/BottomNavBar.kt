package com.lately.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled

private val BarShape = RoundedCornerShape(topStart = 32.dp, topEnd = 28.dp, bottomEnd = 32.dp, bottomStart = 28.dp)

/**
 * A flat floating bar: Today, Journal, a round "+", Memories, You.
 * One solid blob glides under the selected tab.
 */
@Composable
fun LatelyBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    // Five slots; the third belongs to "+".
    val slotOf = { tab: MainTab -> if (tab.ordinal < 2) tab.ordinal else tab.ordinal + 1 }

    val base = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale.coerceAtMost(1.15f))) {
    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(68.dp)
            .background(palette.surface, BarShape)
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp)) {
            val slot = maxWidth / 5
            val position by animateFloatAsState(
                targetValue = slotOf(currentTab).toFloat(),
                animationSpec = if (motion) Motion.soft() else snap(),
                label = "tabIndicator"
            )
            Box(
                Modifier
                    .offset { IntOffset((slot.toPx() * position).toInt(), 0) }
                    .width(slot)
                    .fillMaxHeight()
                    .background(palette.accent, RoundedCornerShape(22.dp))
            )
            Row(Modifier.fillMaxSize()) {
                MainTab.entries.take(2).forEach { tab ->
                    TabItem(tab, tab == currentTab, Modifier.weight(1f)) { onTabSelected(tab) }
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .semantics { contentDescription = "Create new" }
                            .bouncy(onClick = onCreate)
                            .background(palette.ink, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        GlyphIcon("plus", palette.bg, size = 26.dp, strokeWidth = 2.6f)
                    }
                }
                MainTab.entries.drop(2).forEach { tab ->
                    TabItem(tab, tab == currentTab, Modifier.weight(1f)) { onTabSelected(tab) }
                }
            }
        }
    }
    }
}

@Composable
private fun TabItem(
    tab: MainTab,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val tint by animateColorAsState(
        if (selected) palette.onAccent else palette.inkSoft,
        Motion.color(), label = "tabTint"
    )
    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics { this.selected = selected; contentDescription = tab.label }
            .bouncy(role = Role.Tab, pressScale = 0.92f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlyphIcon(tab.glyph, tint, size = 24.dp)
        Text(
            tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

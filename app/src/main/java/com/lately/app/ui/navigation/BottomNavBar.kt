package com.lately.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled

private val PillShape = RoundedCornerShape(topStart = 34.dp, topEnd = 28.dp, bottomEnd = 34.dp, bottomStart = 30.dp)

/** A floating pill for the three tabs, plus a living blob that starts a check-in. */
@Composable
fun LatelyBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onCheckIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(68.dp)
                .background(palette.surface, PillShape)
                .border(1.dp, palette.line, PillShape)
                .padding(6.dp)
        ) {
            val slot = maxWidth / MainTab.entries.size
            val motion = rememberMotionEnabled()
            val indicatorX by animateDpAsState(
                targetValue = slot * currentTab.ordinal,
                animationSpec = if (motion) Motion.soft() else tween(0),
                label = "tabIndicator"
            )
            Row(
                Modifier
                    .offset { IntOffset(indicatorX.roundToPx(), 0) }
                    .width(slot)
                    .fillMaxHeight()
                    .background(palette.accent, BlobShape(seed = 7, wobble = 0.07f))
            ) {}
            Row(Modifier.fillMaxSize()) {
                MainTab.entries.forEach { tab ->
                    TabItem(tab, selected = tab == currentTab, modifier = Modifier.weight(1f)) { onTabSelected(tab) }
                }
            }
        }

        GlyphBlob(
            glyph = "plus",
            color = palette.accent,
            size = 68.dp,
            seed = 9,
            alive = true,
            inkColor = palette.onAccent,
            modifier = Modifier
                .semantics { contentDescription = "New check-in" }
                .bouncy(onClick = onCheckIn)
        )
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
        tween(Motion.Standard), label = "tabTint"
    )
    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics { this.selected = selected; contentDescription = tab.label }
            .bouncy(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GlyphIcon(tab.glyph, tint, size = 24.dp)
        Text(tab.label, style = MaterialTheme.typography.labelSmall, color = tint, modifier = Modifier.padding(top = 2.dp))
    }
}

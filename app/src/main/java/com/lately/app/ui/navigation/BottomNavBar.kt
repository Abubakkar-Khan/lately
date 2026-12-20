package com.lately.app.ui.navigation

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import kotlin.math.floor

private val BarShape = RoundedCornerShape(topStart = 32.dp, topEnd = 28.dp, bottomEnd = 32.dp, bottomStart = 28.dp)

/** The slot (of five, with "+" in the middle) that page [page] sits in. */
private fun slotOf(page: Int): Int = if (page < 2) page else page + 1

/**
 * A flat floating bar: Today, Lately, a round "+", Journal, You. One solid blob follows the
 * pager, so it glides along with your finger as you swipe between pages.
 */
@Composable
fun LatelyBottomBar(
    pagerState: PagerState,
    onTabSelected: (MainTab) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    // Cap text growth here so labels never get clipped at large font sizes.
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
                Box(
                    Modifier
                        .offset {
                            // Read while placing, so swiping never recomposes anything.
                            val page = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, MainTab.entries.lastIndex.toFloat())
                            val lo = floor(page).toInt()
                            val hi = (lo + 1).coerceAtMost(MainTab.entries.lastIndex)
                            val position = slotOf(lo) + (page - lo) * (slotOf(hi) - slotOf(lo))
                            IntOffset((slot.toPx() * position).toInt(), 0)
                        }
                        .width(slot)
                        .fillMaxHeight()
                        .graphicsLayer {
                            // The highlight stretches like jelly while it travels, then snaps back to size.
                            val frac = (pagerState.currentPage + pagerState.currentPageOffsetFraction).let { it - kotlin.math.floor(it) }
                            scaleX = 1f + 0.4f * kotlin.math.sin(Math.PI.toFloat() * frac)
                            scaleY = 1f - 0.08f * kotlin.math.sin(Math.PI.toFloat() * frac)
                        }
                        .background(palette.accent, RoundedCornerShape(22.dp))
                )
                Row(Modifier.fillMaxSize()) {
                    MainTab.entries.take(2).forEach { tab ->
                        TabItem(tab, tab.ordinal == pagerState.currentPage, Modifier.weight(1f)) { onTabSelected(tab) }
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
                        TabItem(tab, tab.ordinal == pagerState.currentPage, Modifier.weight(1f)) { onTabSelected(tab) }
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
        // The chosen icon hops up and wobbles to a stop.
        val hop by androidx.compose.animation.core.animateFloatAsState(if (selected) 1f else 0f, Motion.jelly(), label = "tabHop")
        Box(Modifier.graphicsLayer { translationY = -6.dp.toPx() * hop; scaleX = 1f + 0.15f * hop; scaleY = 1f + 0.15f * hop }) {
            GlyphIcon(tab.glyph, tint, size = 24.dp)
        }
        Text(
            tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

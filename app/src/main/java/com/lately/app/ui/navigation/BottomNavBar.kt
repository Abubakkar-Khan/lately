package com.lately.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.surfaceStyle
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

private val BarShape = RoundedCornerShape(28.dp)
private val PillShape = RoundedCornerShape(20.dp)
private val BarHeight = 68.dp
private val PillInset = 5.dp

/** The slot (of five, with "+" in the middle) that page [page] sits in. */
private fun slotOf(page: Int): Int = if (page < 2) page else page + 1

/**
 * A floating bar with five equal slots: Today, Lately, a raised "+", Journal, You.
 * The highlight is a pill inset inside its slot. It follows the pager offset while placing, so
 * swiping never recomposes anything, and it stretches like jelly between slots.
 */
@Composable
fun LatelyBottomBar(
    pagerState: PagerState,
    onTabSelected: (MainTab) -> Unit,
    onCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val scope = rememberCoroutineScope()
    val plusTurn = remember { Animatable(0f) }
    // Cap text growth here so labels never get clipped at large font sizes.
    val base = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale.coerceAtMost(1.15f))) {
        Box(
            modifier = modifier
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                .fillMaxWidth()
                .height(BarHeight)
        ) {
            // The bar itself, with a hairline so it reads on any page color.
            Box(
                Modifier
                    .fillMaxSize()
                    .surfaceStyle(palette.surface, BarShape)
                    .border(1.dp, palette.line.copy(alpha = 0.6f), BarShape)
            )
            BoxWithConstraints(Modifier.fillMaxSize().padding(PillInset)) {
                val slot = maxWidth / 5
                Box(
                    Modifier
                        .offset {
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
                            val p = pagerState.currentPage + pagerState.currentPageOffsetFraction
                            val s = sin(PI.toFloat() * (p - floor(p)))
                            scaleX = 1f + 0.35f * s
                            scaleY = 1f - 0.08f * s
                        }
                        .surfaceStyle(palette.accent, PillShape, raised = true)
                )
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    MainTab.entries.take(2).forEach { tab ->
                        TabItem(tab, tab.ordinal == pagerState.currentPage, Modifier.weight(1f)) { onTabSelected(tab) }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight())
                    MainTab.entries.drop(2).forEach { tab ->
                        TabItem(tab, tab.ordinal == pagerState.currentPage, Modifier.weight(1f)) { onTabSelected(tab) }
                    }
                }
            }
            // The "+" sits above the bar in a ring of page color, and spins a quarter turn when tapped.
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-14).dp)
                    .size(60.dp)
                    .border(5.dp, palette.bg, CircleShape)
                    .padding(5.dp)
                    .semantics { contentDescription = "Create new" }
                    .bouncy(pressScale = 0.88f) {
                        if (motion) scope.launch { plusTurn.animateTo(plusTurn.value + 90f, Motion.jelly()) }
                        onCreate()
                    }
                    .surfaceStyle(palette.ink, CircleShape, raised = true),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.graphicsLayer { rotationZ = plusTurn.value }) {
                    GlyphIcon("plus", palette.bg, size = 26.dp, strokeWidth = 2.8f)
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
    val tint by animateColorAsState(if (selected) palette.onAccent else palette.inkSoft, Motion.color(), label = "tabTint")
    // The chosen icon hops up and wobbles to a stop.
    val hop by animateFloatAsState(if (selected) 1f else 0f, Motion.jelly(), label = "tabHop")
    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics { this.selected = selected; contentDescription = tab.label }
            .bouncy(role = Role.Tab, pressScale = 0.9f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
        Box(
            Modifier
                .size(24.dp)
                .graphicsLayer {
                    translationY = -2.dp.toPx() * hop
                    scaleX = 1f + 0.12f * hop
                    scaleY = 1f + 0.12f * hop
                },
            contentAlignment = Alignment.Center
        ) { GlyphIcon(tab.glyph, tint, size = 22.dp) }
        Text(
            tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

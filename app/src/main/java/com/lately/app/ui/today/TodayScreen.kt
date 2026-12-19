package com.lately.app.ui.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.WeekDot
import com.lately.app.ui.components.AreaDetailSheet
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.SectionLabel
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    userName: String,
    celebrateKey: Int,
    onStartCheckIn: () -> Unit
) {
    val palette = Lately.palette
    val ui by viewModel.ui.collectAsState()
    val detail by viewModel.selectedDetail.collectAsState()

    OnResume(viewModel::refreshDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))

        Column(Modifier.reveal(0)) {
            Text(
                text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSoft
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${greeting()}, $userName",
                style = MaterialTheme.typography.displayMedium,
                maxLines = 2
            )
        }

        val state = ui
        if (state != null) {
            Box(Modifier.fillMaxWidth().padding(top = 4.dp).reveal(1), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = state.petals,
                    faceAverage = state.faceAverage,
                    modifier = Modifier.fillMaxWidth(0.92f),
                    selectedAreaId = detail?.area?.id,
                    celebrateKey = celebrateKey.takeIf { it > 0 },
                    onPetalClick = viewModel::selectArea
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().reveal(2),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val (headline, sub) = when {
                    state.petals.isEmpty() -> "Your flower is waiting." to "Add a part of life in You to grow your first petal."
                    state.checkedInToday -> "That's today, done." to "Tap a petal to see how its week went."
                    else -> "How's life lately?" to "Fill each petal with how much time it got. About a minute."
                }
                AnimatedContent(
                    targetState = headline to sub,
                    transitionSpec = {
                        (fadeIn(Motion.enter()) + scaleIn(Motion.enter(), initialScale = 0.94f)) togetherWith fadeOut(Motion.exit())
                    },
                    label = "todayHeadline"
                ) { (h, s) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(h, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text(s, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(22.dp))
                if (state.petals.isNotEmpty()) {
                    LatelyButton(
                        text = if (state.checkedInToday) "Update today" else "Check in",
                        onClick = onStartCheckIn,
                        style = if (state.checkedInToday) ButtonStyle.Soft else ButtonStyle.Primary,
                        glyph = if (state.checkedInToday) null else "plus",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            LatelyCard(Modifier.reveal(3)) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionLabel("This week", Modifier.weight(1f))
                        Text(
                            "${state.daysThisWeek} of 7 days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.inkSoft
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        state.week.forEachIndexed { index, dot -> WeekBlob(dot, index) }
                    }
                }
            }
        }

        Spacer(Modifier.height(140.dp))
    }

    detail?.let { AreaDetailSheet(detail = it, onDismiss = viewModel::dismissArea) }
}

/** One day: an outlined blob when empty; a filled blob that pops in when checked in. */
@Composable
private fun WeekBlob(dot: WeekDot, index: Int) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val average = dot.average
    val pop = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(average != null) {
        if (motion) {
            pop.snapTo(0f)
            delay(300L + index * 55L)
            pop.animateTo(1f, Motion.enter(520))
        } else pop.snapTo(1f)
    }
    val description = "${dot.label}: " + (average?.let { "checked in" } ?: "no check-in")
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(Modifier.size(36.dp)) {
            val s = size.width
            if (average == null) {
                drawPath(blobPath(s, s, index + 2), palette.line, style = Stroke(1.5.dp.toPx()))
            } else {
                val k = overshoot(pop.value)
                val d = s * k
                val o = (s - d) / 2f
                val alpha = 0.35f + 0.65f * ((average - 1f) / 4f)
                translate(o, o + 2.dp.toPx() * k) { drawPath(blobPath(d, d, index + 2), palette.accentShade.copy(alpha = alpha)) }
                translate(o, o) { drawPath(blobPath(d, d, index + 2), palette.accent.copy(alpha = alpha)) }
            }
        }
        Text(
            dot.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (dot.isToday) palette.ink else palette.inkSoft
        )
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Morning"
    in 12..16 -> "Hey"
    in 17..21 -> "Evening"
    else -> "Still up"
}

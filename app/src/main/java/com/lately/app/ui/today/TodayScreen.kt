package com.lately.app.ui.today

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.animation.core.animate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import com.lately.app.ui.components.ShakeEffect
import com.lately.app.ui.components.SkyScene
import com.lately.app.ui.navigation.LocalTabActive
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.BlossomSays
import com.lately.app.domain.Mood
import com.lately.app.domain.model.WeekDot
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.AreaDetailSheet
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    user: UserEntity,
    celebrateKey: Int,
    onStartCheckIn: () -> Unit,
    onOpenLately: () -> Unit
) {
    val palette = Lately.palette
    val ui by viewModel.ui.collectAsState()
    val detail by viewModel.selectedDetail.collectAsState()
    // Not saved: a rotation must never replay a spin.
    var spinKey by remember { mutableIntStateOf(0) }
    var spinning by remember { mutableStateOf(false) }
    var spinArea by rememberSaveable { mutableStateOf<String?>(null) }

    OnResume(viewModel::refreshDate)

    // Pulling the page down past the top stretches Blossom and lifts the sky, then it springs back.
    val maxPull = with(LocalDensity.current) { 160.dp.toPx() }
    val pullPx = remember { mutableFloatStateOf(0f) }
    val connection = remember(maxPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (pullPx.floatValue > 0f && available.y < 0f) {
                    val used = maxOf(available.y, -pullPx.floatValue)
                    pullPx.floatValue += used
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    pullPx.floatValue = (pullPx.floatValue + available.y * 0.5f).coerceAtMost(maxPull)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                animate(pullPx.floatValue, 0f, animationSpec = Motion.jelly()) { v, _ -> pullPx.floatValue = v }
                return Velocity.Zero
            }
        }
    }
    val night = BlossomSays.isNight(LocalTime.now())
    var dizzyKey by remember { mutableIntStateOf(0) }
    ShakeEffect(enabled = LocalTabActive.current && rememberMotionEnabled(), onShake = { dizzyKey++ })

    Box(Modifier.fillMaxSize().nestedScroll(connection)) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
    Box(Modifier.fillMaxWidth()) {
    val showSky = com.lately.app.data.LocalAppPrefs.current?.bool(com.lately.app.data.AppPrefs.SHOW_SKY, true) ?: true
    if (showSky) SkyScene(
        hour = LocalTime.now().hour,
        mood = ui?.mood,
        modifier = Modifier.fillMaxWidth().height(420.dp).align(Alignment.TopCenter),
        pull = { pullPx.floatValue / maxPull }
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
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
            Text("${greeting()}, ${user.name}", style = MaterialTheme.typography.displayMedium, maxLines = 2)
        }

        val state = ui
        if (state != null) {
            // Late at night with no check-in yet, Blossom is asleep.
            val sleepy = !state.checkedInToday && night
            val spunArea = state.petals.firstOrNull { it.area.id == spinArea }?.area

            Box(Modifier.fillMaxWidth().padding(top = 4.dp).reveal(1), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = state.petals,
                    expression = if (sleepy) Mood.TIRED.expression else state.expression,
                    bloomKey = "today",
                    sleepy = sleepy,
                    modifier = Modifier.fillMaxWidth(0.92f),
                    selectedAreaId = spunArea?.id ?: detail?.area?.id,
                    celebrateKey = celebrateKey.takeIf { it > 0 },
                    spinKey = spinKey,
                    dizzyKey = dizzyKey,
                    pull = { pullPx.floatValue / maxPull },
                    onSpinResult = { spinArea = it; spinning = false },
                    onPetalClick = viewModel::selectArea
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().reveal(2),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val mood = state.mood
                if (mood != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        MoodBadge(mood, 36.dp, selected = true)
                        Text(
                            "Feeling ${mood.label.lowercase()}, ${state.strength.label.lowercase()}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                if (state.petals.isEmpty()) {
                    Text("Your flower is waiting.", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Add a part of life in You to grow your first petal.",
                        style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
                    )
                } else {
                    // Blossom's own line: warm, short, never a scolding.
                    AnimatedContent(
                        targetState = if (sleepy) "Shh, Blossom is asleep. A tiny check-in, then rest?" else state.blossomLine,
                        transitionSpec = {
                            (fadeIn(Motion.enter()) + scaleIn(Motion.enter(), initialScale = 0.94f)) togetherWith fadeOut(Motion.exit())
                        },
                        label = "blossomSays"
                    ) { line ->
                        Text(
                            line,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                AnimatedVisibility(
                    visible = spunArea != null,
                    enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
                    exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
                ) {
                    val area = spunArea
                    if (area != null) {
                        val tone = areaTone(area.hexColor)
                        LatelyCard(Modifier.padding(top = 16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                GlyphBlob(area.iconKey, tone.fill, 48.dp, seed = area.name.length, alive = true)
                                Text(BlossomSays.spinNudge(area.name), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                GlyphButton("close", "Dismiss", { spinArea = null })
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LatelyButton(
                        text = if (state.checkedInToday) "Update today" else "Check in",
                        onClick = onStartCheckIn,
                        style = if (state.checkedInToday) ButtonStyle.Soft else ButtonStyle.Primary,
                        glyph = if (state.checkedInToday) null else "plus",
                        modifier = Modifier.weight(1f)
                    )
                    if (state.petals.size >= 2) {
                        LatelyButton(
                            text = "Spin",
                            onClick = {
                                if (!spinning) {
                                    spinning = true
                                    spinArea = null
                                    spinKey++
                                }
                            },
                            style = ButtonStyle.Soft,
                            glyph = "spin",
                            enabled = !spinning
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            com.lately.app.data.LocalGame.current?.let { game ->
                GameCard(game, Modifier.reveal(3))
                Spacer(Modifier.height(16.dp))
            }

            LatelyCard(Modifier.reveal(4), onClick = onOpenLately) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("This week", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.daysThisWeek} of 7 days, tap for Lately",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkSoft
                            )
                        }
                        GlyphIcon("chevron", palette.inkSoft, size = 20.dp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        state.week.forEachIndexed { index, dot -> WeekBlob(dot, index) }
                    }
                }
            }
        }

        Spacer(Modifier.height(140.dp))
    }
    }
    }
    }

    detail?.let { d ->
        AreaDetailSheet(detail = d, onGoal = { viewModel.setGoal(d.area.id, it) }, onDismiss = viewModel::dismissArea)
    }
}

/** One day: a muted blob when empty; a filled blob that pops in when checked in. */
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
    val description = "${dot.label}: " + (if (average != null) "checked in" else "no check-in")
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(Modifier.size(36.dp)) {
            val s = size.width
            if (average == null) {
                drawPath(blobPath(s, s, index + 2), palette.surfaceHigh)
            } else {
                val d = s * overshoot(pop.value)
                val o = (s - d) / 2f
                val alpha = 0.4f + 0.6f * ((average - 1f) / 4f)
                translate(o, o) {
                    drawPath(blobPath(d, d, index + 2), palette.accent.copy(alpha = alpha))
                }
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

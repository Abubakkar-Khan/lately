package com.lately.app.ui.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lately.app.data.GameEngine
import com.lately.app.data.LocalAppPrefs
import com.lately.app.domain.Mood
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.checkin.Confetti
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.DewAmount
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberTick
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val CATCH = "game_catch"
private const val MEMORY = "game_memory"
private const val ZEN = "game_zen"

private data class GameInfo(val id: String, val glyph: String, val hex: String, val title: String, val reward: Int)

private val Games = listOf(
    GameInfo(CATCH, "leaf", "#F28BA8", "Petal catch", 10),
    GameInfo(MEMORY, "today", "#8EC5FF", "Mood memory", 10),
    GameInfo(ZEN, "sun", "#8FDCBF", "Zen garden", 6)
)

/**
 * Three calm mini-games. Nothing here can be lost: no lives, no rushing timers, no fail screen.
 * Each gives its Dew once a day, and you can always play again for fun.
 */
@Composable
fun PlayCard(game: GameEngine, modifier: Modifier = Modifier) {
    if (!game.enabled) return
    val palette = Lately.palette
    var open by remember { mutableStateOf<String?>(null) }
    val clock = com.lately.app.ui.theme.rememberSlowClock(24)
    LatelyCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text("Play", style = MaterialTheme.typography.titleMedium)
                Text("Gentle little games. No losing.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Games.forEachIndexed { index, g ->
                    val done = game.activityDone(g.id)
                    val color = palette.tone(parseHexColor(g.hex)).fill
                    Column(
                        Modifier
                            .weight(1f)
                            .semantics { contentDescription = "${g.title}. ${if (done) "Reward taken today" else "Earns ${g.reward} Dew"}" }
                            .bouncy(role = Role.Button, pressScale = 0.92f) { open = g.id }
                            .background(palette.surfaceHigh, RoundedCornerShape(20.dp))
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // The badges bob gently, each on its own beat.
                        Box(
                            Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    val b = sin(clock.value * 2.2f + index * 1.6f)
                                    translationY = -3.dp.toPx() * b
                                    rotationZ = 4f * b
                                }
                                .background(color, BlobShape(seed = g.id.length + 3)),
                            contentAlignment = Alignment.Center
                        ) { GlyphIcon(g.glyph, FaceInk, size = 24.dp, strokeWidth = 2.4f) }
                        Text(g.title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2)
                        if (done) Text("Played today", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
                        else DewAmount(g.reward, prefix = "+", coin = 14.dp, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
    when (open) {
        CATCH -> GameFrame("Petal catch", { open = null }) { PetalCatch(game) }
        MEMORY -> GameFrame("Mood memory", { open = null }) { MoodMemory(game) }
        ZEN -> GameFrame("Zen garden", { open = null }) { ZenGarden(game) }
    }
}

/** A full-screen frame with a title, a sound switch and a close button. */
@Composable
private fun GameFrame(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val palette = Lately.palette
    val prefs = LocalAppPrefs.current
    val soundOn = prefs?.bool(GAME_SOUND_KEY, true) ?: true
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .background(palette.bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                GlyphButton(if (soundOn) "sound" else "mute", if (soundOn) "Turn game sounds off" else "Turn game sounds on", {
                    prefs?.set(GAME_SOUND_KEY, !soundOn)
                })
                GlyphButton("close", "Close game", onClose)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }
}

/** Gives today's reward once (with a coin sound and confetti) and says what happened. */
@Composable
private fun EndPanel(game: GameEngine, id: String, reward: Int, line: String, sfx: (Sfx, Float, Float) -> Unit, onAgain: () -> Unit) {
    val palette = Lately.palette
    val gained = remember { game.completeActivity(id, reward) }
    LaunchedEffect(Unit) { if (gained) { delay(250); sfx(Sfx.COIN, 1f, 1f) } }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (gained) Confetti(cheerTones(palette), Modifier.size(300.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (gained) RewardPop(reward, line)
            else {
                Text("Nice one", style = MaterialTheme.typography.displayMedium)
                Text(line, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                Text("Today's Dew is already yours. Play as much as you like.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(6.dp))
            LatelyButton("Play again", onAgain, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** A number that pops each time it changes. */
@Composable
private fun PopText(text: String, modifier: Modifier = Modifier, color: Color = Lately.palette.ink) {
    val pop = remember { Animatable(1f) }
    val motion = rememberMotionEnabled()
    LaunchedEffect(text) { if (motion) { pop.snapTo(0.6f); pop.animateTo(1f, Motion.jelly()) } }
    Text(text, style = MaterialTheme.typography.titleMedium, color = color, modifier = modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
}

// ================================================================================================
// Petal catch
// ================================================================================================

private const val PETALS = 20

private class PetalSpec(val spawn: Float, val fall: Float, val xFrac: Float, val golden: Boolean, val dir: Float)

/**
 * Twenty petals flutter down. Slide the smiling bowl under them. Every catch pops with sparkles
 * and a sound that climbs in pitch as your combo grows. Golden petals are worth three and shake
 * the screen. Missing is fine: petals just fade into the grass.
 */
@Composable
private fun PetalCatch(game: GameEngine) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    val tick = rememberTick()
    val sfx = rememberSfx()
    val particles = remember { Particles() }
    val tones = remember(palette) {
        listOf("#F28BA8", "#FFD166", "#7DB4F5", "#A8D672", "#B79CF2", "#FF8A4C").map { palette.tone(parseHexColor(it)) }
    }
    var round by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(0) } // 0 ready, 1 playing, 2 done
    var startT by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    var height by remember { mutableFloatStateOf(1f) }
    var target by remember { mutableFloatStateOf(0.5f) }
    var bowl by remember { mutableFloatStateOf(0.5f) }
    var happyUntil by remember { mutableFloatStateOf(-1f) }
    var combo by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val squash = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val specs = remember(round) {
        List(PETALS) { i ->
            PetalSpec(0.6f + i * 0.85f + 0.3f * sin(i * 2.3f), 3.0f + 0.7f * sin(i * 1.7f), 0.1f + 0.8f * ((i * 0.618f + 0.13f) % 1f), i % 6 == 5, if (i % 2 == 0) 1f else -1f)
        }
    }
    val status = remember(round) { mutableStateListOf<Int>().apply { repeat(PETALS) { add(0) } } } // 0 falling, 1 caught, 2 missed
    val caught = status.count { it == 1 }

    fun xAt(i: Int, t: Float): Float = (specs[i].xFrac + 0.035f * sin(t * 2.1f + i)) * width
    fun yAt(i: Int, t: Float): Float = ((t - specs[i].spawn) / specs[i].fall) * height * 0.95f

    LaunchedEffect(phase, round) {
        if (phase != 1) return@LaunchedEffect
        startT = clock.value
        combo = 0; best = 0; score = 0
        while (status.any { it == 0 }) {
            withFrameNanos { }
            val now = clock.value
            val t = now - startT
            bowl += (target - bowl) * 0.3f
            for (i in 0 until PETALS) {
                if (status[i] != 0) continue
                val y = yAt(i, t)
                if (y < 0f) continue
                val x = xAt(i, t)
                val golden = specs[i].golden
                if (y >= height * 0.76f && y <= height * 0.9f && abs(x - bowl * width) < width * 0.17f) {
                    status[i] = 1
                    combo++
                    best = max(best, combo)
                    score += if (golden) 3 else 1
                    val c = tones[i % tones.size]
                    particles.burst(
                        x, y, now, if (golden) listOf(Color(0xFFFFE27A), Color.White, c.light) else listOf(c.fill, c.light, Color.White),
                        count = if (golden) 30 else 13, speed = if (golden) 620f else 440f, size = if (golden) 11f else 8f
                    )
                    sfx(if (golden) Sfx.GOLDEN else Sfx.CATCH, 1f + 0.05f * min(combo, 14), 1f)
                    tick()
                    happyUntil = now + 0.7f
                    launch { squash.snapTo(1f); squash.animateTo(0f, Motion.jelly()) }
                    if (golden) launch { shake.snapTo(1f); shake.animateTo(0f, Motion.jelly()) }
                } else if (y > height * 0.98f) {
                    status[i] = 2
                    if (combo >= 3) sfx(Sfx.MISS, 1f, 0.4f)
                    combo = 0
                }
            }
        }
        delay(700)
        sfx(Sfx.WIN, 1f, 0.9f)
        phase = 2
    }

    val skyTop = remember(palette) { lerp(palette.surface, Color(0xFF9CCBFF), if (palette.isDark) 0.28f else 0.5f) }
    val skyBottom = remember(palette) { lerp(palette.surface, Color(0xFFF7C6B0), if (palette.isDark) 0.18f else 0.45f) }
    val cloud = remember(palette) { if (palette.isDark) Color(0x33FFFFFF) else Color(0xAAFFFFFF) }
    val hillBack = remember(palette) { lerp(palette.surface, Color(0xFF8ED08F), if (palette.isDark) 0.35f else 0.7f) }
    val hillFront = remember(palette) { lerp(palette.surface, Color(0xFF5FB36A), if (palette.isDark) 0.4f else 0.75f) }

    Box(
        Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f); height = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { target = (it.x / size.width).coerceIn(0.1f, 0.9f) }) { change, _ ->
                    target = (change.position.x / size.width).coerceIn(0.1f, 0.9f)
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val now = clock.value
            val t = if (phase == 1) now - startT else 0f
            val shakeX = sin(now * 70f) * shake.value * 12.dp.toPx()
            translate(left = shakeX) {
                drawRect(Brush.verticalGradient(listOf(skyTop, skyBottom)))
                // Clouds drift across at different speeds.
                for (k in 0..2) {
                    val cx = ((now * (9f + 6f * k) + k * size.width * 0.45f) % (size.width * 1.5f)) - size.width * 0.25f
                    val cy = size.height * (0.1f + 0.09f * k)
                    val r = size.width * (0.07f - 0.01f * k)
                    drawCircle(cloud, r, Offset(cx, cy)); drawCircle(cloud, r * 0.8f, Offset(cx + r * 1.1f, cy + r * 0.2f)); drawCircle(cloud, r * 0.7f, Offset(cx - r * 1.0f, cy + r * 0.25f))
                }
                // Two rolling hills along the bottom.
                for ((layer, color) in listOf(hillBack to 0.86f, hillFront to 0.92f)) {
                    val path = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(0f, size.height * color)
                        val steps = 20
                        for (s in 0..steps) {
                            val x = size.width * s / steps
                            lineTo(x, size.height * color + sin(x / size.width * 5f + color * 9f) * size.height * 0.012f)
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path, layer)
                }

                // Petals: they flutter and spin as they fall. Golden ones glow.
                if (phase == 1) for (i in 0 until PETALS) {
                    if (status[i] != 0) continue
                    val y = yAt(i, t)
                    if (y < -40f) continue
                    val x = xAt(i, t)
                    val c = tones[i % tones.size]
                    val spec = specs[i]
                    val deg = sin(t * 2.6f + i) * 55f + spec.dir * t * 40f
                    if (spec.golden) {
                        val pulse = 0.5f + 0.5f * sin(t * 6f)
                        drawCircle(Color(0xFFFFE27A).copy(alpha = 0.25f + 0.2f * pulse), 30.dp.toPx() + 6.dp.toPx() * pulse, Offset(x, y))
                    }
                    val pc = if (spec.golden) Color(0xFFFFC94D) else c.fill
                    val pl = if (spec.golden) Color(0xFFFFF3B0) else c.light
                    rotate(deg, Offset(x, y)) {
                        drawOval(pc, Offset(x - 14.dp.toPx(), y - 8.5.dp.toPx()), Size(28.dp.toPx(), 17.dp.toPx()))
                        drawOval(pl.copy(alpha = 0.75f), Offset(x - 9.dp.toPx(), y - 5.5.dp.toPx()), Size(12.dp.toPx(), 5.dp.toPx()))
                        drawLine(pc.copy(alpha = 0.6f), Offset(x - 12.dp.toPx(), y), Offset(x + 12.dp.toPx(), y), strokeWidth = 1.2.dp.toPx())
                    }
                }

                // The bowl: a smiling half-circle that squashes on a catch and tilts as it moves.
                val bx = bowl * size.width
                val w = size.width * 0.3f
                val by = size.height * 0.86f
                val tilt = ((target - bowl) * size.width * 0.06f).coerceIn(-16f, 16f)
                withTransform({
                    rotate(tilt, Offset(bx, by + w * 0.3f))
                    scale(1f + 0.2f * squash.value, 1f - 0.25f * squash.value, Offset(bx, by + w * 0.3f))
                }) {
                    val rim = lerp(palette.accent, Color.Black, 0.2f)
                    val bowlPath = Path().apply {
                        moveTo(bx - w / 2f, by - 4.dp.toPx())
                        cubicTo(bx - w / 2f, by + w * 0.6f, bx + w / 2f, by + w * 0.6f, bx + w / 2f, by - 4.dp.toPx())
                        close()
                    }
                    drawPath(bowlPath, palette.accent)
                    drawRoundRect(rim, Offset(bx - w / 2f - 3.dp.toPx(), by - 9.dp.toPx()), Size(w + 6.dp.toPx(), 10.dp.toPx()), CornerRadius(5.dp.toPx()))
                    val happy = now < happyUntil
                    val ey = by + w * 0.17f
                    if (happy) {
                        for (s in listOf(-1f, 1f)) drawArc(palette.onAccent, 200f, 140f, false, Offset(bx + s * w * 0.17f - 6.dp.toPx(), ey - 4.dp.toPx()), Size(12.dp.toPx(), 10.dp.toPx()), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(palette.onAccent, 0f, 180f, true, Offset(bx - 7.dp.toPx(), ey + 6.dp.toPx()), Size(14.dp.toPx(), 12.dp.toPx()))
                    } else {
                        drawCircle(palette.onAccent, 2.8.dp.toPx(), Offset(bx - w * 0.17f, ey))
                        drawCircle(palette.onAccent, 2.8.dp.toPx(), Offset(bx + w * 0.17f, ey))
                        drawArc(palette.onAccent, 20f, 140f, false, Offset(bx - 6.dp.toPx(), ey + 2.dp.toPx()), Size(12.dp.toPx(), 9.dp.toPx()), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                drawParticles(particles, now)
            }
        }
        when (phase) {
            0 -> Column(
                Modifier.align(Alignment.Center).padding(24.dp).background(palette.surface.copy(alpha = 0.92f), RoundedCornerShape(24.dp)).padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Catch the petals", style = MaterialTheme.typography.headlineMedium)
                Text("Slide your finger to move the bowl. Golden petals are worth three. Missing is fine.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                LatelyButton("Start", { phase = 1 }, glyph = "check", modifier = Modifier.fillMaxWidth())
            }

            1 -> Row(Modifier.align(Alignment.TopCenter).padding(top = 14.dp, start = 16.dp, end = 16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.background(palette.surface.copy(alpha = 0.85f), CircleShape).padding(horizontal = 14.dp, vertical = 6.dp)) { PopText("Caught $caught") }
                Spacer(Modifier.weight(1f))
                if (combo >= 2) Box(Modifier.background(palette.accent, CircleShape).padding(horizontal = 14.dp, vertical = 6.dp)) {
                    PopText("Combo x$combo", color = palette.onAccent)
                }
            }

            else -> Box(Modifier.align(Alignment.Center).padding(24.dp).background(palette.surface.copy(alpha = 0.95f), RoundedCornerShape(24.dp)).padding(22.dp)) {
                val reward = (2 + score / 3).coerceAtMost(10)
                EndPanel(game, CATCH, reward, "$caught of $PETALS petals, best combo x$best.", sfx) { round++; phase = 0 }
            }
        }
    }
}

// ================================================================================================
// Mood memory
// ================================================================================================

/**
 * Six moods, twelve cards. Cards deal in with a bounce, flip with a click, shake when they miss
 * and burst when they match. Matching in a row raises the pitch of the chime.
 */
@Composable
private fun MoodMemory(game: GameEngine) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    var round by remember { mutableIntStateOf(0) }
    val deck = remember(round) { Mood.entries.shuffled().take(6).let { (it + it).shuffled() } }
    val up = remember(round) { mutableStateListOf<Int>() }
    val matched = remember(round) { mutableStateListOf<Int>() }
    val shakes = remember(round) { mutableStateListOf<Int>().apply { repeat(12) { add(0) } } }
    var moves by remember(round) { mutableIntStateOf(0) }
    var streak by remember(round) { mutableIntStateOf(0) }
    var bestStreak by remember(round) { mutableIntStateOf(0) }
    val tick = rememberTick()
    val sfx = rememberSfx()
    val finished = matched.size == deck.size

    LaunchedEffect(up.size, round) {
        if (up.size == 2) {
            moves++
            delay(750)
            val a = up[0]
            val b = up[1]
            if (deck[a] == deck[b]) {
                matched += listOf(a, b)
                streak++
                bestStreak = max(bestStreak, streak)
                sfx(Sfx.MATCH, 1f + 0.08f * min(streak, 8), 1f)
                tick()
                if (matched.size == deck.size) { delay(500); sfx(Sfx.WIN, 1f, 0.9f) }
            } else {
                streak = 0
                shakes[a] = shakes[a] + 1
                shakes[b] = shakes[b] + 1
                sfx(Sfx.MISS, 1f, 0.55f)
            }
            up.clear()
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                PopText(if (finished) "All matched" else "Pairs ${matched.size / 2} of 6")
                Text("Tries: $moves", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
            if (streak >= 2 && !finished) Box(Modifier.background(palette.accent, CircleShape).padding(horizontal = 14.dp, vertical = 6.dp)) {
                PopText("Streak x$streak", color = palette.onAccent)
            }
        }
        // A bar that fills as pairs are found.
        val progress by animateFloatAsState(matched.size / 12f, Motion.jelly(), label = "pairs")
        Canvas(Modifier.fillMaxWidth().height(10.dp)) {
            drawRoundRect(palette.surfaceHigh, Offset.Zero, size, CornerRadius(size.height / 2f))
            if (progress > 0.01f) drawRoundRect(palette.accent, Offset.Zero, Size(size.width * progress, size.height), CornerRadius(size.height / 2f))
        }
        if (!finished) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0 until 4) {
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (col in 0 until 3) {
                            val i = row * 3 + col
                            MemoryCard(
                                mood = deck[i], index = i, faceUp = i in up || i in matched, matched = i in matched,
                                shakeKey = shakes[i], clock = clock, round = round,
                                modifier = Modifier.weight(1f).fillMaxSize()
                            ) {
                                if (up.size < 2 && i !in up && i !in matched) {
                                    tick(); sfx(Sfx.FLIP, 1f + 0.1f * up.size, 0.9f); up += i
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val reward = when {
                    moves <= 8 -> 10
                    moves <= 12 -> 8
                    moves <= 16 -> 6
                    else -> 4
                }
                EndPanel(game, MEMORY, reward, "$moves tries, best streak x$bestStreak.", sfx) { round++ }
            }
        }
    }
}

@Composable
private fun MemoryCard(
    mood: Mood, index: Int, faceUp: Boolean, matched: Boolean, shakeKey: Int,
    clock: androidx.compose.runtime.State<Float>, round: Int, modifier: Modifier, onClick: () -> Unit
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, if (motion) Motion.soft() else snap(), label = "flip")
    val density = LocalDensity.current.density
    // Deal in: cards drop from above with a bounce, one after another.
    val appear = remember(round) { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(round) { if (motion) { delay(index * 55L); appear.animateTo(1f, Motion.jelly()) } }
    // A miss shakes both cards side to side.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) { if (shakeKey > 0 && motion) { shake.snapTo(1f); shake.animateTo(0f, Motion.jelly()) } }
    // A match pops the card and sends a ring and sparkles out of it.
    val pop = remember { Animatable(0f) }
    LaunchedEffect(matched) { if (matched && motion) { pop.snapTo(0f); pop.animateTo(1f, androidx.compose.animation.core.tween(650, easing = Motion.EaseOut)) } }
    val matchTone = remember(palette, mood) { palette.tone(parseHexColor(mood.hex)) }

    Box(
        modifier
            .semantics { contentDescription = if (faceUp) mood.label else "Hidden card" }
            .matchBurst(pop, matchTone.fill, matchTone.light)
            .graphicsLayer {
                val bob = if (matched) sin(clock.value * 3f + index) * 3.dp.toPx() else 0f
                rotationY = rotation
                cameraDistance = 14f * density
                translationX = sin(shake.value * 40f) * shake.value * 10.dp.toPx()
                translationY = (1f - appear.value) * -260.dp.toPx() + bob
                val s = appear.value.coerceIn(0f, 1.2f) * (1f + 0.16f * sin(pop.value * PI.toFloat()))
                scaleX = s; scaleY = s
                alpha = appear.value.coerceIn(0f, 1f)
            }
            .bouncy(role = Role.Button, pressScale = 0.94f, onClick = onClick)
            .background(if (rotation > 90f) palette.surface else palette.accent, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            Column(Modifier.graphicsLayer { rotationY = 180f }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MoodBadge(mood, 56.dp, selected = true)
                Text(mood.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        } else {
            GlyphIcon("spark", palette.onAccent, size = 28.dp, strokeWidth = 2.6f)
        }
    }
}

/** Draws the expanding ring and sparkles for a match behind the card. */
private fun Modifier.matchBurst(pop: Animatable<Float, androidx.compose.animation.core.AnimationVector1D>, fill: Color, light: Color): Modifier =
    this.drawBehind {
        val p = pop.value
        if (p <= 0.01f || p >= 0.99f) return@drawBehind
        val c = center
        val r = size.minDimension * (0.5f + 0.5f * p)
        drawCircle(fill.copy(alpha = 0.6f * (1f - p)), r, c, style = Stroke(4.dp.toPx() * (1f - p) + 1f))
        for (k in 0 until 8) {
            val a = (k * PI / 4).toFloat()
            val d = size.minDimension * (0.45f + 0.55f * p)
            val col = if (k % 2 == 0) fill else light
            drawCircle(col.copy(alpha = 1f - p), 5.dp.toPx() * (1f - 0.5f * p), Offset(c.x + cos(a) * d, c.y + sin(a) * d))
        }
    }

// ================================================================================================
// Zen garden
// ================================================================================================

private class Plant(val x: Float, val y: Float, val kind: Int, val colorIndex: Int, val bornAt: Float, val seed: Float)
private class RakeLine(val paths: List<Path>)

/** Resamples a finger path and builds three parallel grooves, like a three-tine rake. */
private fun buildRake(points: List<Offset>, spacing: Float): RakeLine {
    if (points.size < 2) return RakeLine(emptyList())
    val pts = ArrayList<Offset>()
    pts += points[0]
    var last = points[0]
    for (p in points.drop(1)) {
        val d = hypot(p.x - last.x, p.y - last.y)
        if (d >= 9f) { pts += p; last = p }
    }
    if (pts.size < 2) return RakeLine(emptyList())
    val paths = (-1..1).map { k ->
        Path().apply {
            pts.forEachIndexed { i, p ->
                val a = pts[max(i - 1, 0)]
                val b = pts[min(i + 1, pts.lastIndex)]
                val ang = atan2(b.y - a.y, b.x - a.x) + (PI / 2).toFloat()
                val o = Offset(p.x + cos(ang) * k * spacing, p.y + sin(ang) * k * spacing)
                if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
            }
        }
    }
    return RakeLine(paths)
}

/**
 * A little sand garden. Tap to plant a flower (three kinds, many colors) that springs up and
 * sways, drag to rake grooves with a three-tine rake. Butterflies arrive as the garden fills,
 * and petals and dust drift through the air. Five flowers earn the day's Dew.
 */
@Composable
private fun ZenGarden(game: GameEngine) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    val tick = rememberTick()
    val sfx = rememberSfx()
    val scope = rememberCoroutineScope()
    val particles = remember { Particles() }
    val tones = remember(palette) {
        listOf("#F28BA8", "#FFD166", "#7DB4F5", "#B79CF2", "#FF8A4C", "#8FDCBF", "#FF6B7A").map { palette.tone(parseHexColor(it)) }
    }
    val plants = remember { mutableStateListOf<Plant>() }
    val rakes = remember { mutableStateListOf<RakeLine>() }
    val history = remember { mutableStateListOf<Boolean>() } // true: a plant, false: a rake line
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var width by remember { mutableFloatStateOf(1f) }
    var height by remember { mutableFloatStateOf(1f) }
    var reward by remember { mutableStateOf(false) }
    var lastRakeSound by remember { mutableFloatStateOf(0f) }
    val rng = remember { Random(5) }

    // Sand and stone colors follow the theme.
    val sandTop = remember(palette) { if (palette.isDark) Color(0xFF4A402F) else Color(0xFFF3E4C4) }
    val sandBottom = remember(palette) { if (palette.isDark) Color(0xFF32291D) else Color(0xFFE2CBA0) }
    val groove = remember(palette) { if (palette.isDark) Color(0xFF241D13) else Color(0xFFB99A66) }
    val ridge = remember(palette) { if (palette.isDark) Color(0xFF6B5B40) else Color(0xFFFFF4D9) }
    val stoneBase = remember(palette) { if (palette.isDark) Color(0xFF7C766E) else Color(0xFFA29C92) }
    val stoneLight = remember(palette) { lerp(stoneBase, Color.White, 0.35f) }
    val stoneDark = remember(palette) { lerp(stoneBase, Color.Black, 0.35f) }
    val pebbles = remember { List(110) { Triple(rng.nextFloat(), rng.nextFloat(), rng.nextFloat()) } }
    val stones = remember { listOf(Triple(0.2f, 0.28f, 3), Triple(0.76f, 0.58f, 5), Triple(0.42f, 0.84f, 2)) }
    val motes = remember { List(16) { listOf(rng.nextFloat(), rng.nextFloat(), rng.nextFloat() * 6f, 0.4f + rng.nextFloat()) } }

    LaunchedEffect(plants.size >= 5) {
        if (plants.size >= 5 && game.completeActivity(ZEN, 6)) {
            reward = true
            val now = clock.value
            particles.burst(width / 2f, height * 0.35f, now, listOf(Color(0xFFFFE27A), Color.White) + tones.map { it.fill }, count = 40, speed = 720f, size = 11f)
            sfx(Sfx.WIN, 1f, 0.9f)
            delay(450)
            sfx(Sfx.COIN, 1f, 1f)
            delay(2800)
            reward = false
        }
    }

    fun plant(x: Float, y: Float, auto: Boolean = false) {
        if (plants.size >= 30) return
        val now = clock.value
        val kind = plants.size % 3
        val ci = (plants.size * 2 + (if (auto) 1 else 0)) % tones.size
        plants += Plant(x, y, kind, ci, now, rng.nextFloat() * 6f)
        history += true
        val c = tones[ci]
        particles.puff(x, y, now, groove, count = 8, spread = 150f, size = 5f)
        particles.burst(x, y - 20f, now, listOf(c.fill, c.light, Color.White), count = 9, speed = 300f, size = 7f)
        sfx(Sfx.PLANT, 0.85f + 0.5f * rng.nextFloat(), 1f)
        tick()
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                if (plants.size >= 5) "Your garden is growing" else "Tap to plant, drag to rake",
                style = MaterialTheme.typography.titleMedium, color = palette.inkSoft, modifier = Modifier.weight(1f)
            )
            // Five dots fill with flower colors as you plant.
            for (k in 0 until 5) {
                val filled = k < plants.size
                val dot by animateFloatAsState(if (filled) 1f else 0f, Motion.jelly(), label = "dot$k")
                Box(
                    Modifier
                        .size(14.dp)
                        .graphicsLayer { scaleX = 0.8f + 0.5f * dot; scaleY = 0.8f + 0.5f * dot }
                        .background(if (filled) tones[(k * 2) % tones.size].fill else palette.surfaceHigh, CircleShape)
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(28.dp))) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f); height = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) { detectTapGestures { plant(it.x, it.y) } }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { current = listOf(it) },
                            onDragEnd = {
                                if (current.size > 1) { rakes += buildRake(current, 7.dp.toPx()); history += false }
                                current = emptyList()
                            },
                            onDragCancel = { current = emptyList() }
                        ) { change, _ ->
                            current = current + change.position
                            val now = clock.value
                            if (now - lastRakeSound > 0.17f) {
                                lastRakeSound = now
                                sfx(Sfx.RAKE, 0.9f + 0.25f * rng.nextFloat(), 0.45f)
                                particles.puff(change.position.x, change.position.y, now, groove, count = 2, spread = 60f, size = 3.5f)
                            }
                        }
                    }
            ) {
                val now = clock.value
                // Sand, with a soft light from the top and tiny pebbles.
                drawRect(Brush.verticalGradient(listOf(sandTop, sandBottom)))
                pebbles.forEach { (fx, fy, fs) ->
                    drawCircle(groove.copy(alpha = 0.18f), (1f + 1.6f * fs).dp.toPx(), Offset(fx * size.width, fy * size.height))
                }
                // Stones with a few quiet rings around them.
                stones.forEach { (fx, fy, seed) ->
                    val c = Offset(fx * size.width, fy * size.height)
                    val r = size.width * (0.075f + 0.012f * seed)
                    for (ring in 1..3) {
                        val rr = r * (1.35f + 0.42f * ring)
                        drawCircle(groove.copy(alpha = 0.55f), rr, c, style = Stroke(2.6.dp.toPx()))
                        drawCircle(ridge.copy(alpha = 0.7f), rr, c.copy(y = c.y + 2.2.dp.toPx()), style = Stroke(1.3.dp.toPx()))
                    }
                }
                // Rake grooves: a dark channel with a light ridge beside it.
                fun drawRake(line: RakeLine) {
                    line.paths.forEach { path ->
                        drawPath(path, groove.copy(alpha = 0.3f), style = Stroke(7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(path, groove, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        translate(top = 2.2.dp.toPx()) { drawPath(path, ridge, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)) }
                    }
                }
                rakes.forEach { drawRake(it) }
                if (current.size > 1) drawRake(buildRake(current, 7.dp.toPx()))
                // Stone bodies sit on top of the lines, with a shadow, a shine and a rounded shape.
                stones.forEach { (fx, fy, seed) ->
                    val c = Offset(fx * size.width, fy * size.height)
                    val r = size.width * (0.075f + 0.012f * seed)
                    drawOval(Color.Black.copy(alpha = 0.22f), Offset(c.x - r * 1.05f, c.y + r * 0.55f), Size(r * 2.2f, r * 0.7f))
                    translate(c.x - r, c.y - r * 0.85f) {
                        drawPath(blobPath(r * 2f, r * 1.7f, seed, 0.09f), stoneBase)
                        drawOval(stoneLight.copy(alpha = 0.8f), Offset(r * 0.3f, r * 0.2f), Size(r * 0.85f, r * 0.42f))
                        drawArc(stoneDark.copy(alpha = 0.5f), 20f, 130f, false, Offset(r * 0.1f, r * 0.1f), Size(r * 1.8f, r * 1.5f), style = Stroke(r * 0.18f, cap = StrokeCap.Round))
                    }
                }
                // Flowers, ordered by height so nearer ones draw on top.
                plants.sortedBy { it.y }.forEach { f -> drawPlant(f, now, tones[f.colorIndex], palette.isDark) }
                // Butterflies join as the garden fills.
                val count = min(plants.size / 2, 5)
                for (j in 0 until count) {
                    val host = plants[(j * 2) % plants.size]
                    val bx = host.x + cos(now * 0.7f + j * 2.1f) * 70.dp.toPx()
                    val by = host.y - 70.dp.toPx() + sin(now * 1.1f + j * 1.7f) * 28.dp.toPx()
                    val flap = 0.3f + 0.7f * abs(sin(now * 11f + j))
                    val wing = tones[(j + 3) % tones.size]
                    for (s in listOf(-1f, 1f)) {
                        drawOval(wing.fill, Offset(bx + (if (s < 0) -9.dp.toPx() * flap else 0f), by - 7.dp.toPx()), Size(9.dp.toPx() * flap, 9.dp.toPx()))
                        drawOval(wing.light, Offset(bx + (if (s < 0) -7.dp.toPx() * flap else 0f), by + 1.dp.toPx()), Size(7.dp.toPx() * flap, 7.dp.toPx()))
                    }
                    drawLine(FaceInk, Offset(bx, by - 6.dp.toPx()), Offset(bx, by + 7.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                // Dust and petals drifting on the air.
                motes.forEach { m ->
                    val x = ((m[0] * size.width + now * 14f * m[3] + sin(now * 0.8f + m[2]) * 20f) % (size.width + 40f)) - 20f
                    val y = (m[1] * size.height + sin(now * 0.6f + m[2]) * 24f) % size.height
                    drawCircle(Color.White.copy(alpha = if (palette.isDark) 0.18f else 0.35f), (1.5f + 1.8f * m[3]).dp.toPx(), Offset(x, y))
                }
                drawParticles(particles, now, gravity = 700f)
            }
            if (reward) Box(Modifier.align(Alignment.TopCenter).padding(top = 18.dp).background(palette.surface.copy(alpha = 0.93f), RoundedCornerShape(24.dp)).padding(18.dp)) {
                RewardPop(6, "Your garden is blooming.")
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LatelyButton("Undo", {
                if (history.isNotEmpty()) {
                    if (history.removeAt(history.lastIndex)) { if (plants.isNotEmpty()) plants.removeAt(plants.lastIndex) }
                    else if (rakes.isNotEmpty()) rakes.removeAt(rakes.lastIndex)
                    sfx(Sfx.FLIP, 0.8f, 0.8f)
                }
            }, style = ButtonStyle.Soft, enabled = history.isNotEmpty(), modifier = Modifier.weight(1f))
            LatelyButton("Surprise", {
                scope.launch {
                    repeat(5) {
                        plant(width * (0.15f + 0.7f * rng.nextFloat()), height * (0.2f + 0.7f * rng.nextFloat()), auto = true)
                        delay(170)
                    }
                }
            }, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
            LatelyButton("Clear", { plants.clear(); rakes.clear(); history.clear(); current = emptyList() }, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
        }
    }
}

/** One flower: a ground shadow, a swaying stem with a leaf, and a head (daisy, tulip or bloom). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPlant(f: Plant, now: Float, tone: com.lately.app.ui.theme.AreaTone, dark: Boolean) {
    val age = ((now - f.bornAt) / 0.75f).coerceIn(0f, 1f)
    val grow = overshoot(age, 1.8f)
    val wind = sin(now * 1.3f + f.seed) * 5.dp.toPx() * grow
    val height = 50.dp.toPx() * grow
    val top = Offset(f.x + wind, f.y - height)
    val stem = if (dark) Color(0xFF63A56A) else Color(0xFF5E9E63)
    // Shadow on the sand.
    drawOval(Color.Black.copy(alpha = 0.16f * age), Offset(f.x - 12.dp.toPx() * grow, f.y - 3.dp.toPx()), Size(24.dp.toPx() * grow, 7.dp.toPx() * grow))
    // Curved stem and a leaf.
    val stemPath = Path().apply {
        moveTo(f.x, f.y)
        quadraticTo(f.x + wind * 0.2f - 6.dp.toPx() * grow, f.y - height * 0.55f, top.x, top.y)
    }
    drawPath(stemPath, stem, style = Stroke(3.2.dp.toPx(), cap = StrokeCap.Round))
    rotate(-30f, Offset(f.x, f.y - height * 0.4f)) {
        drawOval(stem, Offset(f.x, f.y - height * 0.4f - 4.dp.toPx()), Size(16.dp.toPx() * grow, 8.dp.toPx() * grow))
    }
    val r = 9.5.dp.toPx() * grow
    when (f.kind) {
        0 -> { // daisy: many slim petals around a golden center
            for (p in 0 until 10) {
                rotate(p * 36f + now * 6f, top) {
                    drawOval(tone.light, Offset(top.x - r * 0.28f, top.y - r * 1.75f), Size(r * 0.56f, r * 1.2f))
                    drawOval(tone.fill.copy(alpha = 0.55f), Offset(top.x - r * 0.28f, top.y - r * 1.2f), Size(r * 0.56f, r * 0.55f))
                }
            }
            drawCircle(Color(0xFFFFC94D), r * 0.75f, top)
            drawCircle(Color(0xFFE59B1E), r * 0.3f, top.copy(x = top.x - r * 0.15f, y = top.y - r * 0.15f))
        }

        1 -> { // tulip: a cup made of three petals
            val cup = Path().apply {
                moveTo(top.x - r, top.y - r * 0.2f)
                cubicTo(top.x - r * 1.05f, top.y + r * 1.1f, top.x + r * 1.05f, top.y + r * 1.1f, top.x + r, top.y - r * 0.2f)
                lineTo(top.x + r * 0.55f, top.y - r * 1.45f)
                lineTo(top.x + r * 0.1f, top.y - r * 0.55f)
                lineTo(top.x, top.y - r * 1.7f)
                lineTo(top.x - r * 0.1f, top.y - r * 0.55f)
                lineTo(top.x - r * 0.55f, top.y - r * 1.45f)
                close()
            }
            drawPath(cup, tone.fill)
            drawPath(Path().apply {
                moveTo(top.x, top.y - r * 1.7f); lineTo(top.x + r * 0.1f, top.y - r * 0.55f); lineTo(top.x - r * 0.1f, top.y - r * 0.55f); close()
            }, tone.light.copy(alpha = 0.85f))
        }

        else -> { // bloom: six round petals and a bright center
            for (p in 0 until 6) {
                val a = (p * PI / 3).toFloat() + now * 0.25f
                drawCircle(tone.fill, r * 0.78f, Offset(top.x + cos(a) * r * 0.95f, top.y + sin(a) * r * 0.95f))
                drawCircle(tone.light.copy(alpha = 0.6f), r * 0.32f, Offset(top.x + cos(a) * r * 1.05f - r * 0.12f, top.y + sin(a) * r * 1.05f - r * 0.12f))
            }
            drawCircle(Color(0xFFFFD166), r * 0.62f, top)
        }
    }
    // A ring of light as it opens.
    if (age < 1f) drawCircle(tone.light.copy(alpha = 1f - age), r * (1.6f + 2.4f * age), top, style = Stroke(2.dp.toPx()))
}

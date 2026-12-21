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
    GameInfo(ZEN, "pencil", "#8FDCBF", "Zen doodle", 6)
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
        ZEN -> GameFrame("Zen doodle", { open = null }) { DoodlePad(game) }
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

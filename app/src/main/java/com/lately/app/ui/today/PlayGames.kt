package com.lately.app.ui.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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
import com.lately.app.domain.Mood
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.checkin.Confetti
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.DewAmount
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberTick
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private const val CATCH = "game_catch"
private const val MEMORY = "game_memory"
private const val ZEN = "game_zen"

private data class GameInfo(val id: String, val glyph: String, val hex: String, val title: String, val hint: String, val reward: Int)

private val Games = listOf(
    GameInfo(CATCH, "leaf", "#F28BA8", "Petal catch", "Drag the bowl to catch falling petals", 10),
    GameInfo(MEMORY, "today", "#8EC5FF", "Mood memory", "Match the faces", 10),
    GameInfo(ZEN, "sun", "#8FDCBF", "Zen garden", "Plant five flowers and rake the sand", 6)
)

/**
 * Three calm mini-games. Nothing here can be lost: no lives, no timers that rush you, no fail
 * screen. Each one gives its Dew once a day, and you can always play again for fun.
 */
@Composable
fun PlayCard(game: GameEngine, modifier: Modifier = Modifier) {
    if (!game.enabled) return
    val palette = Lately.palette
    var open by remember { mutableStateOf<String?>(null) }
    LatelyCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text("Play", style = MaterialTheme.typography.titleMedium)
                Text("Gentle little games. No losing.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Games.forEach { g ->
                    val done = game.activityDone(g.id)
                    val color = palette.tone(parseHexColor(g.hex)).fill
                    Column(
                        Modifier
                            .weight(1f)
                            .semantics { contentDescription = "${g.title}. ${if (done) "Reward taken today" else "Earns ${g.reward} Dew"}" }
                            .bouncy(role = Role.Button, pressScale = 0.94f) { open = g.id }
                            .background(palette.surfaceHigh, RoundedCornerShape(20.dp))
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(Modifier.size(48.dp).background(color, BlobShape(seed = g.id.length + 3)), contentAlignment = Alignment.Center) {
                            GlyphIcon(g.glyph, FaceInk, size = 24.dp, strokeWidth = 2.4f)
                        }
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

/** A full-screen frame with a title and a close button. */
@Composable
private fun GameFrame(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    val palette = Lately.palette
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .background(palette.bg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                GlyphButton("close", "Close game", onClose)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
    }
}

/** Gives today's reward once, and says what happened. */
@Composable
private fun EndPanel(game: GameEngine, id: String, reward: Int, line: String, onAgain: () -> Unit) {
    val palette = Lately.palette
    val gained = remember { game.completeActivity(id, reward) }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (gained) Confetti(cheerTones(palette), Modifier.size(280.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (gained) RewardPop(reward, line)
            else {
                Text("Nice one", style = MaterialTheme.typography.displayMedium)
                Text("You already took today's Dew from this game. Play as much as you like.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(6.dp))
            LatelyButton("Play again", onAgain, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}

// ---- Petal catch ---------------------------------------------------------------------------

private const val PETALS = 20
private const val FALL_SECONDS = 3.4f

/**
 * Twenty petals drift down. Drag the smiling bowl under them. Petals you miss just fade away,
 * and the reward is 2 Dew plus one for every three caught, up to 10.
 */
@Composable
private fun PetalCatch(game: GameEngine) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    val tick = rememberTick()
    val tones = remember(palette) {
        listOf("#F28BA8", "#FFD166", "#7DB4F5", "#A8D672", "#B79CF2", "#FF8A4C").map { palette.tone(parseHexColor(it)) }
    }
    var round by remember { mutableIntStateOf(0) }
    var phase by remember { mutableIntStateOf(0) } // 0 ready, 1 playing, 2 done
    var startT by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    var height by remember { mutableFloatStateOf(1f) }
    var bowl by remember { mutableFloatStateOf(0.5f) }
    val status = remember(round) { mutableStateListOf<Int>().apply { repeat(PETALS) { add(0) } } } // 0 falling, 1 caught, 2 missed
    val pops = remember(round) { mutableStateListOf<Triple<Float, Float, Float>>() }
    val caught = status.count { it == 1 }

    fun spawn(i: Int) = 0.6f + i * 0.95f
    fun xAt(i: Int, t: Float): Float {
        val base = 0.1f + 0.8f * ((i * 0.618f) % 1f)
        return (base + 0.03f * sin(t * 2f + i)) * width
    }
    fun yAt(i: Int, t: Float): Float = ((t - spawn(i)) / FALL_SECONDS) * height * 0.94f

    LaunchedEffect(phase, round) {
        if (phase != 1) return@LaunchedEffect
        startT = clock.value
        while (status.any { it == 0 }) {
            androidx.compose.runtime.withFrameNanos { }
            val t = clock.value - startT
            for (i in 0 until PETALS) {
                if (status[i] != 0) continue
                val y = yAt(i, t)
                if (y < 0f) continue
                val x = xAt(i, t)
                if (y >= height * 0.8f && y <= height * 0.92f && abs(x - bowl * width) < width * 0.15f) {
                    status[i] = 1
                    pops += Triple(x, y, t)
                    tick()
                } else if (y > height) status[i] = 2
            }
        }
        delay(500)
        phase = 2
    }

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f); height = it.height.toFloat().coerceAtLeast(1f) }
            .background(palette.surface, RoundedCornerShape(28.dp))
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { bowl = (it.x / size.width).coerceIn(0.1f, 0.9f) }) { change, _ ->
                    bowl = (change.position.x / size.width).coerceIn(0.1f, 0.9f)
                }
            }
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val t = if (phase == 1) clock.value - startT else 0f
            for (i in 0 until PETALS) {
                if (status[i] != 0 || phase != 1) continue
                val y = yAt(i, t)
                if (y < -40f) continue
                val x = xAt(i, t)
                val c = tones[i % tones.size]
                rotate(sin(t * 1.5f + i) * 40f + i * 20f, Offset(x, y)) {
                    drawOval(c.fill, Offset(x - 13.dp.toPx(), y - 8.dp.toPx()), Size(26.dp.toPx(), 16.dp.toPx()))
                    drawOval(c.light.copy(alpha = 0.7f), Offset(x - 8.dp.toPx(), y - 5.dp.toPx()), Size(10.dp.toPx(), 5.dp.toPx()))
                }
            }
            pops.forEach { (x, y, at) ->
                val f = ((t - at) / 0.4f).coerceIn(0f, 1f)
                if (f < 1f) drawCircle(palette.accent.copy(alpha = 1f - f), 18.dp.toPx() + 30.dp.toPx() * f, Offset(x, y), style = Stroke(3.dp.toPx()))
            }
            // The bowl: a smiling half-circle that squashes a touch when it catches something.
            val bx = bowl * size.width
            val by = size.height * 0.86f
            val w = size.width * 0.28f
            val bowlPath = Path().apply {
                moveTo(bx - w / 2f, by - 6.dp.toPx())
                cubicTo(bx - w / 2f, by + w * 0.55f, bx + w / 2f, by + w * 0.55f, bx + w / 2f, by - 6.dp.toPx())
                close()
            }
            drawPath(bowlPath, palette.accent)
            drawCircle(FaceInk, 2.6.dp.toPx(), Offset(bx - w * 0.16f, by + w * 0.16f))
            drawCircle(FaceInk, 2.6.dp.toPx(), Offset(bx + w * 0.16f, by + w * 0.16f))
            drawArc(FaceInk, 20f, 140f, false, Offset(bx - w * 0.09f, by + w * 0.12f), Size(w * 0.18f, w * 0.14f), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        }
        when (phase) {
            0 -> Column(
                Modifier.align(Alignment.Center).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Catch the petals", style = MaterialTheme.typography.headlineMedium)
                Text("Slide your finger left and right to move the bowl. Missing is fine.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                LatelyButton("Start", { phase = 1 }, glyph = "check", modifier = Modifier.fillMaxWidth())
            }
            1 -> Text(
                "Caught $caught",
                style = MaterialTheme.typography.titleMedium, color = palette.inkSoft,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp)
            )
            else -> Box(Modifier.align(Alignment.Center).padding(24.dp)) {
                val reward = (2 + caught / 3).coerceAtMost(10)
                EndPanel(game, CATCH, reward, "You caught $caught of $PETALS petals.") { round++; phase = 0 }
            }
        }
    }
}

// ---- Mood memory ---------------------------------------------------------------------------

/** Six moods, twelve cards. Flip two at a time and match the faces. The reward shrinks only a little with more tries. */
@Composable
private fun MoodMemory(game: GameEngine) {
    val palette = Lately.palette
    var round by remember { mutableIntStateOf(0) }
    val deck = remember(round) { Mood.entries.shuffled().take(6).let { (it + it).shuffled() } }
    val up = remember(round) { mutableStateListOf<Int>() }
    val matched = remember(round) { mutableStateListOf<Int>() }
    var moves by remember(round) { mutableIntStateOf(0) }
    val tick = rememberTick()
    val finished = matched.size == deck.size

    LaunchedEffect(up.size, round) {
        if (up.size == 2) {
            moves++
            delay(800)
            if (deck[up[0]] == deck[up[1]]) matched += listOf(up[0], up[1])
            up.clear()
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            if (finished) "All matched in $moves tries" else "Tries: $moves   Pairs: ${matched.size / 2} of 6",
            style = MaterialTheme.typography.titleMedium, color = palette.inkSoft
        )
        if (!finished) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (row in 0 until 4) {
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (col in 0 until 3) {
                            val i = row * 3 + col
                            MemoryCard(
                                mood = deck[i], faceUp = i in up || i in matched, done = i in matched,
                                modifier = Modifier.weight(1f).fillMaxSize()
                            ) {
                                if (up.size < 2 && i !in up && i !in matched) { tick(); up += i }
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
                EndPanel(game, MEMORY, reward, "Sharp eyes!") { round++ }
            }
        }
    }
}

@Composable
private fun MemoryCard(mood: Mood, faceUp: Boolean, done: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val rotation by animateFloatAsState(if (faceUp) 180f else 0f, if (motion) Motion.soft() else androidx.compose.animation.core.snap(), label = "flip")
    val density = LocalDensity.current.density
    Box(
        modifier
            .semantics { contentDescription = if (faceUp) mood.label else "Hidden card" }
            .bouncy(role = Role.Button, pressScale = 0.95f, onClick = onClick)
            .graphicsLayer { rotationY = rotation; cameraDistance = 14f * density; alpha = if (done) 0.55f else 1f }
            .background(if (rotation > 90f) palette.surface else palette.accent, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (rotation > 90f) {
            // The front is drawn mirrored by the flip, so turn it back.
            Column(Modifier.graphicsLayer { rotationY = 180f }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MoodBadge(mood, 56.dp, selected = true)
                Text(mood.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        } else {
            GlyphIcon("spark", palette.onAccent, size = 28.dp, strokeWidth = 2.6f)
        }
    }
}

// ---- Zen garden ----------------------------------------------------------------------------

private data class Planted(val x: Float, val y: Float, val colorIndex: Int, val bornAt: Float, val sway: Float)

/**
 * A patch of sand. Tap to plant a flower that grows with a little bounce, drag to rake lines
 * in the sand. Planting five flowers earns the day's reward.
 */
@Composable
private fun ZenGarden(game: GameEngine) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    val tick = rememberTick()
    val tones = remember(palette) {
        listOf("#F28BA8", "#FFD166", "#7DB4F5", "#B79CF2", "#FF8A4C", "#8FDCBF").map { palette.tone(parseHexColor(it)) }
    }
    val flowers = remember { mutableStateListOf<Planted>() }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var reward by remember { mutableStateOf(false) }
    LaunchedEffect(flowers.size >= 5) {
        // Five flowers earns the day's Dew once; the cheer shows for a moment, then goes away.
        if (flowers.size >= 5 && game.completeActivity(ZEN, 6)) {
            reward = true
            delay(2800)
            reward = false
        }
    }
    val sand = remember(palette) { if (palette.isDark) Color(0xFF3A3326) else Color(0xFFEAD9B8) }
    val line = remember(palette) { if (palette.isDark) Color(0xFF574C38) else Color(0xFFCDB88E) }
    val rakeShine = remember(palette) { if (palette.isDark) Color(0xFF6A5C44) else Color(0xFFF5E8CC) }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            if (flowers.size >= 5) "Lovely. ${flowers.size} planted" else "Planted ${flowers.size} of 5. Tap to plant, drag to rake.",
            style = MaterialTheme.typography.titleMedium, color = palette.inkSoft
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Canvas(
                Modifier
                    .fillMaxSize()
                    .background(sand, RoundedCornerShape(28.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { tap ->
                            if (flowers.size < 40) {
                                tick()
                                flowers += Planted(tap.x, tap.y, flowers.size % tones.size, clock.value, flowers.size * 1.3f)
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { current = listOf(it) },
                            onDragEnd = { if (current.size > 1) strokes += listOf(current); current = emptyList() },
                            onDragCancel = { current = emptyList() }
                        ) { change, _ -> current = current + change.position }
                    }
            ) {
                val t = clock.value
                fun rake(points: List<Offset>) {
                    if (points.size < 2) return
                    val path = Path().apply { moveTo(points[0].x, points[0].y); points.drop(1).forEach { lineTo(it.x, it.y) } }
                    for (k in -1..1) {
                        val off = Offset(0f, k * 7.dp.toPx())
                        translate(off.x, off.y) {
                            drawPath(path, line, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                            translate(0f, 2.dp.toPx()) {
                                drawPath(path, rakeShine, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                        }
                    }
                }
                strokes.forEach { rake(it) }
                rake(current)
                flowers.forEachIndexed { i, f ->
                    val age = ((t - f.bornAt) / 0.7f).coerceIn(0f, 1f)
                    val grow = com.lately.app.ui.theme.overshoot(age)
                    val c = tones[f.colorIndex]
                    val sway = sin(t * 1.4f + f.sway) * 4.dp.toPx() * grow
                    val h = 46.dp.toPx() * grow
                    val top = Offset(f.x + sway, f.y - h)
                    drawLine(Color(0xFF6BAF6E), Offset(f.x, f.y), top, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                    drawOval(Color(0xFF6BAF6E), Offset(f.x + 1.dp.toPx(), f.y - h * 0.5f - 5.dp.toPx()), Size(14.dp.toPx() * grow, 7.dp.toPx() * grow))
                    val pr = 9.dp.toPx() * grow
                    for (p in 0 until 6) {
                        val a = (p * PI / 3).toFloat() + t * 0.2f
                        drawCircle(c.fill, pr, Offset(top.x + cos(a) * pr * 1.15f, top.y + sin(a) * pr * 1.15f))
                    }
                    drawCircle(Color(0xFFFFD166), pr * 0.75f, top)
                    // A short burst of sparkles when it first blooms.
                    if (age < 1f) drawCircle(c.light.copy(alpha = 1f - age), pr * (1.5f + 2.2f * age), top, style = Stroke(2.dp.toPx()))
                }
            }
            if (reward) Box(Modifier.align(Alignment.TopCenter).padding(top = 20.dp)) { RewardPop(6, "Your garden is blooming.") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LatelyButton("Clear", { flowers.clear(); strokes.clear(); current = emptyList() }, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
        }
    }
}

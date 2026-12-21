package com.lately.app.ui.today

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lately.app.data.GameEngine
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.checkin.Confetti
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.DewAmount
import com.lately.app.ui.components.DewCoin
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberTick
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private data class Little(val id: String, val glyph: String, val hex: String, val title: String, val hint: String, val reward: Int)

private const val PET = "pet"
private const val GIFT = "gift"
private const val GOOD = "good"
private const val BUBBLES = "bubbles"

/**
 * Four tiny daily activities that earn Dew. Each takes a few seconds, and each can be done once a
 * day. Petting is done on Blossom itself; the others open a small playful dialog.
 */
@Composable
fun LittleThingsCard(game: GameEngine, modifier: Modifier = Modifier) {
    if (!game.enabled) return
    val palette = Lately.palette
    val items = listOf(
        Little(GIFT, "spark", "#FFCB45", "Daily gift", "Open today's surprise", game.giftAmount()),
        Little(PET, "heart", "#F28BA8", "Pet Blossom", "Hold Blossom's face for two seconds", 5),
        Little(GOOD, "pencil", "#8FDCBF", "One good thing", "Write one nice thing about today", 8),
        Little(BUBBLES, "pulse", "#8EC5FF", "Pop the bubbles", "Pop eight bubbles, just for fun", 6)
    )
    var open by remember { mutableStateOf<String?>(null) }

    LatelyCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Little things", style = MaterialTheme.typography.titleMedium)
                    Text("Tiny moments that earn Dew", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
                val left = items.count { !game.activityDone(it.id) }
                Text(if (left == 0) "All done" else "$left left", style = MaterialTheme.typography.labelLarge, color = palette.inkSoft)
            }
            items.forEach { item ->
                LittleRow(item, game.activityDone(item.id)) { if (item.id != PET) open = item.id }
            }
        }
    }

    when (open) {
        GIFT -> GiftDialog(game.giftAmount(), onDone = { game.completeActivity(GIFT, game.giftAmount()) }, onClose = { open = null })
        GOOD -> GoodThingDialog(game, onClose = { open = null })
        BUBBLES -> BubbleDialog(onDone = { game.completeActivity(BUBBLES, 6) }, onClose = { open = null })
        else -> Unit
    }
}

@Composable
private fun LittleRow(item: Little, done: Boolean, onClick: () -> Unit) {
    val palette = Lately.palette
    val color = palette.tone(parseHexColor(item.hex)).fill
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (!done) Modifier.bouncy(pressScale = 0.97f, onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(40.dp).background(if (done) palette.surfaceHigh else color, BlobShape(seed = item.id.length + 4)),
            contentAlignment = Alignment.Center
        ) { GlyphIcon(if (done) "check" else item.glyph, if (done) palette.inkSoft else FaceInk, size = 20.dp, strokeWidth = 2.4f) }
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = if (done) palette.inkSoft else palette.ink)
            Text(item.hint, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft, maxLines = 2)
        }
        if (done) Text("Done", style = MaterialTheme.typography.labelLarge, color = palette.inkSoft)
        else DewAmount(item.reward, prefix = "+", coin = 18.dp)
    }
}

/** A shared frame for the little dialogs. */
@Composable
private fun LittleDialog(onClose: () -> Unit, content: @Composable () -> Unit) {
    val palette = Lately.palette
    Dialog(onDismissRequest = onClose) {
        Box(Modifier.fillMaxWidth().background(palette.surface, CardShape).padding(22.dp), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/** Reward line that pops in: coin, "+N", and a short cheer. */
@Composable
internal fun RewardPop(amount: Int, cheer: String) {
    val motion = rememberMotionEnabled()
    val pop = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { if (motion) pop.animateTo(1f, Motion.jelly()) }
    Column(
        Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value; alpha = pop.value.coerceIn(0f, 1f) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DewAmount(amount, prefix = "+", coin = 34.dp, style = MaterialTheme.typography.displayMedium)
        Text(cheer, style = MaterialTheme.typography.bodyLarge, color = Lately.palette.inkSoft, textAlign = TextAlign.Center)
    }
}

internal fun cheerTones(palette: com.lately.app.ui.theme.LatelyPalette) =
    listOf("#FFCB45", "#F28BA8", "#8FDCBF", "#8EC5FF", "#B79CF2").map { palette.tone(parseHexColor(it)) }

@Composable
private fun GiftDialog(amount: Int, onDone: () -> Unit, onClose: () -> Unit) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val tick = rememberTick()
    val scope = rememberCoroutineScope()
    var opened by remember { mutableStateOf(false) }
    val wiggle = remember { Animatable(0f) }
    val lid = remember { Animatable(0f) }
    val clock = rememberFlowClock()
    LittleDialog(onClose) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(if (opened) "A gift for you!" else "Tap the box", style = MaterialTheme.typography.headlineSmall)
            Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
                if (opened) Confetti(cheerTones(palette), Modifier.size(240.dp))
                Canvas(
                    Modifier
                        .size(150.dp)
                        .bouncy(enabled = !opened, pressScale = 0.92f) {
                            tick()
                            scope.launch {
                                if (motion) {
                                    // Anticipation: a quick shake, then the lid flies off.
                                    wiggle.animateTo(0f, Motion.jelly(), initialVelocity = 30f)
                                    lid.animateTo(1f, tween(380, easing = Motion.EaseOut))
                                } else lid.snapTo(1f)
                                opened = true
                                onDone()
                            }
                        }
                ) {
                    val w = size.width
                    val idle = if (!opened && motion) sin(clock.value * 3f) * 2.5f else 0f
                    val rot = wiggle.value * 8f + idle
                    val body = palette.tone(parseHexColor("#F28BA8")).fill
                    val ribbon = palette.tone(parseHexColor("#FFCB45")).fill
                    rotate(rot, Offset(w / 2f, w * 0.9f)) {
                        drawRoundRect(body, Offset(w * 0.18f, w * 0.42f), androidx.compose.ui.geometry.Size(w * 0.64f, w * 0.48f), androidx.compose.ui.geometry.CornerRadius(w * 0.06f))
                        drawRect(ribbon, Offset(w * 0.45f, w * 0.42f), androidx.compose.ui.geometry.Size(w * 0.1f, w * 0.48f))
                        val lift = lid.value
                        translate(top = -w * 0.35f * lift) {
                            rotate(-25f * lift, Offset(w * 0.2f, w * 0.38f)) {
                                drawRoundRect(body, Offset(w * 0.12f, w * 0.3f), androidx.compose.ui.geometry.Size(w * 0.76f, w * 0.16f), androidx.compose.ui.geometry.CornerRadius(w * 0.05f))
                                drawRect(ribbon, Offset(w * 0.45f, w * 0.3f), androidx.compose.ui.geometry.Size(w * 0.1f, w * 0.16f))
                                drawCircle(ribbon, w * 0.07f, Offset(w * 0.42f, w * 0.27f))
                                drawCircle(ribbon, w * 0.07f, Offset(w * 0.58f, w * 0.27f))
                            }
                        }
                    }
                }
                if (opened) Box(Modifier.align(Alignment.TopCenter)) { DewCoinRise() }
            }
            if (opened) RewardPop(amount, "See you tomorrow for another one.")
            LatelyButton(if (opened) "Yay" else "Later", onClose, style = if (opened) ButtonStyle.Primary else ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** A coin that jumps out of the box and settles. */
@Composable
private fun DewCoinRise() {
    val motion = rememberMotionEnabled()
    val rise = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) { if (motion) rise.animateTo(1f, Motion.jelly()) }
    Box(Modifier.graphicsLayer { translationY = (1f - rise.value) * 60.dp.toPx(); rotationY = rise.value * 360f }) {
        DewCoin(44.dp)
    }
}

@Composable
private fun GoodThingDialog(game: GameEngine, onClose: () -> Unit) {
    val palette = Lately.palette
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    LittleDialog(onClose) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (!saved) {
                Text("One good thing", style = MaterialTheme.typography.headlineSmall)
                Text("Big or tiny. A warm drink counts.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                LatelyTextField(value = text, onValueChange = { text = it.take(140) }, placeholder = "Today I liked...")
                LatelyButton(
                    "Save it", enabled = text.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            game.saveGoodThing(text)
                            game.completeActivity(GOOD, 8)
                            saved = true
                        }
                    }
                )
                LatelyButton("Later", onClose, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
            } else {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Confetti(cheerTones(palette), Modifier.size(240.dp))
                    RewardPop(8, "Saved in your journal too.")
                }
                LatelyButton("Lovely", onClose, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

private data class Bubble(val x: Float, val speed: Float, val phase: Float, val size: Float, val hex: String)

/** Eight bubbles float up and wobble. Tap them to pop. Popping all eight earns the reward. */
@Composable
private fun BubbleDialog(onDone: () -> Unit, onClose: () -> Unit) {
    val palette = Lately.palette
    val tick = rememberTick()
    val clock = rememberFlowClock(running = true)
    val bubbles = remember {
        val hexes = listOf("#8EC5FF", "#F28BA8", "#8FDCBF", "#FFCB45", "#B79CF2", "#3FC1C9", "#FF8A4C", "#E08CF0")
        List(8) { i -> Bubble(0.1f + 0.8f * ((i * 37) % 100) / 100f, 0.06f + 0.03f * (i % 3), i * 0.13f, 0.07f + 0.025f * (i % 3), hexes[i]) }
    }
    val popped = remember { mutableStateListOf<Int>() }
    val popAt = remember { mutableStateListOf<Pair<Offset, Float>>() }
    var finished by remember { mutableStateOf(false) }

    fun position(i: Int, w: Float, h: Float, t: Float): Offset {
        val b = bubbles[i]
        val y = h * (1.1f - ((t * b.speed + b.phase) % 1.2f))
        val x = w * b.x + sin(t * 2f + i) * w * 0.04f
        return Offset(x, y)
    }

    LittleDialog(onClose) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (finished) "All popped!" else "Pop the bubbles", style = MaterialTheme.typography.headlineSmall)
            Text("${popped.size} of 8", style = MaterialTheme.typography.labelLarge, color = palette.inkSoft)
            Box(Modifier.fillMaxWidth().height(300.dp).background(palette.surfaceHigh, CardShape), contentAlignment = Alignment.Center) {
                if (finished) {
                    Confetti(cheerTones(palette), Modifier.size(260.dp))
                    RewardPop(6, "That was satisfying.")
                } else {
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val t = clock.value
                                    val hit = bubbles.indices.firstOrNull { i ->
                                        i !in popped && (position(i, w, h, t) - tap).getDistance() < w * bubbles[i].size * 1.4f
                                    }
                                    if (hit != null) {
                                        tick()
                                        popped += hit
                                        popAt += position(hit, w, h, t) to t
                                        if (popped.size == bubbles.size) {
                                            finished = true
                                            onDone()
                                        }
                                    }
                                }
                            }
                    ) {
                        val t = clock.value
                        bubbles.forEachIndexed { i, b ->
                            if (i in popped) return@forEachIndexed
                            val pos = position(i, size.width, size.height, t)
                            val r = size.width * b.size * (1f + 0.06f * sin(t * 5f + i))
                            val c = palette.tone(parseHexColor(b.hex))
                            drawCircle(c.fill.copy(alpha = 0.35f), r, pos)
                            drawCircle(c.fill, r, pos, style = Stroke(r * 0.12f))
                            drawCircle(c.light.copy(alpha = 0.9f), r * 0.2f, Offset(pos.x - r * 0.38f, pos.y - r * 0.38f))
                        }
                        // A ring that grows and fades where a bubble popped.
                        popAt.forEach { (pos, at) ->
                            val f = ((t - at) / 0.35f).coerceIn(0f, 1f)
                            if (f < 1f) drawCircle(palette.ink.copy(alpha = 0.5f * (1f - f)), size.width * (0.05f + 0.08f * f), pos, style = Stroke(size.width * 0.01f))
                        }
                    }
                }
            }
            LatelyButton(if (finished) "Done" else "Later", onClose, style = if (finished) ButtonStyle.Primary else ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}

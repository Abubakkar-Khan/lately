package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.CheekPink
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FaceKind
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LocalFlowerLook
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.PetalScheme
import com.lately.app.ui.theme.PetalSchemes
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberTick
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private const val TwoPi = (2 * PI).toFloat()

/** Which blooms already played in this app session, so they happen once, not on every visit. */
private object BloomHistory {
    val played = mutableSetOf<String>()
}

private class PetalAnim(
    val level: Animatable<Float, AnimationVector1D>,
    val lift: State<Float>,
    val wiggle: Animatable<Float, AnimationVector1D>
)

/**
 * Blossom, the companion: a cat with a lion's mane. One mane petal per life area, with small
 * tufts in between. A petal never grows or shrinks; how much time an area got fills it.
 * The face and ears mirror today's mood, or the overall level when no mood was picked.
 *
 * Alive: ears twitch, whiskers wiggle, it blinks, yawns now and then, looks where you tap,
 * purrs when you hold the face, and sleeps at night. A spin turns only the mane; the face stays.
 *
 * Everything that moves is a transform or a number read at draw time, and shapes are built once
 * per size, so ten petals stay smooth.
 *
 * @param bloomKey the bloom plays the first time this key is seen in a session; null never blooms.
 * @param spinKey raise this to spin the mane; it lands on one petal and reports it.
 */
@Composable
fun LatelyFlower(
    petals: List<PetalData>,
    expression: FaceExpression,
    modifier: Modifier = Modifier,
    bloomKey: String? = null,
    selectedAreaId: String? = null,
    celebrateKey: Any? = null,
    hopOnAppear: Boolean = false,
    sleepy: Boolean = false,
    ambient: Boolean = true,
    spinKey: Int = 0,
    dizzyKey: Int = 0,
    pull: () -> Float = { 0f },
    onSpinResult: ((String) -> Unit)? = null,
    look: FlowerLook = LocalFlowerLook.current,
    onPetalClick: ((String) -> Unit)? = null
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val scope = rememberCoroutineScope()
    val tick = rememberTick()

    // Bloom plays once per key per session.
    val playBloom = motion && bloomKey != null && bloomKey !in BloomHistory.played
    val bloom = remember { Animatable(if (playBloom) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (playBloom) {
            bloom.animateTo(1f, tween(Motion.Bloom, easing = LinearEasing))
            BloomHistory.played += bloomKey!!
        }
    }

    val anims = petals.map { petal ->
        key(petal.area.id) {
            val target = petal.score / 5f
            val level = remember { Animatable(if (playBloom) 0f else target) }
            val first = remember { booleanArrayOf(true) }
            LaunchedEffect(target, motion) {
                if (!motion) {
                    level.snapTo(target)
                } else {
                    // One shared delay so every petal fills together once the bloom has opened.
                    if (first[0] && playBloom) delay(500)
                    first[0] = false
                    level.animateTo(target, Motion.fill())
                }
            }
            val lift = animateFloatAsState(
                if (petal.area.id == selectedAreaId) 1f else 0f,
                if (motion) Motion.soft() else snap(),
                label = "lift"
            )
            PetalAnim(level, lift, remember { Animatable(0f) })
        }
    }

    val poke = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
    val spin = remember { Animatable(0f) }
    val gaze = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val dizzy = remember { Animatable(0f) }
    val burst = remember { Animatable(0f) }
    val purring = remember { mutableStateOf(false) }
    val purr = animateFloatAsState(if (purring.value) 1f else 0f, if (motion) Motion.soft() else snap(), label = "purr")
    val gazeJob = remember { arrayOfNulls<Job>(1) }

    val initialKey = remember { celebrateKey }
    LaunchedEffect(celebrateKey) {
        val changed = celebrateKey != null && (hopOnAppear || celebrateKey != initialKey)
        if (changed && motion) {
            if (hopOnAppear) delay(Motion.Bloom * 2L / 3)
            hop.animateTo(-0.35f, tween(140, easing = Motion.EaseInOut)) // anticipation
            hop.animateTo(1f, tween(260, easing = Motion.EaseOut))
            hop.animateTo(0f, Motion.jelly())
        }
    }

    val currentPetals = rememberUpdatedState(petals)
    val currentClick = rememberUpdatedState(onPetalClick)
    val currentAnims = rememberUpdatedState(anims)
    val currentSpinResult = rememberUpdatedState(onSpinResult)

    // Spin: turn the mane several times and settle with a petal at the top.
    LaunchedEffect(spinKey) {
        val list = currentPetals.value
        if (spinKey <= 0 || list.isEmpty()) return@LaunchedEffect
        val n = list.size
        val k = Random.nextInt(n)
        val base = spin.value - (spin.value % 360f)
        val target = base + 360f * (4 + Random.nextInt(0, 3)) - 360f * k / n
        if (motion) {
            spin.animateTo(target, tween(3600, easing = CubicBezierEasing(0.1f, 0.6f, 0.15f, 1f)))
        } else {
            spin.snapTo(target)
        }
        currentSpinResult.value?.invoke(list[k].area.id)
        if (motion) {
            // A little pop on landing: sparkles from the petal at the top, and a hop.
            launch { burst.snapTo(0f); burst.animateTo(1f, tween(900, easing = Motion.EaseOut)) }
            hop.animateTo(-0.25f, tween(120, easing = Motion.EaseInOut))
            hop.animateTo(1f, tween(220, easing = Motion.EaseOut))
            hop.animateTo(0f, Motion.jelly())
        }
    }
    // Shaking the phone makes Blossom dizzy for a moment.
    LaunchedEffect(dizzyKey) {
        if (dizzyKey <= 0 || !motion) return@LaunchedEffect
        dizzy.snapTo(1f)
        currentAnims.value.forEach { a -> launch { a.wiggle.animateTo(0f, Motion.jelly(), initialVelocity = 14f) } }
        launch { poke.animateTo(0f, Motion.jelly(), initialVelocity = 8f) }
        dizzy.animateTo(0f, tween(2400, easing = LinearEasing))
    }
    LaunchedEffect(Unit) {
        snapshotFlow { floor(spin.value / (360f / max(currentPetals.value.size, 1))).toInt() }
            .drop(1)
            .collect { tick() }
    }

    // One continuous clock drives sway, liquid, blink and yawn. It never restarts, so nothing jumps.
    val clock = rememberFlowClock()
    val face = rememberAnimatedExpression(expression)

    val prefs = com.lately.app.data.LocalAppPrefs.current
    val schemeKey = prefs?.string(PetalScheme.KEY, "NATURAL") ?: "NATURAL"
    val monoHex = prefs?.string(PetalScheme.MONO_KEY, "#7DB4F5") ?: "#7DB4F5"
    val schemeColors = remember(schemeKey, monoHex, petals.size) {
        PetalSchemes.colors(PetalScheme.from(schemeKey), monoHex, petals.size)
    }
    val faceColor = if (look.color == com.lately.app.ui.theme.FaceColor.CUSTOM)
        com.lately.app.domain.model.parseHexColor(prefs?.string("faceCustom", "#FFD166") ?: "#FFD166") else look.color.color
    val tones = petals.mapIndexed { i, p -> palette.tone(schemeColors?.getOrNull(i) ?: p.color) }
    val description = buildString {
        append("Blossom, your flower. ")
        petals.forEach {
            append(it.area.name).append(": ")
            append(if (it.score > 0) "${it.score} of 5. " else "not rated. ")
        }
    }

    Spacer(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = min(size.width, size.height) / 2f
                fun inFace(o: Offset) = (o - center).getDistance() < radius * 0.3f

                detectTapGestures(
                    onPress = { offset ->
                        if (inFace(offset)) {
                            // Hold the face and Blossom purrs.
                            val job = scope.launch {
                                delay(280)
                                purring.value = true
                                while (true) {
                                    tick()
                                    delay(140)
                                }
                            }
                            tryAwaitRelease()
                            job.cancel()
                            purring.value = false
                        }
                    },
                    onTap = { offset ->
                        val d = offset - center
                        val dist = d.getDistance()
                        // Blossom looks where you tapped, then back.
                        gazeJob[0]?.cancel()
                        gazeJob[0] = scope.launch {
                            gaze.animateTo(Offset(d.x / max(dist, 1f), d.y / max(dist, 1f)), Motion.soft())
                            delay(1500)
                            gaze.animateTo(Offset.Zero, Motion.soft())
                        }
                        val list = currentPetals.value
                        if (inFace(offset)) {
                            tick()
                            if (motion) scope.launch { poke.animateTo(0f, Motion.jelly(), initialVelocity = 7f) }
                        } else if (list.isNotEmpty() && dist <= radius) {
                            val angle = Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 90.0 - spin.value
                            val step = 360.0 / list.size
                            val index = ((((angle % 360.0) + 360.0) % 360.0 + step / 2) / step).toInt() % list.size
                            currentAnims.value.getOrNull(index)?.let { a ->
                                if (motion) scope.launch { a.wiggle.animateTo(0f, Motion.jelly(), initialVelocity = 9f) }
                            }
                            tick()
                            currentClick.value?.invoke(list[index].area.id)
                        }
                    }
                )
            }
            .drawWithCache {
                // Built once per size or data change, never per frame.
                val r = min(size.width, size.height) / 2f * 0.96f
                val c = Offset(size.width / 2f, size.height / 2f)
                val n = max(petals.size, 1)
                val rIn = r * 0.22f
                val len = r * 0.98f - rIn
                val halfW = min(r * 0.42f, r * 0.6f * sin(PI / max(n, 3)).toFloat())
                val paths = petals.indices.map { i ->
                    petalPath(
                        look.shape, rIn, len,
                        halfW * (1f + 0.06f * sin(i * 2.1f + 0.5f)),
                        r * 0.03f * sin(i * 2.3f + 1f)
                    )
                }
                val tuftLen = len * 0.62f
                val tufts = petals.indices.map { i ->
                    petalPath(look.shape, rIn, tuftLen, halfW * 0.8f, r * 0.02f * sin(i * 1.7f))
                }
                val tuftColors = petals.indices.map { i ->
                    lerp(tones[i].empty, tones[(i + 1) % petals.size].empty, 0.5f)
                }
                val earInner = lerp(faceColor, CheekPink, 0.6f)

                onDrawBehind {
                    // Pulling the page down stretches Blossom, like a cat after a nap.
                    val pullV = pull().coerceIn(0f, 1f)
                    withTransform({ scale(1f - 0.05f * pullV, 1f + 0.16f * pullV, Offset(c.x, c.y + r)) }) {
                    val b = bloom.value
                    val now = clock.value
                    val p = if (motion) now * 0.98f else 0f
                    val hopV = hop.value
                    val spinDeg = spin.value
                    val purrF = purr.value
                    val breathe = 1f + 0.012f * sin(p * 1.6f)
                    val excite = if (motion) face.current().sparkle else 0f
                    // Excited Blossom bounces on the beat: squash on landing, stretch in the air.
                    val beat = abs(sin(now * 5.2f))
                    val bodyY = -(max(hopV, 0f) + excite * 0.55f * beat) * r * 0.1f

                    if (ambient && motion && tones.isNotEmpty()) drawAmbient(c, r, p, tones)

                    // Back ring: small tufts between the petals make the mane look full.
                    petals.indices.forEach { i ->
                        val start = 0.08f + 0.4f * i / n
                        val t = ((b - start) / 0.42f).coerceIn(0f, 1f)
                        val swing = if (motion) 3.4f * sin(p * 1.3f + i * 1.1f + 1f) else 0f
                        val angle = 360f * (i + 0.5f) / n + (1f - Motion.EaseOut.transform(t)) * -26f + swing + spinDeg
                        withTransform({
                            translate(c.x, c.y + bodyY)
                            rotate(angle, Offset.Zero)
                            scale(overshoot(t) * breathe, overshoot(t) * breathe, Offset.Zero)
                        }) { drawPath(tufts[i], tuftColors[i]) }
                    }

                    // Front ring: one petal per area.
                    petals.indices.forEach { i ->
                        val a = anims[i]
                        val start = 0.12f + 0.42f * i / n
                        val t = ((b - start) / 0.42f).coerceIn(0f, 1f)
                        val unfurl = (1f - Motion.EaseOut.transform(t)) * -34f
                        val swing = if (motion) 2.6f * sin(p + i * 0.85f) else 0f
                        val angle = 360f * i / n + unfurl + swing + a.wiggle.value * 9f + spinDeg
                        val scale = overshoot(t) * (1f + 0.07f * max(hopV, 0f)) * breathe
                        withTransform({
                            translate(c.x, c.y + bodyY - a.lift.value * r * 0.05f)
                            rotate(angle, Offset.Zero)
                            scale(scale, scale, Offset.Zero)
                        }) {
                            drawPetal(
                                paths[i], tones[i], a.level.value, look.fill, rIn, len, halfW,
                                wavePhase = p * 2.2f + i * 1.7f,
                                selected = petals[i].area.id == selectedAreaId, ink = palette.ink
                            )
                        }
                    }

                    // The face never spins. It pops in, squashes when poked and purrs when held.
                    val tf = (b / 0.3f).coerceIn(0f, 1f)
                    val pokeV = poke.value
                    val jitter = if (motion) purrF * 0.014f * sin(p * 40f) else 0f
                    val squashY = 1f - 0.13f * pokeV + 0.06f * hopV + jitter + excite * 0.07f * (beat - 0.5f)
                    val squashX = 1f + 0.13f * pokeV - 0.04f * hopV - jitter - excite * 0.05f * (beat - 0.5f)
                    val rc = r * 0.3f * breathe
                    val faceC = Offset(c.x, c.y + bodyY + (if (motion) sin(p - 0.7f) * r * 0.012f else 0f))

                    // Expression, with yawns and purring layered on top of the mood.
                    var e = face.current()
                    val yt = (now / 14f) % 1f
                    val yawnAmount = if (motion && yt in 0.90f..0.98f) sin((yt - 0.90f) / 0.08f * PI.toFloat()) else 0f
                    if (yawnAmount > 0f) {
                        e = e.copy(open = e.open * (1f - 0.9f * yawnAmount), grin = max(e.grin, yawnAmount), ears = e.ears - 0.5f * yawnAmount)
                    }
                    if (purrF > 0.01f) {
                        e = e.copy(
                            happyEyes = max(e.happyEyes, purrF),
                            cheeks = max(e.cheeks, purrF),
                            curve = max(e.curve, 0.8f * purrF)
                        )
                    }
                    val bt = if (motion) (now / 4.3f) % 1f else 0f
                    val twitchL = twitch(bt, 0.30f)
                    val twitchR = twitch(bt, 0.66f)
                    val gz = gaze.value
                    val eyeShift = Offset(
                        gz.x * rc * 0.07f + (if (motion) sin(p * 0.5f) * rc * 0.03f else 0f),
                        gz.y * rc * 0.05f + (if (motion) sin(p * 0.8f) * rc * 0.02f else 0f)
                    )

                    withTransform({
                        scale(
                            overshoot(tf) * squashX,
                            overshoot(((tf - 0.06f) / 0.94f).coerceIn(0f, 1f)) * squashY,
                            faceC
                        )
                    }) {
                        if (look.kind == FaceKind.CAT) drawEars(faceC, rc, faceColor, earInner, e.ears, twitchL, twitchR)
                        drawCircle(faceColor, rc, faceC)
                        drawFaceFeatures(faceC, rc, e, look.face, look.kind, FaceInk, bt, eyeShift, now)
                        drawAccessory(look.accessory, faceC, rc)
                    }
                    if (excite > 0.02f) drawExciteSparks(c, r, now, excite, tones)
                    if (sleepy && motion) drawSleepZ(faceC, rc, p)
                    if (dizzy.value > 0.02f) drawDizzyEyes(faceC, rc, dizzy.value, p)
                    if (burst.value in 0.01f..0.99f) drawBurst(c, r, burst.value, tones)
                    }
                }
            }
    )
}

/** A short ear flick in degrees; zero except in a small window of the blink clock. */
private fun twitch(t: Float, start: Float): Float {
    val x = (t - start) / 0.09f
    return if (x in 0f..1f) sin(x * PI.toFloat()) * 14f else 0f
}

/** Tiny dots drifting up around Blossom, in the petal colors. */
private fun DrawScope.drawAmbient(c: Offset, r: Float, p: Float, tones: List<AreaTone>) {
    val count = 9
    for (i in 0 until count) {
        val f = ((p / TwoPi) + i / count.toFloat()) % 1f
        val a = i * 2.4f
        val dist = r * (0.82f + 0.28f * ((i * 37) % 10) / 10f)
        val x = c.x + cos(a) * dist
        val y = c.y + sin(a) * dist - f * r * 0.3f
        val alpha = sin(f * PI.toFloat()) * 0.6f
        drawCircle(tones[i % tones.size].light.copy(alpha = alpha), r * (0.014f + 0.01f * (i % 3)), Offset(x, y))
    }
}

/** Little stars popping around Blossom while excited, each growing and fading on its own beat. */
private fun DrawScope.drawExciteSparks(c: Offset, r: Float, now: Float, amount: Float, tones: List<AreaTone>) {
    for (i in 0 until 7) {
        val f = (now * 0.9f + i * 0.143f) % 1f
        val a = i * 0.9f + 0.4f
        val dist = r * (0.78f + 0.22f * ((i * 5) % 4) / 3f)
        val size = r * 0.055f * sin(f * PI.toFloat()) * amount
        val color = if (tones.isEmpty()) Color(0xFFFFE27A) else tones[i % tones.size].light
        drawPath(starPath(c.x + cos(a) * dist, c.y + sin(a) * dist * 0.9f, size), color.copy(alpha = sin(f * PI.toFloat())))
    }
}

/** Three drifting "z" while Blossom sleeps. */
private fun DrawScope.drawSleepZ(face: Offset, rc: Float, p: Float) {
    for (i in 0 until 3) {
        val f = ((p / TwoPi) * 1.5f + i / 3f) % 1f
        val s = rc * (0.16f + 0.1f * f)
        val x = face.x + rc * (0.85f + 0.5f * f)
        val y = face.y - rc * (0.9f + 0.7f * f)
        val z = Path().apply {
            moveTo(x, y); lineTo(x + s, y); lineTo(x, y + s); lineTo(x + s, y + s)
        }
        drawPath(
            z, FaceInk.copy(alpha = sin(f * PI.toFloat()) * 0.7f),
            style = Stroke(rc * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/** Spiral eyes while dizzy. [amount] fades from 1 to 0. */
private fun DrawScope.drawDizzyEyes(face: Offset, rc: Float, amount: Float, p: Float) {
    for (side in listOf(-1f, 1f)) {
        val center = Offset(face.x + side * rc * 0.38f, face.y - rc * 0.04f)
        // Cover the normal eye, then draw a turning spiral on top.
        drawCircle(Color.White.copy(alpha = amount), rc * 0.2f, center)
        val spiral = Path()
        val turns = 2.2f
        val steps = 36
        for (s in 0..steps) {
            val f = s / steps.toFloat()
            val ang = f * turns * TwoPi + p * 6f * side
            val rad = rc * 0.17f * f
            val x = center.x + cos(ang) * rad
            val y = center.y + sin(ang) * rad
            if (s == 0) spiral.moveTo(x, y) else spiral.lineTo(x, y)
        }
        drawPath(spiral, FaceInk.copy(alpha = amount), style = Stroke(rc * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Sparkles flying out of the top petal after a spin lands. */
private fun DrawScope.drawBurst(c: Offset, r: Float, t: Float, tones: List<AreaTone>) {
    if (tones.isEmpty()) return
    val origin = Offset(c.x, c.y - r * 0.92f)
    for (i in 0 until 9) {
        val ang = (-PI.toFloat() / 2f) + (i - 4) * 0.34f
        val dist = r * (0.1f + 0.5f * t) * (0.7f + 0.3f * ((i * 7) % 5) / 4f)
        val pos = Offset(origin.x + cos(ang) * dist, origin.y + sin(ang) * dist + r * 0.18f * t * t)
        drawCircle(tones[i % tones.size].light.copy(alpha = 1f - t), r * 0.03f * (1f - 0.4f * t), pos)
    }
}

/** A mane petal pointing up (negative y) from the center. */
private fun petalPath(shape: PetalShape, rIn: Float, len: Float, halfW: Float, tipDx: Float): Path = Path().apply {
    val baseY = -rIn + len * 0.02f
    val tipY = -rIn - len
    when (shape) {
        PetalShape.ROUND -> {
            moveTo(0f, baseY)
            cubicTo(halfW * 1.25f, -rIn - len * 0.08f, halfW * 1.2f + tipDx, tipY + len * 0.02f, tipDx, tipY)
            cubicTo(-halfW * 1.2f + tipDx, tipY + len * 0.02f, -halfW * 1.25f, -rIn - len * 0.08f, 0f, baseY)
        }

        PetalShape.POINTED -> {
            moveTo(0f, baseY)
            cubicTo(halfW * 1.35f, -rIn - len * 0.22f, halfW * 0.55f + tipDx, tipY + len * 0.3f, tipDx, tipY)
            cubicTo(-halfW * 0.55f + tipDx, tipY + len * 0.3f, -halfW * 1.35f, -rIn - len * 0.22f, 0f, baseY)
        }

        PetalShape.NOTCHED -> {
            moveTo(0f, baseY)
            cubicTo(halfW * 1.3f, -rIn - len * 0.1f, halfW * 1.25f, tipY + len * 0.2f, halfW * 0.6f + tipDx, tipY + len * 0.05f)
            quadraticBezierTo(halfW * 0.3f + tipDx, tipY - len * 0.03f, tipDx, tipY + len * 0.1f)
            quadraticBezierTo(-halfW * 0.3f + tipDx, tipY - len * 0.03f, -halfW * 0.6f + tipDx, tipY + len * 0.05f)
            cubicTo(-halfW * 1.25f, tipY + len * 0.2f, -halfW * 1.3f, -rIn - len * 0.1f, 0f, baseY)
        }

        PetalShape.DAISY -> {
            // Long, slim petals like a daisy.
            val hw = halfW * 0.62f
            moveTo(0f, baseY)
            cubicTo(hw * 1.2f, -rIn - len * 0.2f, hw * 1.1f + tipDx, tipY + len * 0.12f, tipDx, tipY)
            cubicTo(-hw * 1.1f + tipDx, tipY + len * 0.12f, -hw * 1.2f, -rIn - len * 0.2f, 0f, baseY)
        }

        PetalShape.SPOON -> {
            // Narrow at the base, wide and round at the tip.
            moveTo(0f, baseY)
            cubicTo(halfW * 0.45f, -rIn - len * 0.3f, halfW * 1.7f, tipY + len * 0.12f, tipDx, tipY)
            cubicTo(-halfW * 1.7f, tipY + len * 0.12f, -halfW * 0.45f, -rIn - len * 0.3f, 0f, baseY)
        }

        PetalShape.BLADE -> {
            moveTo(0f, baseY)
            cubicTo(halfW * 0.95f, -rIn - len * 0.35f, halfW * 0.3f + tipDx, tipY + len * 0.12f, tipDx, tipY)
            cubicTo(-halfW * 0.3f + tipDx, tipY + len * 0.12f, -halfW * 0.95f, -rIn - len * 0.35f, 0f, baseY)
        }

        PetalShape.CLOUD -> {
            // Three soft bumps along the top, like a cloud or a scalloped edge.
            moveTo(0f, baseY)
            cubicTo(halfW * 1.3f, -rIn - len * 0.1f, halfW * 1.35f, tipY + len * 0.3f, halfW * 0.9f + tipDx, tipY + len * 0.18f)
            quadraticBezierTo(halfW * 0.6f + tipDx, tipY - len * 0.04f, halfW * 0.25f + tipDx, tipY + len * 0.03f)
            quadraticBezierTo(tipDx, tipY - len * 0.06f, -halfW * 0.25f + tipDx, tipY + len * 0.03f)
            quadraticBezierTo(-halfW * 0.6f + tipDx, tipY - len * 0.04f, -halfW * 0.9f + tipDx, tipY + len * 0.18f)
            cubicTo(-halfW * 1.35f, tipY + len * 0.3f, -halfW * 1.3f, -rIn - len * 0.1f, 0f, baseY)
        }

        PetalShape.FLOWING -> {
            // A swept lock of mane: the tip curls to one side like flowing hair.
            val sweep = halfW * 1.1f
            moveTo(0f, baseY)
            cubicTo(halfW * 1.35f, -rIn - len * 0.1f, halfW * 1.0f + sweep, tipY + len * 0.28f, sweep + tipDx, tipY)
            cubicTo(sweep * 0.2f, tipY + len * 0.2f, -halfW * 1.25f, -rIn - len * 0.35f, 0f, baseY)
        }
    }
    close()
}

private fun DrawScope.drawPetal(
    path: Path,
    tone: AreaTone,
    level: Float,
    fill: FillStyle,
    rIn: Float,
    len: Float,
    halfW: Float,
    wavePhase: Float,
    selected: Boolean,
    ink: Color
) {
    val baseY = -rIn + len * 0.02f
    val top = -rIn - len
    val w = halfW * 2.2f

    // The empty part is a tinted vessel with an outline, so a half-full petal looks intentional.
    drawPath(path, tone.empty)
    if (level > 0.002f) {
        val surface = baseY - (baseY - top) * level
        clipPath(path) {
            when (fill) {
                FillStyle.SOFT -> {
                    val amp = len * 0.05f
                    val soft = Path().apply {
                        moveTo(-w, baseY + 2f)
                        lineTo(-w, surface + amp * 0.5f)
                        quadraticBezierTo(0f, surface - amp * 1.5f, w, surface + amp * 0.5f)
                        lineTo(w, baseY + 2f)
                        close()
                    }
                    drawPath(soft, tone.fill)
                }

                FillStyle.LIQUID, FillStyle.BUBBLES -> {
                    val amp = len * 0.035f
                    // A lighter wave rolls behind the main one, so the surface looks like moving liquid.
                    for (layer in 0..1) {
                        val back = layer == 0
                        val liquid = Path().apply {
                            moveTo(-w, baseY + 2f)
                            val steps = 16
                            for (s in 0..steps) {
                                val x = -w + 2f * w * s / steps
                                val ph = if (back) -wavePhase * 0.8f + 1.9f else wavePhase
                                val y = surface + (if (back) -amp * 0.5f else 0f) +
                                    amp * sin(ph + x / halfW * 2.6f) +
                                    amp * 0.5f * sin(ph * 1.7f - x / halfW * 4.1f)
                                lineTo(x, y)
                            }
                            lineTo(w, baseY + 2f)
                            close()
                        }
                        drawPath(liquid, if (back) tone.fill.copy(alpha = 0.5f) else tone.fill)
                    }
                    if (fill == FillStyle.BUBBLES && level > 0.12f) {
                        // Small bubbles rise through the liquid and fade near the surface.
                        for (k in 0 until 5) {
                            val f = ((wavePhase * 0.16f) + k * 0.21f) % 1f
                            val by = baseY - (baseY - surface) * f
                            val bx = sin(k * 2.3f + wavePhase * 0.4f) * halfW * 0.55f
                            drawCircle(tone.light.copy(alpha = 0.75f * (1f - f)), len * (0.016f + 0.006f * (k % 3)), Offset(bx, by))
                        }
                    }
                }

                FillStyle.GRADIENT -> {
                    val amp = len * 0.05f
                    val soft = Path().apply {
                        moveTo(-w, baseY + 2f)
                        lineTo(-w, surface + amp * 0.5f)
                        quadraticBezierTo(0f, surface - amp * 1.5f, w, surface + amp * 0.5f)
                        lineTo(w, baseY + 2f)
                        close()
                    }
                    drawPath(soft, androidx.compose.ui.graphics.Brush.verticalGradient(listOf(tone.light, tone.fill), startY = surface, endY = baseY))
                }

                FillStyle.STRIPES -> {
                    val amp = len * 0.05f
                    val soft = Path().apply {
                        moveTo(-w, baseY + 2f)
                        lineTo(-w, surface + amp * 0.5f)
                        quadraticBezierTo(0f, surface - amp * 1.5f, w, surface + amp * 0.5f)
                        lineTo(w, baseY + 2f)
                        close()
                    }
                    drawPath(soft, tone.fill)
                    // Diagonal stripes in the lighter tone.
                    clipPath(soft) {
                        val step = len * 0.09f
                        var y = surface - w
                        while (y < baseY + w) {
                            drawLine(tone.light.copy(alpha = 0.55f), Offset(-w, y + w), Offset(w, y - w), strokeWidth = len * 0.025f)
                            y += step
                        }
                    }
                }

                FillStyle.BANDS -> {
                    val gap = len * 0.018f
                    val band = (baseY - top) / 5f
                    for (k in 0 until 5) {
                        val f = (level * 5f - k).coerceIn(0f, 1f)
                        if (f < 0.02f) continue
                        val bottom = baseY - band * k - gap
                        val height = (band - gap * 2f) * f
                        drawRoundRect(
                            tone.fill,
                            Offset(-w, bottom - height), Size(2f * w, height),
                            CornerRadius(len * 0.03f)
                        )
                    }
                }
            }
        }
    }
    // A vein down the middle gives the petal a fur-like grain.
    val vein = Path().apply {
        moveTo(0f, baseY - len * 0.04f)
        quadraticBezierTo(halfW * 0.12f, -rIn - len * 0.45f, 0f, -rIn - len * 0.82f)
    }
    drawPath(vein, tone.light.copy(alpha = if (level > 0.15f) 0.45f else 0.25f), style = Stroke(len * 0.016f, cap = StrokeCap.Round))
    drawPath(path, tone.fill.copy(alpha = 0.6f), style = Stroke(1.6.dp.toPx(), join = StrokeJoin.Round))
    if (selected) {
        drawPath(path, ink, style = Stroke(2.4.dp.toPx(), join = StrokeJoin.Round))
    }
}

/** Blossom asleep with empty petals, used on empty pages. */
@Composable
fun SleepingBlossom(modifier: Modifier = Modifier) {
    val demo = remember {
        listOf("#7DB4F5", "#A8D672", "#FFD166", "#F28BA8", "#B79CF2").mapIndexed { i, hex ->
            PetalData(LifeAreaEntity("sleep$i", "", "leaf", hex, i), 0)
        }
    }
    LatelyFlower(petals = demo, expression = Mood.TIRED.expression, sleepy = true, modifier = modifier)
}

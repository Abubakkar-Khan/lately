package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.lately.app.domain.Insights
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.CheekPink
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FaceShade
import com.lately.app.ui.theme.FaceYellow
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val TwoPi = (2 * PI).toFloat()

private class PetalAnim(
    val level: Animatable<Float, AnimationVector1D>,
    val lift: State<Float>,
    val wiggle: Animatable<Float, AnimationVector1D>
)

/**
 * Blossom, the companion. One fixed-size petal per life area; a petal never grows or
 * shrinks. How much time an area got shows as colored liquid filling the petal, with
 * faint marks at each score step. The face reacts to the overall level and never frowns.
 *
 * Motion follows the classic principles: the bloom unfurls along arcs with overshoot
 * (anticipation, arcs, slow out), liquid sloshes on a soft spring (follow-through),
 * petals sway out of phase (overlapping action), the face blinks and its eyes drift
 * (secondary action), a poke squashes it (squash and stretch) and a save makes it hop.
 */
@Composable
fun LatelyFlower(
    petals: List<PetalData>,
    faceAverage: Float?,
    modifier: Modifier = Modifier,
    selectedAreaId: String? = null,
    celebrateKey: Any? = null,
    hopOnAppear: Boolean = false,
    onPetalClick: ((String) -> Unit)? = null
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val scope = rememberCoroutineScope()

    // Bloom plays once, when the flower first appears.
    val bloom = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (motion) bloom.animateTo(1f, tween(Motion.Bloom, easing = LinearEasing))
    }

    val anims = petals.mapIndexed { index, petal ->
        key(petal.area.id) {
            val target = petal.score / 5f
            val level = remember { Animatable(if (motion) 0f else target) }
            val first = remember { booleanArrayOf(true) }
            LaunchedEffect(target, motion) {
                if (!motion) {
                    level.snapTo(target)
                } else {
                    if (first[0]) delay(420L + index * 60L)
                    first[0] = false
                    level.animateTo(target, Motion.jelly())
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

    // Poke (tap the face) and hop (on save) are spring impulses that settle back to 0.
    val poke = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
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

    val idle = rememberInfiniteTransition(label = "flowerIdle")
    val sway = idle.animateFloat(
        0f, TwoPi, infiniteRepeatable(tween(6400, easing = LinearEasing), RepeatMode.Restart), label = "sway"
    )
    val blink = idle.animateFloat(
        0f, 1f, infiniteRepeatable(tween(4300, easing = LinearEasing), RepeatMode.Restart), label = "blink"
    )
    val mood = animateFloatAsState(
        Insights.mood(faceAverage), if (motion) Motion.soft() else snap(), label = "mood"
    )

    val tones = petals.map { palette.tone(it.color) }
    val currentPetals = rememberUpdatedState(petals)
    val currentClick = rememberUpdatedState(onPetalClick)
    val currentAnims = rememberUpdatedState(anims)
    val description = buildString {
        append("Your flower. ")
        petals.forEach {
            append(it.area.name).append(": ")
            append(if (it.score > 0) "${it.score} of 5. " else "not rated. ")
        }
    }

    Canvas(
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val list = currentPetals.value
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val d = offset - c
                    val radius = min(size.width, size.height) / 2f
                    val dist = d.getDistance()
                    if (dist < radius * 0.27f) {
                        if (motion) scope.launch { poke.animateTo(0f, Motion.jelly(), initialVelocity = 7f) }
                    } else if (list.isNotEmpty() && dist <= radius) {
                        val angle = Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 90.0
                        val step = 360.0 / list.size
                        val index = ((((angle % 360.0) + 360.0) % 360.0 + step / 2) / step).toInt() % list.size
                        currentAnims.value.getOrNull(index)?.let { a ->
                            if (motion) scope.launch { a.wiggle.animateTo(0f, Motion.jelly(), initialVelocity = 9f) }
                        }
                        currentClick.value?.invoke(list[index].area.id)
                    }
                }
            }
    ) {
        val r = min(size.width, size.height) / 2f * 0.96f
        val c = Offset(size.width / 2f, size.height / 2f)
        val n = max(petals.size, 1)
        val b = bloom.value
        val p = if (motion) sway.value else 0f
        val hopV = hop.value
        val lip = r * 0.035f

        // Whole-body breath plus the hop.
        val breathe = 1f + 0.012f * sin(p * 1.6f)
        val bodyY = -max(hopV, 0f) * r * 0.1f

        val rIn = r * 0.2f
        val len = r * 0.98f - rIn
        val halfW = min(r * 0.4f, r * 0.62f * sin(PI / max(n, 3)).toFloat())

        val transforms = petals.indices.map { i ->
            val start = 0.12f + 0.42f * i / n
            val t = ((b - start) / 0.42f).coerceIn(0f, 1f)
            val unfurl = (1f - Motion.EaseOut.transform(t)) * -34f
            val swing = if (motion) 2.6f * sin(p + i * 0.85f) else 0f
            val wiggle = anims[i].wiggle.value * 9f
            val pop = 1f + 0.07f * max(hopV, 0f)
            PetalTransform(
                angle = 360f * i / n + unfurl + swing + wiggle,
                scale = overshoot(t) * pop * breathe,
                lift = anims[i].lift.value * r * 0.05f,
                path = petalPath(rIn, len, halfW * (1f + 0.06f * sin(i * 2.1f + 0.5f)), r * 0.03f * sin(i * 2.3f + 1f))
            )
        }

        // Pass 1: the darker lip under every petal gives the poppy, sticker-like depth.
        transforms.forEachIndexed { i, tr ->
            withPetal(c.x, c.y + lip + bodyY, tr) { drawPath(tr.path, tones[i].shade) }
        }
        // Pass 2: petals with their liquid.
        transforms.forEachIndexed { i, tr ->
            withPetal(c.x, c.y + bodyY, tr) {
                drawPetal(
                    tr.path, tones[i], anims[i].level.value, rIn, len, halfW,
                    wavePhase = p * 2.2f + i * 1.7f,
                    selected = petals[i].area.id == selectedAreaId,
                    ink = palette.ink
                )
            }
        }

        // Face: pops in first with squash and stretch.
        val tf = (b / 0.3f).coerceIn(0f, 1f)
        val pokeV = poke.value
        val squashY = 1f - 0.13f * pokeV + 0.06f * hopV
        val squashX = 1f + 0.13f * pokeV - 0.04f * hopV
        val rc = r * 0.27f * breathe
        val faceC = Offset(c.x, c.y + bodyY + (if (motion) sin(p - 0.7f) * r * 0.012f else 0f))
        withTransform({
            scale(overshoot(tf) * squashX, overshoot(((tf - 0.06f) / 0.94f).coerceIn(0f, 1f)) * squashY, faceC)
        }) {
            drawFace(faceC, rc, lip, mood.value, if (motion) blink.value else 0f, p, happy = abs(pokeV) > 0.08f || hopV > 0.2f)
        }
    }
}

private class PetalTransform(val angle: Float, val scale: Float, val lift: Float, val path: Path)

private inline fun DrawScope.withPetal(x: Float, y: Float, tr: PetalTransform, block: DrawScope.() -> Unit) {
    withTransform({
        translate(x, y)
        rotate(tr.angle, Offset.Zero)
        translate(0f, -tr.lift)
        scale(tr.scale, tr.scale, Offset.Zero)
    }, block)
}

/** A plump, round-tipped petal pointing up (negative y) from the center. */
private fun petalPath(rIn: Float, len: Float, halfW: Float, tipDx: Float): Path = Path().apply {
    val tipY = -rIn - len
    moveTo(0f, -rIn + len * 0.02f)
    cubicTo(halfW * 1.25f, -rIn - len * 0.08f, halfW * 1.2f + tipDx, tipY + len * 0.02f, tipDx, tipY)
    cubicTo(-halfW * 1.2f + tipDx, tipY + len * 0.02f, -halfW * 1.25f, -rIn - len * 0.08f, 0f, -rIn + len * 0.02f)
    close()
}

private fun DrawScope.drawPetal(
    path: Path,
    tone: AreaTone,
    level: Float,
    rIn: Float,
    len: Float,
    halfW: Float,
    wavePhase: Float,
    selected: Boolean,
    ink: Color
) {
    drawPath(path, tone.empty)
    val w = halfW * 1.6f
    clipPath(path) {
        if (level > 0.001f) {
            val surfaceY = -rIn - len * level.coerceAtMost(1.08f)
            val amp = len * 0.03f
            val wave = Path().apply {
                moveTo(-w, rIn)
                val steps = 16
                for (s in 0..steps) {
                    val x = -w + 2 * w * s / steps
                    lineTo(x, surfaceY + amp * sin(wavePhase + x / halfW * 2.4f))
                }
                lineTo(w, rIn)
                close()
            }
            drawPath(wave, tone.fill)
            // Crest highlight sits on the liquid surface.
            val crest = Path().apply {
                for (s in 0..16) {
                    val x = -w + 2 * w * s / 16
                    val y = surfaceY + amp * sin(wavePhase + x / halfW * 2.4f)
                    if (s == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(crest, tone.light, style = Stroke(width = len * 0.03f, cap = StrokeCap.Round))
        }
        // Faint marks at each score step so the amount reads without numbers.
        for (k in 1..4) {
            val y = -rIn - len * k / 5f
            drawLine(
                tone.line.copy(alpha = 0.18f),
                Offset(-halfW * 0.28f, y), Offset(halfW * 0.28f, y),
                strokeWidth = len * 0.018f, cap = StrokeCap.Round
            )
        }
    }
    // Gloss: a short highlight stroke near the tip.
    val gloss = Path().apply {
        moveTo(-halfW * 0.5f, -rIn - len * 0.6f)
        quadraticBezierTo(-halfW * 0.52f, -rIn - len * 0.84f, -halfW * 0.18f, -rIn - len * 0.92f)
    }
    drawPath(gloss, Color.White.copy(alpha = 0.32f), style = Stroke(width = len * 0.05f, cap = StrokeCap.Round))
    if (selected) {
        drawPath(path, ink, style = Stroke(width = len * 0.035f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawFace(
    c: Offset,
    rc: Float,
    lip: Float,
    mood: Float,
    blinkT: Float,
    phase: Float,
    happy: Boolean
) {
    val blob = blobPath(rc * 2, rc * 2, 11, 0.06f, phase)
    withTransform({ translate(c.x - rc, c.y - rc + lip) }) { drawPath(blob, FaceShade) }
    withTransform({ translate(c.x - rc, c.y - rc) }) { drawPath(blob, FaceYellow) }

    // Eyes: openness follows mood (sleepy at low), with a blink near the end of each cycle.
    val blink = if (blinkT > 0.92f) 1f - sin((blinkT - 0.92f) / 0.08f * PI.toFloat()) * 0.95f else 1f
    val open = (0.45f + 0.55f * mood) * blink
    val gaze = Offset(sin(phase * 0.5f) * rc * 0.04f, sin(phase * 0.8f) * rc * 0.025f)
    val eyeY = c.y - rc * 0.1f
    for (side in listOf(-1f, 1f)) {
        val ex = c.x + side * rc * 0.36f + gaze.x
        val ey = eyeY + gaze.y
        if (happy) {
            val arc = Path().apply {
                moveTo(ex - rc * 0.12f, ey + rc * 0.03f)
                quadraticBezierTo(ex, ey - rc * 0.14f, ex + rc * 0.12f, ey + rc * 0.03f)
            }
            drawPath(arc, FaceInk, style = Stroke(width = rc * 0.08f, cap = StrokeCap.Round))
        } else {
            val rx = rc * 0.11f
            val ry = rc * 0.15f * open
            drawOval(FaceInk, Offset(ex - rx, ey - ry), Size(rx * 2, ry * 2))
            if (open > 0.45f) {
                drawCircle(Color.White, rc * 0.042f, Offset(ex - rx * 0.32f, ey - ry * 0.42f))
            }
        }
        drawOval(
            CheekPink.copy(alpha = 0.3f + 0.35f * mood),
            Offset(c.x + side * rc * 0.62f - rc * 0.14f, c.y + rc * 0.14f),
            Size(rc * 0.28f, rc * 0.17f)
        )
    }

    // Mouth morphs from a soft smile into an open grin as mood rises.
    val grin = ((mood - 0.62f) / 0.38f).coerceIn(0f, 1f)
    val mw = rc * (0.2f + 0.12f * mood)
    val my = c.y + rc * 0.2f
    val depth = rc * (0.12f + 0.34f * mood)
    val mouth = Path().apply {
        moveTo(c.x - mw, my)
        quadraticBezierTo(c.x, my + depth * 2f, c.x + mw, my)
        quadraticBezierTo(c.x, my + depth * 2f * (1f - grin), c.x - mw, my)
        close()
    }
    if (grin > 0.02f) {
        drawPath(mouth, FaceInk)
        if (grin > 0.3f) {
            clipPath(mouth) {
                drawCircle(CheekPink, mw * 0.55f, Offset(c.x, my + depth * 1.25f))
            }
        }
    }
    drawPath(mouth, FaceInk, style = Stroke(width = rc * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

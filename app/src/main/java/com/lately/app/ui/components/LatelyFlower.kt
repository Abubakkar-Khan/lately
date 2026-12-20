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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LocalFlowerLook
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberTick
import com.lately.app.ui.theme.tone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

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
 * Blossom, the companion. One fixed-size petal per life area, and a petal never grows or
 * shrinks. How much time an area got shows as flat color filling the petal from the bottom.
 * The face mirrors today's mood, or the overall level when no mood was picked.
 *
 * Everything that moves is a transform or a number read at draw time, and the petal shapes are
 * built once per size, so it stays smooth even with ten petals. Motion uses the classic
 * principles: arcs and overshoot as it blooms, anticipation before the save hop, follow-through
 * as petals settle, petals swaying out of phase, and blinking eyes as secondary action.
 *
 * @param bloomKey the bloom plays the first time this key is seen in a session; null never blooms.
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
    val face = rememberAnimatedExpression(expression)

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

    Spacer(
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
                        tick()
                        if (motion) scope.launch { poke.animateTo(0f, Motion.jelly(), initialVelocity = 7f) }
                    } else if (list.isNotEmpty() && dist <= radius) {
                        val angle = Math.toDegrees(atan2(d.y.toDouble(), d.x.toDouble())) + 90.0
                        val step = 360.0 / list.size
                        val index = ((((angle % 360.0) + 360.0) % 360.0 + step / 2) / step).toInt() % list.size
                        currentAnims.value.getOrNull(index)?.let { a ->
                            if (motion) scope.launch { a.wiggle.animateTo(0f, Motion.jelly(), initialVelocity = 9f) }
                        }
                        tick()
                        currentClick.value?.invoke(list[index].area.id)
                    }
                }
            }
            .drawWithCache {
                // Built once per size or data change, never per frame.
                val r = min(size.width, size.height) / 2f * 0.96f
                val c = Offset(size.width / 2f, size.height / 2f)
                val n = max(petals.size, 1)
                val rIn = r * 0.2f
                val len = r * 0.98f - rIn
                val halfW = min(r * 0.4f, r * 0.62f * sin(PI / max(n, 3)).toFloat())
                val paths = petals.indices.map { i ->
                    petalPath(
                        look.shape, rIn, len,
                        halfW * (1f + 0.06f * sin(i * 2.1f + 0.5f)),
                        r * 0.03f * sin(i * 2.3f + 1f)
                    )
                }

                onDrawBehind {
                    val b = bloom.value
                    val p = if (motion) sway.value else 0f
                    val hopV = hop.value
                    val breathe = 1f + 0.012f * sin(p * 1.6f)
                    val bodyY = -max(hopV, 0f) * r * 0.1f

                    petals.indices.forEach { i ->
                        val a = anims[i]
                        val start = 0.12f + 0.42f * i / n
                        val t = ((b - start) / 0.42f).coerceIn(0f, 1f)
                        val unfurl = (1f - Motion.EaseOut.transform(t)) * -34f
                        val swing = if (motion) 2.6f * sin(p + i * 0.85f) else 0f
                        val angle = 360f * i / n + unfurl + swing + a.wiggle.value * 9f
                        val scale = overshoot(t) * (1f + 0.07f * max(hopV, 0f)) * breathe
                        withTransform({
                            translate(c.x, c.y + bodyY - a.lift.value * r * 0.05f)
                            rotate(angle, Offset.Zero)
                            scale(scale, scale, Offset.Zero)
                        }) {
                            drawPetal(
                                paths[i], tones[i], a.level.value, rIn, len, halfW,
                                selected = petals[i].area.id == selectedAreaId, ink = palette.ink
                            )
                        }
                    }

                    // Face: pops in first, with squash and stretch when poked.
                    val tf = (b / 0.3f).coerceIn(0f, 1f)
                    val pokeV = poke.value
                    val squashY = 1f - 0.13f * pokeV + 0.06f * hopV
                    val squashX = 1f + 0.13f * pokeV - 0.04f * hopV
                    val rc = r * 0.27f * breathe
                    val faceC = Offset(c.x, c.y + bodyY + (if (motion) sin(p - 0.7f) * r * 0.012f else 0f))
                    withTransform({
                        scale(
                            overshoot(tf) * squashX,
                            overshoot(((tf - 0.06f) / 0.94f).coerceIn(0f, 1f)) * squashY,
                            faceC
                        )
                    }) {
                        drawCircle(look.color.color, rc, faceC)
                        val e = face.current()
                        val gaze = if (motion) Offset(sin(p * 0.5f) * rc * 0.04f, sin(p * 0.8f) * rc * 0.025f) else Offset.Zero
                        drawFaceFeatures(faceC, rc, e, look.face, FaceInk, if (motion) blink.value else 0f, gaze)
                        drawAccessory(look.accessory, faceC, rc)
                    }
                }
            }
    )
}

/** A plump petal pointing up (negative y) from the center. */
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
    }
    close()
}

private fun DrawScope.drawPetal(
    path: Path,
    tone: AreaTone,
    level: Float,
    rIn: Float,
    len: Float,
    halfW: Float,
    selected: Boolean,
    ink: androidx.compose.ui.graphics.Color
) {
    drawPath(path, tone.empty)
    if (level > 0.002f) {
        val baseY = -rIn + len * 0.02f
        val top = -rIn - len
        val surface = baseY - (baseY - top) * level
        clipPath(path) {
            drawRect(
                tone.fill,
                topLeft = Offset(-halfW * 2f, surface),
                size = androidx.compose.ui.geometry.Size(halfW * 4f, baseY - surface + 2f)
            )
        }
    }
    if (selected) {
        drawPath(path, ink, style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round))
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
    LatelyFlower(petals = demo, expression = Mood.TIRED.expression, modifier = modifier)
}

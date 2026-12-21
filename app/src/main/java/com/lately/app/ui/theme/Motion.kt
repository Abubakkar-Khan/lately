package com.lately.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import com.lately.app.ui.navigation.LocalTabActive

/**
 * Every duration, spring and easing in the app lives here.
 * Entrances decelerate slowly (slow-out), exits accelerate and are quicker (slow-in).
 * Springs are soft and slightly under-damped so things settle instead of snapping.
 */
object Motion {
    val EaseOut = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)   // emphasized decelerate
    val EaseIn = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)    // emphasized accelerate
    val EaseInOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)      // emphasized

    const val Quick = 200
    const val Standard = 340
    const val Enter = 460
    const val Exit = 200
    const val Reveal = 640
    const val Bloom = 1400
    const val StaggerStep = 70L
    const val MaxStagger = 4
    const val INTENSITY_KEY = "motionIntensity"

    /** 0.55 calm, 1 normal, 1.5 extra poppy. Set once from settings; springs and presses read it. */
    @Volatile var intensity: Float = 1f

    private fun damping(base: Float) = (base / kotlin.math.sqrt(intensity)).coerceIn(0.22f, 0.95f)

    /** Presses: a little give and a gentle rebound. */
    fun <T> tactile(): FiniteAnimationSpec<T> = spring(dampingRatio = damping(0.6f), stiffness = 520f)

    /** Fills and levels: glides in and settles with at most a whisper of overshoot. */
    fun <T> fill(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.86f, stiffness = 120f)

    /** Larger movement (indicators, sizes): settles slowly with a hint of overshoot. */
    fun <T> soft(): FiniteAnimationSpec<T> = spring(dampingRatio = damping(0.78f), stiffness = 180f)

    /** Liquid and jelly: visibly wobbles before resting. */
    fun <T> jelly(): FiniteAnimationSpec<T> = spring(dampingRatio = damping(0.38f), stiffness = 140f)

    /** Interruptible slides between steps. */
    fun <T> glide(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.92f, stiffness = 170f)

    fun <T> enter(duration: Int = Enter, delay: Int = 0): FiniteAnimationSpec<T> =
        tween(duration, delay, EaseOut)

    fun <T> exit(duration: Int = Exit): FiniteAnimationSpec<T> = tween(duration, easing = EaseIn)

    fun <T> color(): FiniteAnimationSpec<T> = tween(Standard, easing = EaseInOut)
}

/** False when animations are off in system settings or in Lately's own Accessibility settings. */
@Composable
fun rememberMotionEnabled(): Boolean {
    val context = LocalContext.current
    val systemOn = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    return systemOn && !LocalReduceMotion.current
}

/** A light tick, or nothing when haptics are off (the default). */
@Composable
fun rememberTick(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(haptic, enabled) { { if (enabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } }
}

/** Ease-out-back: reaches 1 with a small overshoot. */
fun overshoot(t: Float, amount: Float = 1.4f): Float {
    val c3 = amount + 1f
    val x = t - 1f
    return 1f + c3 * x * x * x + amount * x * x
}

/**
 * [rememberFlowClock] rounded down to [fps] steps a second. Slow, soft things (clouds, glows, bars)
 * read this one, so they redraw 10 to 24 times a second instead of 60.
 */
@Composable
fun rememberSlowClock(fps: Int, running: Boolean = LocalTabActive.current && rememberMotionEnabled()): State<Float> {
    val fast = rememberFlowClock(running)
    return remember(fast, fps) { androidx.compose.runtime.derivedStateOf { kotlin.math.floor(fast.value * fps) / fps } }
}

/**
 * A steady clock in seconds that never wraps or restarts, so waves and sways flow without a
 * visible seam. Read .value only while drawing: that redraws, it does not recompose.
 * It stops while the page is hidden or motion is off, so idle pages cost nothing.
 */
@Composable
fun rememberFlowClock(running: Boolean = LocalTabActive.current && rememberMotionEnabled()): State<Float> {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            withFrameNanos { now ->
                // Clamp so a long pause (app in background) does not jump the animation.
                time.floatValue += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
            }
        }
    }
    return time
}
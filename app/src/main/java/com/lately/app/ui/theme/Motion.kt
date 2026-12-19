package com.lately.app.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Every duration, spring and easing in the app lives here. */
object Motion {
    const val Quick = 180
    const val Standard = 260
    const val Nav = 220
    const val Reveal = 380
    const val Bloom = 900
    const val StaggerStep = 70L
    const val MaxStagger = 3

    /** Tactile things (presses, selections) overshoot a little and settle fast. */
    fun <T> tactile() = spring<T>(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)

    /** Softer settle for larger movements like the tab indicator. */
    fun <T> soft() = spring<T>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)

    /** Navigation is ease-in-out, never springy. */
    fun <T> nav() = tween<T>(Nav, easing = FastOutSlowInEasing)
}

/** False when the user turned animations off in system settings. */
@Composable
fun rememberMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
}

/** Ease-out-back: reaches 1 with a small overshoot. */
fun overshoot(t: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val x = t - 1f
    return 1f + c3 * x * x * x + c1 * x * x
}

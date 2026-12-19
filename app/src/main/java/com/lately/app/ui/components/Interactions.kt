package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlinx.coroutines.delay
import androidx.compose.animation.core.FastOutSlowInEasing

/** Click target that squashes under the finger and rebounds. */
fun Modifier.bouncy(
    enabled: Boolean = true,
    role: Role = Role.Button,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val motion = rememberMotionEnabled()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && motion) 0.93f else 1f,
        animationSpec = Motion.tactile(),
        label = "press"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick
        )
}

/** Fades and lifts content in. Only the first few items are staggered. */
fun Modifier.reveal(index: Int = 0): Modifier = composed {
    val motion = rememberMotionEnabled()
    val progress = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (motion) {
            delay(index.coerceAtMost(Motion.MaxStagger) * Motion.StaggerStep)
            progress.animateTo(1f, tween(Motion.Reveal, easing = FastOutSlowInEasing))
        }
    }
    this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 24.dp.toPx()
    }
}

/** Runs [action] now and every time the app returns to the foreground. */
@androidx.compose.runtime.Composable
fun OnResume(action: () -> Unit) {
    val owner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val current = androidx.compose.runtime.rememberUpdatedState(action)
    androidx.compose.runtime.DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) current.value()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

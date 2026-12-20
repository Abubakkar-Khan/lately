package com.lately.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.rememberTick
import kotlinx.coroutines.delay

/**
 * Click target for flat surfaces: it shrinks a touch under the finger, then springs back
 * past rest and settles. No shadows or depth, just scale.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.bouncy(
    enabled: Boolean = true,
    role: Role = Role.Button,
    pressScale: Float = 0.96f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val motion = rememberMotionEnabled()
    val tick = rememberTick()
    val squash = remember { Animatable(0f) } // 0 rest, 1 fully pressed
    LaunchedEffect(source, motion) {
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    tick()
                    if (motion) squash.animateTo(1f, Motion.tactile())
                }
                is PressInteraction.Release, is PressInteraction.Cancel ->
                    if (motion) squash.animateTo(0f, Motion.tactile())
            }
        }
    }
    val depth = (1f - pressScale) * Motion.intensity.coerceIn(0.6f, 1.4f)
    this
        .graphicsLayer {
            // Squash and stretch: pressing flattens a touch more than it narrows.
            scaleX = 1f - depth * 0.8f * squash.value
            scaleY = 1f - depth * 1.3f * squash.value
        }
        .then(
            if (onLongClick != null) {
                Modifier.combinedClickable(
                    interactionSource = source, indication = null, enabled = enabled, role = role,
                    onClick = onClick, onLongClick = onLongClick
                )
            } else {
                Modifier.clickable(interactionSource = source, indication = null, enabled = enabled, role = role, onClick = onClick)
            }
        )
}
/** Fades, lifts and slightly un-shrinks content in. Only the first few items are staggered. */
fun Modifier.reveal(index: Int = 0): Modifier = composed {
    val motion = rememberMotionEnabled()
    val progress = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (motion) {
            delay(index.coerceAtMost(Motion.MaxStagger) * Motion.StaggerStep)
            progress.animateTo(1f, Motion.enter(Motion.Reveal))
        }
    }
    this.graphicsLayer {
        val v = progress.value
        alpha = v
        translationY = (1f - v) * 28.dp.toPx()
        // Slight overshoot on arrival so things land with a little pop.
        val pop = overshoot(v, 1.1f)
        scaleX = 0.94f + 0.06f * pop
        scaleY = 0.94f + 0.06f * pop
    }
}

/** Runs [action] now and every time the app returns to the foreground. */
@Composable
fun OnResume(action: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val current = rememberUpdatedState(action)
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) current.value()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
}

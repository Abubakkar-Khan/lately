package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.ButtonShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.rememberMotionEnabled

enum class ButtonStyle { Primary, Soft }

/**
 * A chunky surface sitting on a darker lip. Pressing pushes the face down onto the lip,
 * releasing springs it back up with a little overshoot.
 */
@Composable
fun ChunkySurface(
    color: Color,
    lipColor: Color,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    lip: Dp = 4.dp,
    role: Role = Role.Button,
    border: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val motion = rememberMotionEnabled()
    val press = remember { Animatable(0f) }
    LaunchedEffect(source, motion) {
        if (!motion) return@LaunchedEffect
        source.interactions.collect {
            when (it) {
                is PressInteraction.Press -> press.animateTo(1f, Motion.tactile())
                is PressInteraction.Release, is PressInteraction.Cancel ->
                    press.animateTo(0f, Motion.jelly(), initialVelocity = -5f)
            }
        }
    }
    Box(
        modifier = modifier
            .semantics { this.role = role }
            .clickable(source, indication = null, enabled = enabled, role = role, onClick = onClick)
            .padding(bottom = lip)
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { translationY = lip.toPx() }
                .background(lipColor, shape)
        )
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationY = lip.toPx() * press.value.coerceIn(-0.4f, 1f)
                }
                .background(color, shape)
                .then(if (border != null) Modifier.border(1.5.dp, border, shape) else Modifier),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

@Composable
fun LatelyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    enabled: Boolean = true,
    glyph: String? = null
) {
    val palette = Lately.palette
    val container by animateColorAsState(
        when {
            !enabled -> palette.surfaceHigh
            style == ButtonStyle.Primary -> palette.accent
            else -> palette.surface
        }, Motion.color(), label = "buttonColor"
    )
    val lipColor by animateColorAsState(
        when {
            !enabled -> palette.line
            style == ButtonStyle.Primary -> palette.accentShade
            else -> palette.line
        }, Motion.color(), label = "buttonLip"
    )
    val content by animateColorAsState(
        when {
            !enabled -> palette.inkSoft
            style == ButtonStyle.Primary -> palette.onAccent
            else -> palette.ink
        }, Motion.color(), label = "buttonContent"
    )
    ChunkySurface(
        color = container,
        lipColor = lipColor,
        shape = ButtonShape,
        onClick = onClick,
        enabled = enabled,
        border = if (style == ButtonStyle.Soft && enabled) palette.line else null,
        modifier = modifier.defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 56.dp)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (glyph != null) {
                GlyphIcon(glyph, content, size = 20.dp, strokeWidth = 2.4f)
                Spacer(Modifier.width(10.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
        }
    }
}

/** A tappable round blob with a drawn glyph. */
@Composable
fun GlyphButton(
    glyph: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val palette = Lately.palette
    ChunkySurface(
        color = palette.surface,
        lipColor = palette.line,
        shape = CircleShape,
        onClick = onClick,
        lip = 3.dp,
        border = palette.line,
        modifier = modifier.semantics { this.contentDescription = contentDescription }
    ) {
        Box(Modifier.size(size), contentAlignment = Alignment.Center) {
            GlyphIcon(glyph, palette.ink, size = 22.dp, strokeWidth = 2.2f)
        }
    }
}

/** A softly morphing blob holding a glyph, with a darker lip. Used for area badges. */
@Composable
fun GlyphBlob(
    glyph: String,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    seed: Int = 3,
    alive: Boolean = false,
    shade: Color? = null,
    inkColor: Color = FaceInk
) {
    val motion = rememberMotionEnabled()
    // Kept as State and read only while drawing, so the blob redraws without recomposing.
    val phase: State<Float> = if (alive && motion) {
        rememberInfiniteTransition(label = "blob").animateFloat(
            0f, (2 * Math.PI).toFloat(),
            infiniteRepeatable(tween(5600, easing = LinearEasing), RepeatMode.Restart),
            label = "blobPhase"
        )
    } else remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val lip = this.size.height * 0.06f
                val w = this.size.width
                val h = this.size.height - lip
                val path = blobPath(w, h, seed, 0.09f, phase.value)
                if (shade != null) {
                    translate(0f, lip) { drawPath(path, shade) }
                }
                drawPath(path, color)
            },
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, inkColor, size = size * 0.46f, strokeWidth = 2.3f)
    }
}

@Composable
fun LatelyCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = Lately.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                // A quiet lip under every card, the same depth language as the buttons.
                translate(0f, 3.dp.toPx()) {
                    drawOutline(CardShape.createOutline(size, layoutDirection, this), palette.line)
                }
            }
            .background(palette.surface, CardShape)
            .border(1.dp, palette.line, CardShape)
            .padding(20.dp)
    ) { content() }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = Lately.palette.ink,
        modifier = modifier
    )
}

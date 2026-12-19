package com.lately.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.ButtonShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.rememberMotionEnabled

enum class ButtonStyle { Primary, Soft }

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
        targetValue = when {
            !enabled -> palette.surfaceHigh
            style == ButtonStyle.Primary -> palette.accent
            else -> palette.surfaceHigh
        },
        animationSpec = tween(Motion.Standard), label = "buttonColor"
    )
    val content by animateColorAsState(
        targetValue = when {
            !enabled -> palette.inkSoft
            style == ButtonStyle.Primary -> palette.onAccent
            else -> palette.ink
        },
        animationSpec = tween(Motion.Standard), label = "buttonContent"
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .bouncy(enabled = enabled, onClick = onClick)
            .background(container, ButtonShape)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (glyph != null) {
            GlyphIcon(glyph, content, size = 20.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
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
    Box(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription }
            .bouncy(onClick = onClick)
            .background(palette.surfaceHigh, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, palette.ink, size = 22.dp)
    }
}

/** A living, softly morphing blob holding a glyph. Used for area badges. */
@Composable
fun GlyphBlob(
    glyph: String,
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    seed: Int = 3,
    alive: Boolean = false,
    inkColor: Color = FaceInk
) {
    val motion = rememberMotionEnabled()
    // Kept as State and read only while drawing, so the blob redraws without recomposing.
    val phase: State<Float> = if (alive && motion) {
        rememberInfiniteTransition(label = "blob").animateFloat(
            0f, (2 * Math.PI).toFloat(),
            infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
            label = "blobPhase"
        )
    } else remember { mutableFloatStateOf(0f) }
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                drawPath(blobPath(this.size.width, this.size.height, seed, 0.09f, phase.value), color)
            },
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, inkColor, size = size * 0.46f)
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
            .background(palette.surface, CardShape)
            .border(1.dp, palette.line, CardShape)
            .padding(20.dp)
    ) { content() }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Lately.palette.inkSoft,
        modifier = modifier
    )
}

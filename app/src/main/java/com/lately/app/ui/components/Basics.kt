package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Mood
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.ButtonShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.primaryTextOnOutline
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.surfaceStyle
import com.lately.app.ui.theme.tone
import com.lately.app.domain.model.parseHexColor

enum class ButtonStyle { Primary, Soft }

/** Flat button: one solid color, no outline, no shadow. Pressing shrinks it a touch. */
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
            else -> palette.surfaceHigh
        }, Motion.color(), label = "buttonColor"
    )
    val content by animateColorAsState(
        when {
            !enabled -> palette.inkSoft
            style == ButtonStyle.Primary -> if (primaryTextOnOutline()) palette.accent else palette.onAccent
            else -> palette.ink
        }, Motion.color(), label = "buttonContent"
    )
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .bouncy(enabled = enabled, onClick = onClick)
            .surfaceStyle(container, ButtonShape, raised = style == ButtonStyle.Primary && enabled)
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

/** A tappable round button with a drawn glyph. Always at least 48dp to touch. */
@Composable
fun GlyphButton(
    glyph: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    container: Color = Lately.palette.surfaceHigh,
    tint: Color = Lately.palette.ink
) {
    Box(
        modifier = modifier
            .size(size.coerceAtLeast(48.dp))
            .semantics { this.contentDescription = contentDescription }
            .bouncy(onClick = onClick)
            .surfaceStyle(container, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, tint, size = 22.dp, strokeWidth = 2.2f)
    }
}

/** A softly morphing blob holding a glyph. Used for area badges. Flat, one color. */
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
            infiniteRepeatable(tween(5600, easing = LinearEasing), RepeatMode.Restart),
            label = "blobPhase"
        )
    } else remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind { drawPath(blobPath(this.size.width, this.size.height, seed, 0.09f, phase.value), color) },
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, inkColor, size = size * 0.46f, strokeWidth = 2.3f)
    }
}

/** A flat card: one solid surface. Pass [onClick] to make it tappable. */
@Composable
fun LatelyCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    val palette = Lately.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.bouncy(pressScale = 0.98f, onClick = onClick) else Modifier)
            .surfaceStyle(palette.surface, CardShape)
            .padding(contentPadding)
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

/** Header for full-screen pages: a back button, a title, and optional trailing content. */
@Composable
fun PageTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backGlyph: String = "back",
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlyphButton(backGlyph, if (backGlyph == "close") "Close" else "Back", onBack)
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f),
            maxLines = 1
        )
        trailing()
    }
}

/** A friendly empty page: a sleeping Blossom, a line of copy and one clear action. */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    val palette = Lately.palette
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SleepingBlossom(Modifier.size(150.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
        if (actionLabel != null) {
            Spacer(Modifier.height(20.dp))
            LatelyButton(actionLabel, onAction, glyph = "plus")
        }
    }
}

/** A drawn mood face on a flat tinted blob. */
@Composable
fun MoodBadge(
    mood: Mood,
    size: Dp,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    val palette = Lately.palette
    val tone = palette.tone(parseHexColor(mood.hex))
    val fill by animateColorAsState(if (selected) tone.fill else tone.empty, Motion.color(), label = "moodFill")
    // Selection also changes size, so it never relies on color alone.
    val scale by animateFloatAsState(if (selected) 1.08f else 1f, Motion.tactile(), label = "moodScale")
    Box(
        modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .background(fill, BlobShape(seed = mood.ordinal + 3, wobble = 0.07f))
            // A ring in the mood color keeps the badge defined on dark backgrounds.
            .border(1.6.dp, tone.line.copy(alpha = if (selected) 0f else 0.8f), BlobShape(seed = mood.ordinal + 3, wobble = 0.07f)),
        contentAlignment = Alignment.Center
    ) {
        MoodFace(mood.expression, Modifier.size(size * 0.78f), ink = if (selected) FaceInk else palette.ink)
    }
}

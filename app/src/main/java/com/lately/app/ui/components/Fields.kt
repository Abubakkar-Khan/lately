package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FieldShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.surfaceStyle
import com.lately.app.ui.theme.rememberMotionEnabled

private val ErrorColor = Color(0xFFFF8A80)

/** Flat input: a solid field that gains an accent outline only while focused. */
@Composable
fun LatelyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val palette = Lately.palette
    var focused by remember { mutableStateOf(false) }
    val outline by animateColorAsState(
        when {
            error != null -> ErrorColor
            focused -> palette.accent
            else -> Color.Transparent
        }, Motion.color(), label = "fieldOutline"
    )
    Column(modifier) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
            cursorBrush = SolidColor(palette.accent),
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, FieldShape)
                        .border(2.dp, outline, FieldShape)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                    }
                    inner()
                }
            }
        )
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorColor,
                modifier = Modifier.padding(start = 6.dp, top = 6.dp)
            )
        }
    }
}

/** A flat pill with a drawn glyph. It fills with [color] when selected. */
@Composable
fun AreaChip(
    name: String,
    glyph: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onColor: Color = FaceInk
) {
    val palette = Lately.palette
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 15.dp, bottomEnd = 24.dp, bottomStart = 17.dp)
    val fill by animateColorAsState(if (selected) color else palette.surface, Motion.color(), label = "chipFill")
    val content by animateColorAsState(if (selected) onColor else palette.ink, Motion.color(), label = "chipContent")
    Row(
        modifier = modifier
            .semantics { this.selected = selected; contentDescription = name }
            .bouncy(role = Role.Checkbox, onClick = onClick)
            .surfaceStyle(fill, shape, raised = selected)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlyphIcon(glyph, content, size = 20.dp, strokeWidth = 2.3f)
        Text(name, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
    }
}

/** A text-only choice pill, for single or multiple selection. */
@Composable
fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Lately.palette.accent,
    onColor: Color = Lately.palette.onAccent
) {
    val palette = Lately.palette
    val fill by animateColorAsState(if (selected) color else palette.surface, Motion.color(), label = "pillFill")
    val content by animateColorAsState(if (selected) onColor else palette.ink, Motion.color(), label = "pillContent")
    // A chosen pill pops a little, then settles.
    val pop by androidx.compose.animation.core.animateFloatAsState(if (selected) 1.06f else 1f, Motion.jelly(), label = "pillPop")
    Box(
        modifier = modifier
            .semantics { this.selected = selected; contentDescription = label }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .graphicsLayer { scaleX = pop; scaleY = pop }
            .surfaceStyle(fill, RoundedCornerShape(50), raised = selected)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
    }
}

/** Small round glyph picker tile, used when making a custom area. */
@Composable
fun GlyphChoice(
    glyph: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val fill by animateColorAsState(if (selected) palette.accent else palette.surface, Motion.color(), label = "glyphFill")
    val tint by animateColorAsState(if (selected) palette.onAccent else palette.ink, Motion.color(), label = "glyphTint")
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { this.selected = selected; contentDescription = "Icon $glyph" }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .background(fill, BlobShape(seed = glyph.length + glyph.first().code % 7)),
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, tint, size = 22.dp)
    }
}

/** A flat on/off switch: the thumb glides on a soft spring. */
@Composable
fun LatelySwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val track by animateColorAsState(if (checked) palette.accent else palette.surfaceHigh, Motion.color(), label = "track")
    val thumb by animateColorAsState(if (checked) palette.onAccent else palette.inkSoft, Motion.color(), label = "thumb")
    val slide by androidx.compose.animation.core.animateFloatAsState(if (checked) 1f else 0f, if (motion) Motion.tactile() else snap(), label = "thumbX")
    val x = 22.dp * slide
    Box(
        modifier = modifier
            .size(width = 56.dp, height = 48.dp)
            .semantics {
                role = Role.Switch
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .bouncy(role = Role.Switch, pressScale = 0.94f) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(width = 52.dp, height = 30.dp).background(track, CircleShape)) {
            Box(
                Modifier
                    .offset { IntOffset((4.dp + x).roundToPx(), 4.dp.roundToPx()) }
                    .size(22.dp)
                    // The thumb stretches while it travels, like a drop of liquid.
                    .graphicsLayer { scaleX = 1f + 0.45f * kotlin.math.sin(Math.PI.toFloat() * slide.coerceIn(0f, 1f)) }
                    .background(thumb, CircleShape)
            )
        }
    }
}

/** One line in a settings list: an icon, a title with an optional hint, and something on the right. */
@Composable
fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    glyph: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val palette = Lately.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.bouncy(pressScale = 0.98f, onClick = onClick) else Modifier)
            .surfaceStyle(palette.surface, CardShape)
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (glyph != null) {
            Box(Modifier.size(40.dp).background(palette.surfaceHigh, CircleShape), contentAlignment = Alignment.Center) {
                GlyphIcon(glyph, palette.ink, size = 20.dp)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
        }
        if (trailing != null) trailing()
        else if (onClick != null) GlyphIcon("chevron", palette.inkSoft, size = 20.dp)
    }
}

/** A flat multi-line field with a character limit. */
@Composable
fun LatelyTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minHeight: androidx.compose.ui.unit.Dp = 120.dp
) {
    val palette = Lately.palette
    var focused by remember { mutableStateOf(false) }
    val outline by animateColorAsState(if (focused) palette.accent else Color.Transparent, Motion.color(), label = "areaOutline")
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
        cursorBrush = SolidColor(palette.accent),
        modifier = modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = minHeight)
                    .background(palette.surface, FieldShape)
                    .border(2.dp, outline, FieldShape)
                    .padding(18.dp)
            ) {
                if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                inner()
            }
        }
    )
}

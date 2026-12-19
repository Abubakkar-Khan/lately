package com.lately.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FieldShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion

private val ErrorColor = Color(0xFFFF8A80)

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
    val borderColor by animateColorAsState(
        if (error != null) ErrorColor else palette.line, tween(Motion.Standard), label = "fieldBorder"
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
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, FieldShape)
                        .border(1.5.dp, borderColor, FieldShape)
                        .padding(horizontal = 18.dp, vertical = 17.dp)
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

/** A pill with a drawn glyph that fills with its color when selected. */
@Composable
fun AreaChip(
    name: String,
    glyph: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 15.dp, bottomEnd = 24.dp, bottomStart = 17.dp)
    val fill by animateColorAsState(if (selected) color else palette.surface, tween(Motion.Quick), label = "chipFill")
    val content by animateColorAsState(if (selected) FaceInk else palette.ink, tween(Motion.Quick), label = "chipContent")
    val scale by animateFloatAsState(if (selected) 1.04f else 1f, Motion.tactile(), label = "chipScale")
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { this.selected = selected; contentDescription = name }
            .bouncy(role = Role.Checkbox, onClick = onClick)
            .background(fill, shape)
            .border(1.5.dp, if (selected) color else palette.line, shape)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GlyphIcon(glyph, content, size = 20.dp)
        Text(name, style = MaterialTheme.typography.labelLarge, color = content, maxLines = 1)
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
    val fill by animateColorAsState(if (selected) palette.accent else palette.surfaceHigh, tween(Motion.Quick), label = "glyphFill")
    val tint by animateColorAsState(if (selected) palette.onAccent else palette.ink, tween(Motion.Quick), label = "glyphTint")
    Box(
        modifier = Modifier
            .size(46.dp)
            .semantics { this.selected = selected; contentDescription = "Icon $glyph" }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .background(fill, BlobShape(seed = glyph.length + glyph.first().code % 7)),
        contentAlignment = Alignment.Center
    ) {
        GlyphIcon(glyph, tint, size = 22.dp)
    }
}

package com.lately.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.ColorRules
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately

/** Name, icon and color: everything needed to add a custom part of life. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddAreaForm(
    usedColors: Collection<String>,
    existingNames: Collection<String>,
    onAdd: (AreaDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    var name by rememberSaveable { mutableStateOf("") }
    var glyph by rememberSaveable { mutableStateOf(AreaPresets.glyphChoices.first()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    var wheelOpen by rememberSaveable { mutableStateOf(false) }

    // Colors already used by another area are never offered, and a picked one that gets taken is dropped.
    val free = AreaPresets.palette.filter { ColorRules.conflict(it, usedColors) == null }
    val color = picked?.takeIf { ColorRules.conflict(it, usedColors) == null } ?: ColorRules.pickFree(usedColors, AreaPresets.palette)

    fun submit() {
        val problem = NameValidator.validate(name)
            ?: if (existingNames.any { it.equals(NameValidator.normalize(name), ignoreCase = true) }) {
                "You already have that one."
            } else null
        if (problem != null) {
            error = problem
            return
        }
        onAdd(AreaPresets.custom(name, glyph, usedColors, color))
        name = ""
        picked = null
        error = null
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LatelyTextField(
            value = name,
            onValueChange = { name = it; error = null },
            placeholder = "Name it, like Prayer or Gym",
            error = error,
            onImeAction = ::submit
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AreaPresets.glyphChoices.forEach { key ->
                GlyphChoice(key, selected = key == glyph, onClick = { glyph = key })
            }
        }
        Text("Color", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            free.forEach { hex ->
                ColorDot(parseHexColor(hex), hex == color, "Color $hex") { picked = hex }
            }
            // Any color on the wheel.
            Box(
                Modifier
                    .size(44.dp)
                    .semantics { contentDescription = "Pick any color on the wheel" }
                    .bouncy(role = Role.Button, pressScale = 0.9f) { wheelOpen = true }
                    .padding(4.dp)
                    .background(
                        Brush.sweepGradient(List(7) { Color.hsv(it * 60f % 360f, 0.7f, 1f) }),
                        CircleShape
                    )
            )
            if (picked != null && picked !in free) ColorDot(parseHexColor(color), true, "Chosen color") { wheelOpen = true }
        }
        LatelyButton("Add", onClick = ::submit, style = ButtonStyle.Soft, glyph = "plus", modifier = Modifier.fillMaxWidth())
    }

    if (wheelOpen) {
        WheelDialog(
            start = color,
            taken = usedColors,
            onDismiss = { wheelOpen = false },
            onUse = { picked = it; wheelOpen = false }
        )
    }
}

@Composable
fun ColorDot(color: Color, picked: Boolean, label: String, onClick: () -> Unit) {
    val palette = Lately.palette
    Box(
        Modifier
            .size(44.dp)
            .semantics { selected = picked; contentDescription = label }
            .bouncy(role = Role.RadioButton, pressScale = 0.9f, onClick = onClick)
            .then(if (picked) Modifier.border(3.dp, palette.ink, CircleShape) else Modifier)
            .padding(4.dp)
            .background(color, CircleShape)
    )
}

/**
 * A wheel in a dialog. "Use" stays off while the color is too close to one in [taken], and the
 * message says so, so nothing ends up looking the same as something else.
 */
@Composable
fun WheelDialog(
    start: String,
    taken: Collection<String>,
    onDismiss: () -> Unit,
    onUse: (String) -> Unit,
    title: String = "Pick a color",
    extraProblem: (String) -> String? = { null }
) {
    val palette = Lately.palette
    var current by remember { mutableStateOf(start) }
    val clash = ColorRules.conflict(current, taken)
    val problem = extraProblem(current)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().background(palette.surface, CardShape).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            ColorWheel(hex = start, onColor = { current = it })
            Box(
                Modifier.fillMaxWidth().size(44.dp)
                    .background(parseHexColor(current), CardShape)
                    .border(2.dp, if (clash != null) palette.inkSoft else palette.ink.copy(alpha = 0.0f), CardShape)
            )
            Text(
                if (clash != null) "Too close to a color you already use. Nudge the hue or brightness."
                else problem ?: "Looks distinct. Nice.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSoft
            )
            LatelyButton(
                "Use this color", onClick = { onUse(current) },
                enabled = clash == null && problem == null, modifier = Modifier.fillMaxWidth()
            )
            LatelyButton("Cancel", onClick = onDismiss, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}

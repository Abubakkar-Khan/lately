package com.lately.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.WheelDialog
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.CustomTheme
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LocalPalette
import com.lately.app.ui.theme.customPalette

private enum class Slot(val label: String) { Background("Background"), Text("Text"), Accent("Accent") }

/**
 * Make your own theme from three colors. A live preview shows Blossom on it. Saving is blocked
 * while the text is hard to read, the accent is hard to see, or two colors are too alike.
 */
@Composable
fun ThemeBuilderDialog(
    initial: CustomTheme?,
    onDismiss: () -> Unit,
    onSave: (CustomTheme) -> Unit
) {
    val outer = Lately.palette
    var name by remember { mutableStateOf(initial?.name ?: "My theme") }
    var bg by remember { mutableStateOf(initial?.bg ?: "#1A1426") }
    var ink by remember { mutableStateOf(initial?.ink ?: "#F4EEFF") }
    var accent by remember { mutableStateOf(initial?.accent ?: "#FF8FBF") }
    var editing by remember { mutableStateOf<Slot?>(null) }

    val problem = CustomTheme.problem(bg, ink, accent)
    val preview = remember(bg, ink, accent) {
        customPalette(parseHexColor(bg), parseHexColor(ink), parseHexColor(accent))
    }
    val demo = remember {
        listOf("#7DB4F5" to 3, "#A8D672" to 5, "#FFD166" to 2, "#F28BA8" to 4, "#B79CF2" to 3).mapIndexed { i, (hex, score) ->
            PetalData(LifeAreaEntity("tb$i", "", "leaf", hex, i), score)
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .background(outer.surface, CardShape)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Make your own theme", style = MaterialTheme.typography.headlineSmall)
            LatelyTextField(value = name, onValueChange = { name = it.take(20) }, placeholder = "Name it")

            // The preview wears the colors being edited.
            CompositionLocalProvider(LocalPalette provides preview) {
                Column(
                    Modifier.fillMaxWidth().background(preview.bg, CardShape).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LatelyFlower(
                        petals = demo, expression = Mood.HAPPY.expression,
                        modifier = Modifier.size(170.dp), ambient = false
                    )
                    Text("Lately looks like this", style = MaterialTheme.typography.titleMedium, color = preview.ink)
                    Text("Softer text sits here", style = MaterialTheme.typography.bodyMedium, color = preview.inkSoft)
                    Box(
                        Modifier.background(preview.accent, CardShape).padding(horizontal = 20.dp, vertical = 10.dp)
                    ) { Text("Accent", style = MaterialTheme.typography.labelLarge, color = preview.onAccent) }
                }
            }

            Slot.entries.forEach { slot ->
                val hex = when (slot) { Slot.Background -> bg; Slot.Text -> ink; Slot.Accent -> accent }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "${slot.label} color, $hex" }
                        .bouncy(role = Role.Button, pressScale = 0.98f) { editing = slot },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(40.dp).background(parseHexColor(hex), CircleShape).border(2.dp, outer.line, CircleShape))
                    Text(slot.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(hex, style = MaterialTheme.typography.bodyMedium, color = outer.inkSoft)
                }
            }

            Text(
                problem ?: "Readable and distinct. Ready to save.",
                style = MaterialTheme.typography.bodyMedium, color = outer.inkSoft
            )
            LatelyButton(
                "Save theme",
                onClick = { onSave(CustomTheme(name.trim().ifEmpty { "My theme" }, bg, ink, accent)) },
                enabled = problem == null, modifier = Modifier.fillMaxWidth()
            )
            LatelyButton("Cancel", onClick = onDismiss, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }

    editing?.let { slot ->
        val others = when (slot) {
            Slot.Background -> listOf(ink, accent)
            Slot.Text -> listOf(bg, accent)
            Slot.Accent -> listOf(bg, ink)
        }
        WheelDialog(
            start = when (slot) { Slot.Background -> bg; Slot.Text -> ink; Slot.Accent -> accent },
            taken = others,
            title = "${slot.label} color",
            onDismiss = { editing = null },
            onUse = {
                when (slot) { Slot.Background -> bg = it; Slot.Text -> ink = it; Slot.Accent -> accent = it }
                editing = null
            }
        )
    }
}

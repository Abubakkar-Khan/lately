package com.lately.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceColor
import com.lately.app.ui.theme.FaceStyle
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.paletteFor

/**
 * Pick a theme and dress Blossom, with a live preview. Used in onboarding and in You.
 * Nothing is locked and every choice can change any time.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookEditor(
    themeMode: String,
    look: FlowerLook,
    onTheme: (String) -> Unit,
    onLook: (FlowerLook) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val demo = remember {
        listOf("#7DB4F5" to 3, "#A8D672" to 5, "#FFD166" to 2, "#F28BA8" to 4, "#B79CF2" to 3).mapIndexed { i, (hex, score) ->
            PetalData(LifeAreaEntity("look$i", "", "leaf", hex, i), score)
        }
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LatelyFlower(
                petals = demo,
                expression = Mood.HAPPY.expression,
                look = look,
                ambient = false,
                modifier = Modifier.size(210.dp)
            )
        }

        Text("Theme", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeTile("Black", "DARK", themeMode, Modifier.weight(1f)) { onTheme("DARK") }
            ThemeTile("Dusk", "DUSK", themeMode, Modifier.weight(1f)) { onTheme("DUSK") }
            ThemeTile("Light", "LIGHT", themeMode, Modifier.weight(1f)) { onTheme("LIGHT") }
        }

        Text("Petal shape", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PetalShape.entries.forEach {
                ChoicePill(it.label, look.shape == it, { onLook(look.copy(shape = it)) })
            }
        }

        Text("Petal fill", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FillStyle.entries.forEach {
                ChoicePill(it.label, look.fill == it, { onLook(look.copy(fill = it)) })
            }
        }

        Text("Face", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FaceStyle.entries.forEach {
                ChoicePill(it.label, look.face == it, { onLook(look.copy(face = it)) })
            }
        }

        Text("Face color", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FaceColor.entries.forEach { c ->
                val picked = look.color == c
                Box(
                    Modifier
                        .size(48.dp)
                        .semantics { selected = picked; contentDescription = c.label }
                        .bouncy(role = Role.RadioButton, pressScale = 0.9f) { onLook(look.copy(color = c)) }
                        .then(if (picked) Modifier.border(3.dp, palette.ink, CircleShape) else Modifier)
                        .padding(5.dp)
                        .background(c.color, CircleShape)
                )
            }
        }

        Text("Extras", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Accessory.entries.forEach {
                ChoicePill(it.label, look.accessory == it, { onLook(look.copy(accessory = it)) })
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
fun ThemeTile(
    label: String,
    mode: String,
    selectedMode: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val preview = paletteFor(mode)
    val picked = mode == selectedMode
    Column(
        modifier = modifier
            .semantics { selected = picked; contentDescription = "$label theme" }
            .bouncy(role = Role.RadioButton, pressScale = 0.96f, onClick = onClick)
            .background(preview.bg, CardShape)
            .then(if (picked) Modifier.border(3.dp, palette.accent, CardShape) else Modifier)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            Box(Modifier.size(26.dp).background(preview.accent, BlobShape(seed = 2)))
            Box(Modifier.size(26.dp).background(preview.surface, BlobShape(seed = 5)))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = preview.ink)
    }
}

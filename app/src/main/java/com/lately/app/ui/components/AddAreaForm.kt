package com.lately.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft

/** Name plus icon: everything needed to add a custom part of life. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddAreaForm(
    usedColors: Collection<String>,
    existingNames: Collection<String>,
    onAdd: (AreaDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var glyph by rememberSaveable { mutableStateOf(AreaPresets.glyphChoices.first()) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        val problem = NameValidator.validate(name)
            ?: if (existingNames.any { it.equals(NameValidator.normalize(name), ignoreCase = true) }) {
                "You already have that one."
            } else null
        if (problem != null) {
            error = problem
            return
        }
        onAdd(AreaPresets.custom(name, glyph, usedColors))
        name = ""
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
        LatelyButton("Add", onClick = ::submit, style = ButtonStyle.Soft, glyph = "plus", modifier = Modifier.fillMaxWidth())
    }
}

package com.lately.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.data.LocalAppPrefs
import com.lately.app.domain.CheckInQuestions
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelySwitch
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.theme.Lately

/** Choose which questions Blossom asks at the end of a check-in, and add your own. */
@Composable
fun QuestionsScreen() {
    val palette = Lately.palette
    val prefs = LocalAppPrefs.current ?: return
    var draft by remember { mutableStateOf("") }
    val off = CheckInQuestions.offDefaults(prefs)
    val custom = CheckInQuestions.custom(prefs)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "At the end of a check-in Blossom asks one question. It picks one that fits your mood, and you can always ask for another.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )

        Text("Yours", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        if (custom.isEmpty()) {
            Text("None yet. Write one below.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
        }
        custom.forEach { q ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(q, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                GlyphButton("trash", "Delete question", { CheckInQuestions.removeCustom(prefs, q) })
            }
        }
        LatelyTextField(
            value = draft, onValueChange = { draft = it.take(90) },
            placeholder = "Like: Did I move my body today?",
            onImeAction = { CheckInQuestions.addCustom(prefs, draft); draft = "" }
        )
        LatelyButton(
            "Add question", onClick = { CheckInQuestions.addCustom(prefs, draft); draft = "" },
            enabled = draft.isNotBlank(), glyph = "plus", modifier = Modifier.fillMaxWidth()
        )

        Text("Blossom's questions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
        CheckInQuestions.defaults.forEachIndexed { i, q ->
            SettingRow(
                q.text, subtitle = q.hint,
                trailing = { LatelySwitch(i !in off, { CheckInQuestions.setDefaultOn(prefs, i, it) }, q.text) }
            )
        }
    }
}

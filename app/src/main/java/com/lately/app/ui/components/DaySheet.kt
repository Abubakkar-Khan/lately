package com.lately.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.DayDetail
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.SheetShape
import com.lately.app.ui.theme.areaTone
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Everything recorded on one day: mood, area scores and the note. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaySheet(detail: DayDetail, onDismiss: () -> Unit) {
    val palette = Lately.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = palette.surface,
        contentColor = palette.ink
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                detail.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())),
                style = MaterialTheme.typography.headlineMedium
            )
            val mood = detail.mood
            if (mood != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MoodBadge(mood, 48.dp, selected = true)
                    Column {
                        Text("${mood.label}, ${detail.strength.label.lowercase()}", style = MaterialTheme.typography.titleMedium)
                        if (detail.contexts.isNotEmpty()) {
                            Text(detail.contexts.joinToString(", ") { it.label }, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                        }
                    }
                }
            }
            detail.scores.forEach { (area, score) ->
                val tone = areaTone(area.hexColor)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlyphBlob(area.iconKey, tone.fill, 40.dp, seed = area.name.length + 1)
                    Text(area.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("$score of 5", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                }
            }
            if (detail.note.isNotBlank()) Text(detail.note, style = MaterialTheme.typography.bodyLarge)
            if (mood == null && detail.scores.isEmpty() && detail.note.isBlank()) {
                Text("A quiet check-in.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
            }
        }
    }
}

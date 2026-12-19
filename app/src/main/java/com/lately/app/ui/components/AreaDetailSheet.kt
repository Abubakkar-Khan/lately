package com.lately.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.AreaWeek
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.SheetShape

/** Seven days of one area, with a plain-words summary. Shown from Today and Lately. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AreaDetailSheet(
    week: AreaWeek,
    onDismiss: () -> Unit
) {
    val palette = Lately.palette
    val color = parseHexColor(week.area.hexColor)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = palette.surface,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                GlyphBlob(week.area.iconKey, color, 64.dp, seed = week.area.name.length, alive = true)
                Column {
                    Text(week.area.name, style = MaterialTheme.typography.headlineMedium)
                    Text("Last 7 days", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
            }
            WeeklyBarChart(days = week.days, color = color)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(week.summary, style = MaterialTheme.typography.titleMedium)
                Text(week.highlight, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

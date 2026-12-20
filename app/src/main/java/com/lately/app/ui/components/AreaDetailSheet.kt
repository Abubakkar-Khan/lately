package com.lately.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import com.lately.app.domain.model.AreaRangeDetail
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.SheetShape
import com.lately.app.ui.theme.areaTone

/** One area over the chosen range, with a plain-words summary and the person's own aim for it. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AreaDetailSheet(
    detail: AreaRangeDetail,
    onGoal: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = Lately.palette
    val tone = areaTone(detail.area.hexColor)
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
                GlyphBlob(detail.area.iconKey, tone.fill, 64.dp, seed = detail.area.name.length, alive = true)
                Column {
                    Text(detail.area.name, style = MaterialTheme.typography.headlineMedium)
                    Text(detail.rangeLabel, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
            }
            RangeBarChart(buckets = detail.buckets, tone = tone, goal = detail.area.goal)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(detail.summary, style = MaterialTheme.typography.titleMedium)
                Text(detail.highlight, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                if (detail.goalNote != null) {
                    Text(detail.goalNote, style = MaterialTheme.typography.bodyMedium, color = palette.ink)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your aim for ${detail.area.name}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Optional. The score you'd like it to usually get. It's just a guide.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoicePill("None", detail.area.goal == 0, { onGoal(0) })
                    for (g in 1..5) ChoicePill("$g", detail.area.goal == g, { onGoal(g) })
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

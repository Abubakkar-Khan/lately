package com.lately.app.ui.lately

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.AreaDetailSheet
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.SectionLabel
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.Lately
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun LatelyInsightsScreen(viewModel: LatelyViewModel) {
    val palette = Lately.palette
    val ui by viewModel.ui.collectAsState()
    val selectedWeek by viewModel.selectedWeek.collectAsState()

    OnResume(viewModel::refreshDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Column(Modifier.reveal(0)) {
            Text("Lately", style = MaterialTheme.typography.displayMedium)
            val days = ui?.checkInDays ?: 0
            Text(
                text = if (days == 0) "The last 7 days" else "The last 7 days, $days check-in${if (days == 1) "" else "s"}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.inkSoft
            )
        }
        Spacer(Modifier.height(12.dp))

        val state = ui
        if (state != null) {
            Box(Modifier.fillMaxWidth().reveal(1), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = state.petals,
                    faceAverage = state.faceAverage,
                    modifier = Modifier.fillMaxWidth(0.78f),
                    bloomKey = state.petals.map { it.area.id to it.score },
                    selectedAreaId = selectedWeek?.area?.id,
                    onPetalClick = viewModel::selectArea
                )
            }

            if (state.checkInDays == 0) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Nothing to show yet.",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Your first check-in fills this in.",
                    style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
            } else {
                Spacer(Modifier.height(24.dp))
                state.insights.forEachIndexed { index, insight ->
                    val area = state.rows.firstOrNull { it.area.id == insight.areaId }?.area
                    LatelyCard(Modifier.reveal(index + 2).padding(bottom = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (area != null) GlyphBlob(area.iconKey, parseHexColor(area.hexColor), 48.dp, seed = index + 5)
                            Column(Modifier.weight(1f)) {
                                SectionLabel(insight.title)
                                Spacer(Modifier.height(4.dp))
                                Text(insight.body, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            if (state.rows.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                SectionLabel("By area", Modifier.padding(bottom = 12.dp))
                state.rows.forEachIndexed { index, row ->
                    AreaRowItem(row, index) { viewModel.selectArea(row.area.id) }
                }
            }

            if (state.notes.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                SectionLabel("Your notes", Modifier.padding(bottom = 12.dp))
                state.notes.forEach { entry ->
                    LatelyCard(Modifier.padding(bottom = 12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = runCatching {
                                    LocalDate.parse(entry.dateString)
                                        .format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
                                }.getOrDefault(entry.dateString),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.inkSoft
                            )
                            Text(entry.note, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(140.dp))
    }

    selectedWeek?.let { AreaDetailSheet(week = it, onDismiss = viewModel::dismissArea) }
}

@Composable
private fun AreaRowItem(row: AreaRow, index: Int, onClick: () -> Unit) {
    val palette = Lately.palette
    val color = parseHexColor(row.area.hexColor)
    val summary = row.average?.let { "%.1f of 5".format(Locale.getDefault(), it) } ?: "No check-ins"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .reveal(index)
            .semantics(mergeDescendants = true) { contentDescription = "${row.area.name}, $summary" }
            .bouncy(onClick = onClick)
            .background(palette.surface, com.lately.app.ui.theme.CardShape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlyphBlob(row.area.iconKey, color, 44.dp, seed = row.area.name.length + 1)
        Column(Modifier.weight(1f)) {
            Text(row.area.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(summary, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
        }
        MiniBars(row.days, color)
    }
}

@Composable
private fun MiniBars(days: List<Int?>, color: androidx.compose.ui.graphics.Color) {
    val palette = Lately.palette
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(32.dp)) {
        days.forEach { score ->
            if (score == null) {
                Box(Modifier.width(6.dp).height(6.dp).background(palette.line, RoundedCornerShape(50)))
            } else {
                Box(Modifier.width(6.dp).height((6 + 5 * score).dp).background(color, RoundedCornerShape(50)))
            }
        }
    }
}

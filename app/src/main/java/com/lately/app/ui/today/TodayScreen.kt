package com.lately.app.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.WeekDot
import com.lately.app.ui.components.AreaDetailSheet
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.SectionLabel
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.Lately
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    userName: String,
    onStartCheckIn: () -> Unit
) {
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
            Text(
                text = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMM", Locale.getDefault())),
                style = MaterialTheme.typography.labelSmall,
                color = palette.inkSoft
            )
            Spacer(Modifier.height(2.dp))
            Text(greeting(), style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
            Text(userName, style = MaterialTheme.typography.displayMedium, maxLines = 1)
        }

        Spacer(Modifier.height(12.dp))

        val state = ui
        if (state != null) {
            Box(Modifier.fillMaxWidth().reveal(1), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = state.petals,
                    faceAverage = state.faceAverage,
                    modifier = Modifier.fillMaxWidth(0.9f),
                    bloomKey = state.petals.map { it.area.id to it.score },
                    selectedAreaId = selectedWeek?.area?.id,
                    onPetalClick = viewModel::selectArea
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth().reveal(2),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val headline = when {
                    state.petals.isEmpty() -> "Your flower is waiting."
                    state.checkedInToday -> "Nice. That's today."
                    else -> "How are things lately?"
                }
                val sub = when {
                    state.petals.isEmpty() -> "Add a part of life in You to grow your first petal."
                    state.checkedInToday -> "Tap a petal to see its week."
                    else -> "Give each part of life a score. It takes a minute."
                }
                Text(headline, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(sub, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                if (state.petals.isNotEmpty()) {
                    LatelyButton(
                        text = if (state.checkedInToday) "Update today" else "Check in",
                        onClick = onStartCheckIn,
                        style = if (state.checkedInToday) ButtonStyle.Soft else ButtonStyle.Primary,
                        glyph = if (state.checkedInToday) null else "plus",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            LatelyCard(Modifier.reveal(3)) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionLabel("This week")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.week.forEachIndexed { index, dot -> WeekBlob(dot, index) }
                    }
                }
            }
        }

        Spacer(Modifier.height(140.dp))
    }

    selectedWeek?.let { week ->
        AreaDetailSheet(week = week, onDismiss = viewModel::dismissArea)
    }
}

@Composable
private fun WeekBlob(dot: WeekDot, index: Int) {
    val palette = Lately.palette
    val average = dot.average
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val base = Modifier.size(36.dp)
        if (average == null) {
            Box(base.border(1.5.dp, palette.line, BlobShape(seed = index + 2)))
        } else {
            val alpha = 0.3f + 0.7f * ((average - 1f) / 4f)
            Box(base.background(palette.accent.copy(alpha = alpha), BlobShape(seed = index + 2)))
        }
        Text(
            dot.label,
            style = MaterialTheme.typography.labelSmall,
            color = if (dot.isToday) palette.ink else palette.inkSoft
        )
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning,"
    in 12..16 -> "Good afternoon,"
    else -> "Good evening,"
}

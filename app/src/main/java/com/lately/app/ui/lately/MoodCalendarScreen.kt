package com.lately.app.ui.lately

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.CalendarDay
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.DaySheet
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.PageTopBar
import com.lately.app.ui.components.SegmentedPills
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.tone
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The mood calendar: every day as a little face, a month at a time, or the year at a glance. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodCalendarScreen(viewModel: MoodCalendarViewModel, onBack: () -> Unit) {
    val palette = Lately.palette
    val mode by viewModel.modeState.collectAsState()
    val month by viewModel.monthUi.collectAsState()
    val year by viewModel.yearUi.collectAsState()
    val dayDetail by viewModel.selectedDayDetail.collectAsState()
    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        PageTopBar("Mood calendar", onBack = onBack)
        Spacer(Modifier.height(8.dp))
        SegmentedPills(
            options = CalendarMode.entries.map { it.label },
            selected = mode.ordinal,
            onSelect = { viewModel.setMode(CalendarMode.entries[it]) }
        )
        Spacer(Modifier.height(16.dp))

        AnimatedContent(
            targetState = mode,
            transitionSpec = { fadeIn(Motion.enter()) togetherWith fadeOut(Motion.exit()) },
            label = "calendarMode"
        ) { m ->
            Column {
                when (m) {
                    CalendarMode.Month -> month?.let { ui ->
                        LatelyCard(Modifier.reveal(0)) { MonthGrid(ui, viewModel::shiftMonth, viewModel::selectDay) }
                        Spacer(Modifier.height(16.dp))
                        ui.topMood?.let { (mood, count) ->
                            LatelyCard(Modifier.reveal(1)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    MoodBadge(mood, 48.dp, selected = true)
                                    Text(
                                        "Mostly ${mood.label.lowercase()} this month, on $count ${if (count == 1) "day" else "days"}.",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    CalendarMode.Year -> year?.let { ui ->
                        LatelyCard(Modifier.reveal(0)) {
                            YearGrid(ui, viewModel::shiftYear, viewModel::openMonth)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Moods", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.lately.app.domain.Mood.entries.forEach { mood ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MoodBadge(mood, 28.dp, selected = true)
                    Text(mood.label, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    dayDetail?.let { DaySheet(it, onDismiss = viewModel::dismissDay) }
}

@Composable
private fun MonthGrid(ui: MonthUi, onShift: (Int) -> Unit, onSelect: (LocalDate) -> Unit) {
    val palette = Lately.palette
    val today = LocalDate.now()
    val lead = ui.month.atDay(1).dayOfWeek.value - 1 // Monday first
    val cells: List<CalendarDay?> = List(lead) { null } + ui.days
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlyphButton("back", "Previous month", { onShift(-1) })
            Text(
                ui.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
                style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            if (ui.canGoNext) GlyphButton("chevron", "Next month", { onShift(1) }) else Spacer(Modifier.size(48.dp))
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                Text(it, style = MaterialTheme.typography.labelSmall, color = palette.inkSoft, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until 7) {
                    val day = week.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                        if (day != null) DayCell(day, isToday = day.date == today, onClick = { onSelect(day.date) })
                    }
                }
            }
        }
        Text(
            "Tap a day to see it. A face is the mood you picked; a colored day without one is a check-in.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )
    }
}

@Composable
private fun DayCell(day: CalendarDay, isToday: Boolean, onClick: () -> Unit) {
    val palette = Lately.palette
    val shape = BlobShape(seed = day.date.dayOfMonth, wobble = 0.06f)
    val label = day.date.format(DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())) +
        (day.mood?.let { ", ${it.label}" } ?: if (day.checkedIn) ", checked in" else ", no check-in")
    Box(
        Modifier
            .fillMaxSize()
            .padding(1.dp)
            .semantics { contentDescription = label }
            .then(if (day.checkedIn) Modifier.bouncy(pressScale = 0.9f, onClick = onClick) else Modifier)
            .then(if (isToday) Modifier.border(2.dp, palette.ink, shape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        when {
            day.mood != null -> MoodBadge(day.mood, 40.dp, selected = true)
            day.checkedIn -> Box(
                Modifier.fillMaxSize().background(palette.accent.copy(alpha = 0.35f + 0.65f * (((day.average ?: 3f) - 1f) / 4f)), shape),
                contentAlignment = Alignment.Center
            ) { Text("${day.date.dayOfMonth}", style = MaterialTheme.typography.labelSmall, color = FaceInk) }
            else -> Text("${day.date.dayOfMonth}", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
        }
    }
}

@Composable
private fun YearGrid(ui: YearUi, onShift: (Int) -> Unit, onOpenMonth: (Int) -> Unit) {
    val palette = Lately.palette
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlyphButton("back", "Previous year", { onShift(-1) })
            Text(
                "${ui.year}",
                style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            if (ui.canGoNext) GlyphButton("chevron", "Next year", { onShift(1) }) else Spacer(Modifier.size(48.dp))
        }
        ui.months.chunked(3).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEachIndexed { colIndex, days ->
                    val monthNumber = rowIndex * 3 + colIndex + 1
                    MiniMonth(monthNumber, days, Modifier.weight(1f)) { onOpenMonth(monthNumber) }
                }
            }
        }
        Text(
            "${ui.moodDays} ${if (ui.moodDays == 1) "day" else "days"} with a mood in ${ui.year}. Tap a month to open it.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )
    }
}

@Composable
private fun MiniMonth(monthNumber: Int, days: List<CalendarDay>, modifier: Modifier, onClick: () -> Unit) {
    val palette = Lately.palette
    val name = java.time.Month.of(monthNumber).getDisplayName(java.time.format.TextStyle.SHORT, Locale.getDefault())
    val lead = days.firstOrNull()?.date?.dayOfWeek?.value?.minus(1) ?: 0
    val colors: List<Color> = days.map { d ->
        when {
            d.mood != null -> palette.tone(parseHexColor(d.mood.hex)).fill
            d.checkedIn -> palette.accent.copy(alpha = 0.35f + 0.65f * (((d.average ?: 3f) - 1f) / 4f))
            else -> palette.surfaceHigh
        }
    }
    Column(
        modifier
            .semantics { contentDescription = "$name, tap to open" }
            .bouncy(pressScale = 0.96f, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(name, style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
        Canvas(Modifier.fillMaxWidth().aspectRatio(7f / 6f)) {
            val cell = size.width / 7f
            val dot = cell * 0.74f
            colors.forEachIndexed { i, c ->
                val slot = lead + i
                val x = (slot % 7) * cell + (cell - dot) / 2f
                val y = (slot / 7) * cell + (cell - dot) / 2f
                drawRoundRect(c, Offset(x, y), Size(dot, dot), CornerRadius(dot * 0.4f))
            }
        }
    }
}

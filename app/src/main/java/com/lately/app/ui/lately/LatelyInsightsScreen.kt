package com.lately.app.ui.lately

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.navigationBarsPadding
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.PageBlossom
import com.lately.app.ui.theme.tone
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.PageTopBar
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
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.model.BucketScore
import com.lately.app.domain.model.RangeKind
import com.lately.app.ui.components.AreaDetailSheet
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.SectionLabel
import com.lately.app.ui.components.SegmentedPills
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun LatelyInsightsScreen(viewModel: LatelyViewModel, onOpenMoodCalendar: () -> Unit) {
    val palette = Lately.palette
    val ui by viewModel.ui.collectAsState()
    val detail by viewModel.selectedDetail.collectAsState()
    val firstCheckIn by viewModel.firstCheckIn.collectAsState()
    val weekMoods by viewModel.weekMoods.collectAsState()
    val keepsakes by viewModel.keepsakes.collectAsState()
    var pickingCustom by rememberSaveable { mutableStateOf(false) }

    OnResume(viewModel::refreshDate)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Text("Lately", style = MaterialTheme.typography.displayMedium, modifier = Modifier.weight(1f))
            PageBlossom(com.lately.app.domain.Mood.FOCUSED.expression)
        }
        val state = ui
        AnimatedContent(
            targetState = state?.rangeLabel.orEmpty() to (state?.checkInDays ?: 0),
            transitionSpec = {
                (fadeIn(Motion.enter(Motion.Standard)) + slideInVertically(Motion.enter(Motion.Standard)) { it / 2 }) togetherWith
                    fadeOut(Motion.exit())
            },
            label = "rangeLabel"
        ) { (label, days) ->
            Text(
                text = if (days == 0) label else "$label, $days check-in${if (days == 1) "" else "s"}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.inkSoft
            )
        }
        Spacer(Modifier.height(16.dp))

        val kinds = RangeKind.entries
        SegmentedPills(
            options = kinds.map { it.label },
            selected = kinds.indexOf(state?.kind ?: RangeKind.Week),
            onSelect = { index ->
                val kind = kinds[index]
                if (kind == RangeKind.Custom) pickingCustom = true else viewModel.setKind(kind)
            },
            modifier = Modifier.reveal(1)
        )

        if (state != null) {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().reveal(2), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = state.petals,
                    expression = state.expression,
                    modifier = Modifier.fillMaxWidth(0.72f),
                    bloomKey = "lately",
                    selectedAreaId = detail?.area?.id,
                    onPetalClick = viewModel::selectArea
                )
            }

            if (state.checkInDays == 0) {
                Text(
                    "Nothing here yet.",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Check-ins in this range will fill your flower.",
                    style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft,
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
            }

            if (state.insights.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                state.insights.forEachIndexed { index, insight ->
                    val area = state.rows.firstOrNull { it.area.id == insight.areaId }?.area ?: return@forEachIndexed
                    val tone = areaTone(area.hexColor)
                    LatelyCard(Modifier.reveal(index + 3).padding(bottom = 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            GlyphBlob(area.iconKey, tone.fill, 52.dp, seed = index + 5)
                            Column(Modifier.weight(1f)) {
                                Text(insight.title, style = MaterialTheme.typography.titleMedium, color = palette.inkSoft)
                                Spacer(Modifier.height(2.dp))
                                Text(insight.body, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            }

            if (state.moods.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("Moods", Modifier.padding(bottom = 12.dp))
                LatelyCard(Modifier.reveal(4)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.moods.take(4).forEach { (mood, count) ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MoodBadge(mood, 40.dp, selected = true)
                                Text(mood.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "$count ${if (count == 1) "day" else "days"}",
                                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            SectionLabel("Mood calendar", Modifier.padding(bottom = 12.dp))
            LatelyCard(Modifier.reveal(4), onClick = onOpenMoodCalendar) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Every day as a little face", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        GlyphIcon("chevron", palette.inkSoft, size = 20.dp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        weekMoods.forEach { mood ->
                            if (mood != null) MoodBadge(mood, 38.dp, selected = true)
                            else Box(Modifier.size(38.dp).background(palette.surfaceHigh, com.lately.app.ui.theme.BlobShape(seed = 3)))
                        }
                    }
                }
            }

            if (keepsakes.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("Keepsakes", Modifier.padding(bottom = 12.dp))
                keepsakes.forEachIndexed { index, k ->
                    val tone = palette.tone(com.lately.app.domain.model.parseHexColor(k.hex))
                    LatelyCard(Modifier.reveal(index).padding(bottom = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            GlyphBlob(k.glyph, tone.fill, 48.dp, seed = index + 11, alive = true)
                            Column(Modifier.weight(1f)) {
                                Text(k.title, style = MaterialTheme.typography.titleMedium)
                                Text(k.note, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                            }
                        }
                    }
                }
            }
            if (state.rows.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("By area", Modifier.padding(bottom = 12.dp))
                state.rows.forEachIndexed { index, row ->
                    AreaRowItem(row, index) { viewModel.selectArea(row.area.id) }
                }
            }

            if (state.notes.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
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

    detail?.let { d -> AreaDetailSheet(detail = d, onGoal = { viewModel.setGoal(d.area.id, it) }, onDismiss = viewModel::dismissArea) }

    if (pickingCustom) {
        CustomRangeDialog(
            earliest = firstCheckIn,
            initialStart = ui?.range?.start,
            initialEnd = ui?.range?.end,
            onDismiss = { pickingCustom = false },
            onConfirm = { s, e ->
                pickingCustom = false
                viewModel.setCustom(s, e)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomRangeDialog(
    earliest: LocalDate?,
    initialStart: LocalDate?,
    initialEnd: LocalDate?,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit
) {
    val palette = Lately.palette
    fun LocalDate.millis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    fun Long.date(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
    val today = LocalDate.now()
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart?.millis(),
        initialSelectedEndDateMillis = initialEnd?.millis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = !utcTimeMillis.date().isAfter(today)
            override fun isSelectableYear(year: Int): Boolean = year <= today.year
        }
    )
    val start = state.selectedStartDateMillis
    val end = state.selectedEndDateMillis
    val colors = DatePickerDefaults.colors(
        containerColor = palette.surface,
        titleContentColor = palette.inkSoft,
        headlineContentColor = palette.ink,
        weekdayContentColor = palette.inkSoft,
        subheadContentColor = palette.inkSoft,
        yearContentColor = palette.ink,
        currentYearContentColor = palette.accent,
        selectedYearContainerColor = palette.accent,
        selectedYearContentColor = palette.onAccent,
        dayContentColor = palette.ink,
        disabledDayContentColor = palette.inkSoft.copy(alpha = 0.4f),
        selectedDayContainerColor = palette.accent,
        selectedDayContentColor = palette.onAccent,
        todayContentColor = palette.accent,
        todayDateBorderColor = palette.accent,
        dayInSelectionRangeContainerColor = palette.accent.copy(alpha = 0.22f),
        dayInSelectionRangeContentColor = palette.ink
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = colors,
        shape = CardShape,
        confirmButton = {
            TextButton(
                enabled = start != null,
                onClick = { if (start != null) onConfirm(start.date(), (end ?: start).date()) }
            ) { Text("Show", style = MaterialTheme.typography.labelLarge, color = palette.accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = palette.ink)
            }
        }
    ) {
        DateRangePicker(
            state = state,
            colors = colors,
            showModeToggle = false,
            title = {
                Text(
                    text = earliest?.let {
                        "First check-in " + it.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
                    } ?: "Pick a start and end day",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSoft,
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                )
            },
            modifier = Modifier.height(500.dp)
        )
    }
}

@Composable
private fun AreaRowItem(row: AreaRow, index: Int, onClick: () -> Unit) {
    val palette = Lately.palette
    val tone = areaTone(row.area.hexColor)
    val summary = row.average?.let { "%.1f of 5".format(Locale.getDefault(), it) } ?: "No check-ins"
    val delta = if (row.average != null && row.previousAverage != null) row.average - row.previousAverage else null
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .reveal(index)
            .semantics(mergeDescendants = true) { contentDescription = "${row.area.name}, $summary" }
            .bouncy(onClick = onClick, pressScale = 0.97f)
            .background(palette.surface, CardShape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GlyphBlob(row.area.iconKey, tone.fill, 46.dp, seed = row.area.name.length + 1)
        Column(Modifier.weight(1f)) {
            Text(row.area.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(summary, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                if (delta != null && kotlin.math.abs(delta) >= 0.3f) {
                    GlyphIcon(if (delta > 0) "up" else "down", palette.inkSoft, size = 14.dp, strokeWidth = 2.6f)
                }
            }
        }
        MiniBars(row.buckets, tone)
    }
}

@Composable
private fun MiniBars(buckets: List<BucketScore>, tone: AreaTone) {
    val palette = Lately.palette
    Canvas(Modifier.width(92.dp).height(34.dp)) {
        val n = buckets.size.coerceAtLeast(1)
        val slot = size.width / n
        val w = (slot * 0.6f).coerceAtMost(7.dp.toPx())
        buckets.forEachIndexed { i, b ->
            val x = slot * i + (slot - w) / 2f
            val h = if (b.score == null) w else (w + (size.height - w) * (b.score / 5f))
            drawRoundRect(
                if (b.score == null) palette.line else tone.fill,
                Offset(x, size.height - h), Size(w, h), CornerRadius(w / 2f)
            )
        }
    }
}

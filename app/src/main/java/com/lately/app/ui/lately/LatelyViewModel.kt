package com.lately.app.ui.lately

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.local.DayMood
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Insights
import com.lately.app.domain.Mood
import com.lately.app.domain.MoodContext
import com.lately.app.domain.Strength
import com.lately.app.domain.model.AreaRangeDetail
import com.lately.app.domain.model.BucketScore
import com.lately.app.domain.model.CalendarDay
import com.lately.app.domain.model.DateRange
import com.lately.app.domain.model.DayDetail
import com.lately.app.domain.model.Insight
import com.lately.app.domain.model.PetalData
import com.lately.app.domain.model.RangeKind
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

data class AreaRow(
    val area: LifeAreaEntity,
    val buckets: List<BucketScore>,
    val average: Float?,
    val previousAverage: Float?
)

data class LatelyUi(
    val kind: RangeKind,
    val range: DateRange,
    val rangeLabel: String,
    val petals: List<PetalData>,
    val expression: FaceExpression,
    val moods: List<Pair<Mood, Int>>,
    val insights: List<Insight>,
    val rows: List<AreaRow>,
    val checkInDays: Int,
    val notes: List<DailyCheckInEntity>
)

data class CalendarUi(
    val month: YearMonth,
    val days: List<CalendarDay>,
    val canGoNext: Boolean,
    val details: Map<LocalDate, DayDetail>
)

private data class Selection(val kind: RangeKind, val custom: DateRange?, val today: LocalDate) {
    val range: DateRange get() = Insights.range(kind, today, custom)
    /** Current range plus the equally long one before it, for comparisons. */
    val fetch: DateRange get() = DateRange(Insights.previous(range).start, range.end)
}

@OptIn(ExperimentalCoroutinesApi::class)
class LatelyViewModel(private val repository: LatelyRepository) : ViewModel() {

    private val selection = MutableStateFlow(Selection(RangeKind.Week, null, LocalDate.now()))
    private val selectedAreaId = MutableStateFlow<String?>(null)
    private val month = MutableStateFlow(YearMonth.now())
    private val selectedDay = MutableStateFlow<LocalDate?>(null)

    private val areas = repository.areasFlow()
    private val rows = selection.flatMapLatest { s -> repository.scoresBetween(s.fetch.start, s.fetch.end) }
    private val notes = selection.flatMapLatest { s -> repository.notesBetween(s.range.start, s.range.end) }
    private val moodRows = selection.flatMapLatest { s -> repository.moodsBetween(s.range.start, s.range.end) }

    private val monthScores = month.flatMapLatest { m -> repository.scoresBetween(m.atDay(1), m.atEndOfMonth()) }
    private val monthCheckIns = month.flatMapLatest { m -> repository.checkInsBetween(m.atDay(1), m.atEndOfMonth()) }

    val firstCheckIn: StateFlow<LocalDate?> = repository.firstCheckInDate()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val ui: StateFlow<LatelyUi?> = combine(areas, rows, notes, moodRows, selection) { areaList, scoreRows, noteList, moods, sel ->
        build(areaList, scoreRows, moods, noteList, sel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedDetail: StateFlow<AreaRangeDetail?> = combine(areas, rows, selection, selectedAreaId) { areaList, scoreRows, sel, id ->
        areaList.firstOrNull { it.id == id }?.let { area ->
            val inRange = Insights.inRange(scoreRows, sel.range).filter { it.areaId == area.id }
            Insights.areaDetail(area, inRange, sel.kind, sel.range, sel.today)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val calendar: StateFlow<CalendarUi?> = combine(areas, monthScores, monthCheckIns, month) { areaList, scores, checkIns, m ->
        val days = Insights.calendarDays(m, scores, checkIns)
        val checkByDate = checkIns.associateBy { it.dateString }
        val scoresByDate = scores.groupBy { it.dateString }
        val details = days.filter { it.checkedIn }.associate { day ->
            val key = day.date.toString()
            val c = checkByDate[key]
            day.date to DayDetail(
                date = day.date,
                mood = day.mood,
                strength = Strength.fromLevel(c?.moodStrength ?: 2),
                contexts = MoodContext.parse(c?.contexts.orEmpty()),
                note = c?.note.orEmpty(),
                scores = scoresByDate[key].orEmpty().mapNotNull { r ->
                    areaList.firstOrNull { it.id == r.areaId }?.let { it to r.score }
                }
            )
        }
        CalendarUi(m, days, canGoNext = m < YearMonth.now(), details = details)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The day sheet. The date is remembered even when the person moves to another month. */
    val selectedDayDetail: StateFlow<DayDetail?> = combine(calendar, selectedDay) { cal, day ->
        if (cal == null || day == null) null else cal.details[day]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshDate() {
        val now = LocalDate.now()
        if (selection.value.today != now) selection.value = selection.value.copy(today = now)
    }

    fun setKind(kind: RangeKind) {
        selection.value = selection.value.copy(kind = kind)
    }

    fun setCustom(start: LocalDate, end: LocalDate) {
        val s = minOf(start, end)
        val e = maxOf(start, end)
        selection.value = selection.value.copy(kind = RangeKind.Custom, custom = DateRange(s, e))
    }

    fun selectArea(id: String) {
        selectedAreaId.value = id
    }

    fun dismissArea() {
        selectedAreaId.value = null
    }

    fun setGoal(areaId: String, goal: Int) {
        viewModelScope.launch { repository.setAreaGoal(areaId, goal) }
    }

    fun shiftMonth(delta: Int) {
        val next = month.value.plusMonths(delta.toLong())
        if (next <= YearMonth.now()) month.value = next
    }

    fun selectDay(date: LocalDate) {
        selectedDay.value = date
    }

    fun dismissDay() {
        selectedDay.value = null
    }

    private fun build(
        areaList: List<LifeAreaEntity>,
        allRows: List<DayAreaScore>,
        moodRows: List<DayMood>,
        noteList: List<DailyCheckInEntity>,
        sel: Selection
    ): LatelyUi {
        val range = sel.range
        val current = Insights.inRange(allRows, range)
        val before = Insights.inRange(allRows, Insights.previous(range))
        val averages = Insights.averages(current)
        val previous = Insights.averages(before)
        val buckets = Insights.buckets(range, sel.today)
        val topMoods = Insights.topMoods(moodRows)
        return LatelyUi(
            kind = sel.kind,
            range = range,
            rangeLabel = Insights.rangeLabel(sel.kind, range),
            petals = areaList.map { PetalData(it, averages[it.id]?.roundToInt() ?: 0) },
            expression = topMoods.firstOrNull()?.first?.expression ?: FaceExpression.fromAverage(Insights.overall(averages.values)),
            moods = topMoods,
            insights = Insights.insights(areaList, averages, previous, Insights.periodWord(sel.kind)),
            rows = areaList.map { area ->
                AreaRow(
                    area = area,
                    buckets = Insights.bucketScores(current.filter { it.areaId == area.id }, buckets),
                    average = averages[area.id],
                    previousAverage = previous[area.id]
                )
            },
            checkInDays = current.map { it.dateString }.distinct().size,
            notes = noteList
        )
    }
}

package com.lately.app.ui.lately

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.Insights
import com.lately.app.domain.Mood
import com.lately.app.domain.MoodContext
import com.lately.app.domain.Strength
import com.lately.app.domain.model.CalendarDay
import com.lately.app.domain.model.DayDetail
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

enum class CalendarMode(val label: String) { Month("Month"), Year("Year") }

data class MonthUi(
    val month: YearMonth,
    val days: List<CalendarDay>,
    val canGoNext: Boolean,
    val details: Map<LocalDate, DayDetail>,
    val topMood: Pair<Mood, Int>?
)

data class YearUi(
    val year: Int,
    val months: List<List<CalendarDay>>, // 12 months, each a list of days
    val canGoNext: Boolean,
    val moodDays: Int
)

/** The mood calendar page: one month at a time, or the whole year at a glance. */
@OptIn(ExperimentalCoroutinesApi::class)
class MoodCalendarViewModel(repository: LatelyRepository) : ViewModel() {

    private val mode = MutableStateFlow(CalendarMode.Month)
    private val month = MutableStateFlow(YearMonth.now())
    private val selectedDay = MutableStateFlow<LocalDate?>(null)
    private val areas = repository.areasFlow()

    val modeState: StateFlow<CalendarMode> = mode

    private val monthScores = month.flatMapLatest { m -> repository.scoresBetween(m.atDay(1), m.atEndOfMonth()) }
    private val monthCheckIns = month.flatMapLatest { m -> repository.checkInsBetween(m.atDay(1), m.atEndOfMonth()) }

    val monthUi: StateFlow<MonthUi?> = combine(areas, monthScores, monthCheckIns, month) { areaList, scores, checkIns, m ->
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
        MonthUi(
            month = m, days = days, canGoNext = m < YearMonth.now(), details = details,
            topMood = days.mapNotNull { it.mood }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.toPair()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val yearScores = month.flatMapLatest { m ->
        repository.scoresBetween(LocalDate.of(m.year, 1, 1), LocalDate.of(m.year, 12, 31))
    }
    private val yearCheckIns = month.flatMapLatest { m ->
        repository.checkInsBetween(LocalDate.of(m.year, 1, 1), LocalDate.of(m.year, 12, 31))
    }

    val yearUi: StateFlow<YearUi?> = combine(yearScores, yearCheckIns, month) { scores, checkIns, m ->
        val months = (1..12).map { Insights.calendarDays(YearMonth.of(m.year, it), scores, checkIns) }
        YearUi(m.year, months, canGoNext = m.year < YearMonth.now().year, moodDays = checkIns.count { it.mood != null })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** The day sheet. The date is kept even when the person moves to another month. */
    val selectedDayDetail: StateFlow<DayDetail?> = combine(monthUi, selectedDay) { ui, day ->
        if (ui == null || day == null) null else ui.details[day]
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setMode(m: CalendarMode) {
        mode.value = m
    }

    fun shiftMonth(delta: Int) {
        val next = month.value.plusMonths(delta.toLong())
        if (next <= YearMonth.now()) month.value = next
    }

    fun shiftYear(delta: Int) {
        val next = month.value.plusYears(delta.toLong())
        if (next.year <= YearMonth.now().year) month.value = if (next > YearMonth.now()) YearMonth.now() else next
    }

    /** From the year view: open that month. */
    fun openMonth(m: Int) {
        month.value = YearMonth.of(month.value.year, m)
        mode.value = CalendarMode.Month
    }

    fun selectDay(date: LocalDate) {
        selectedDay.value = date
    }

    fun dismissDay() {
        selectedDay.value = null
    }
}

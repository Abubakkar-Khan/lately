package com.lately.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.BlossomSays
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Insights
import com.lately.app.domain.Mood
import com.lately.app.domain.Strength
import com.lately.app.domain.model.AreaRangeDetail
import com.lately.app.domain.model.PetalData
import com.lately.app.domain.model.RangeKind
import com.lately.app.domain.model.WeekDot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class TodayUi(
    val petals: List<PetalData>,
    val expression: FaceExpression,
    val mood: Mood?,
    val strength: Strength,
    val checkedInToday: Boolean,
    val week: List<WeekDot>,
    val daysThisWeek: Int,
    val blossomLine: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModel(private val repository: LatelyRepository) : ViewModel() {

    private val today = MutableStateFlow(LocalDate.now())
    private val selectedAreaId = MutableStateFlow<String?>(null)

    private val areas = repository.areasFlow()
    private val rows = today.flatMapLatest { d -> repository.scoresBetween(d.minusDays(6), d) }
    private val todayCheckIn = today.flatMapLatest { d -> repository.checkInOn(d) }

    /** Null until the first emission, so the screen can show a loading state. */
    val ui: StateFlow<TodayUi?> = combine(areas, rows, todayCheckIn, today) { areaList, scoreRows, checkIn, date ->
        val todayScores = Insights.scoresOn(scoreRows, date)
        val week = Insights.weekDots(scoreRows, date)
        val mood = Mood.fromKey(checkIn?.mood)
        // An area that clearly got little (or a lot of) time this week, for Blossom's line.
        val perArea = scoreRows.groupBy { it.areaId }.filterValues { it.map { r -> r.dateString }.distinct().size >= 2 }
            .mapValues { (_, v) -> v.map { it.score }.average().toFloat() }
        val spread = (perArea.maxOfOrNull { it.value } ?: 0f) - (perArea.minOfOrNull { it.value } ?: 0f)
        val quiet = perArea.minByOrNull { it.value }?.takeIf { it.value < 2.2f && spread >= 0.8f }?.let { e -> areaList.firstOrNull { it.id == e.key }?.name }
        val top = perArea.maxByOrNull { it.value }?.takeIf { it.value >= 4f && spread >= 0.8f }?.let { e -> areaList.firstOrNull { it.id == e.key }?.name }
        TodayUi(
            petals = areaList.map { PetalData(it, todayScores[it.id] ?: 0) },
            expression = mood?.expression ?: FaceExpression.fromAverage(Insights.overall(todayScores.values)),
            mood = mood,
            strength = Strength.fromLevel(checkIn?.moodStrength ?: 2),
            checkedInToday = checkIn != null,
            week = week,
            daysThisWeek = week.count { it.average != null },
            blossomLine = BlossomSays.line(mood, checkIn != null, LocalTime.now().hour, quiet, top)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedDetail: StateFlow<AreaRangeDetail?> = combine(areas, rows, today, selectedAreaId) { areaList, scoreRows, date, id ->
        areaList.firstOrNull { it.id == id }?.let { area ->
            Insights.areaDetail(
                area, scoreRows.filter { it.areaId == area.id },
                RangeKind.Week, Insights.range(RangeKind.Week, date), date
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshDate() {
        val now = LocalDate.now()
        if (today.value != now) today.value = now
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
}

package com.lately.app.ui.lately

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.Insights
import com.lately.app.domain.model.AreaWeek
import com.lately.app.domain.model.Insight
import com.lately.app.domain.model.PetalData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import kotlin.math.roundToInt

data class AreaRow(
    val area: LifeAreaEntity,
    val days: List<Int?>, // 7 entries, oldest first
    val average: Float?
)

data class LatelyUi(
    val petals: List<PetalData>,
    val faceAverage: Float?,
    val insights: List<Insight>,
    val rows: List<AreaRow>,
    val checkInDays: Int,
    val notes: List<DailyCheckInEntity>
)

@OptIn(ExperimentalCoroutinesApi::class)
class LatelyViewModel(repository: LatelyRepository) : ViewModel() {

    private val today = MutableStateFlow(LocalDate.now())
    private val selectedAreaId = MutableStateFlow<String?>(null)

    private val areas = repository.areasFlow()
    private val scoreRows = today.flatMapLatest { d -> repository.scoresBetween(d.minusDays(6), d) }
    private val notes = repository.recentNotes()

    val ui: StateFlow<LatelyUi?> = combine(areas, scoreRows, notes, today) { areaList, rows, noteList, date ->
        build(areaList, rows, noteList, date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val selectedWeek: StateFlow<AreaWeek?> = combine(areas, scoreRows, today, selectedAreaId) { areaList, rows, date, id ->
        areaList.firstOrNull { it.id == id }?.let { area ->
            Insights.areaWeek(area, rows.filter { it.areaId == area.id }, date)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refreshDate() {
        today.value = LocalDate.now()
    }

    fun selectArea(id: String) {
        selectedAreaId.value = id
    }

    fun dismissArea() {
        selectedAreaId.value = null
    }

    private fun build(
        areaList: List<LifeAreaEntity>,
        rows: List<DayAreaScore>,
        noteList: List<DailyCheckInEntity>,
        date: LocalDate
    ): LatelyUi {
        val averages = Insights.averages(rows)
        val days = Insights.lastSevenDays(date)
        return LatelyUi(
            petals = areaList.map { PetalData(it, averages[it.id]?.roundToInt() ?: 0) },
            faceAverage = Insights.overall(averages.values),
            insights = Insights.insights(areaList, averages),
            rows = areaList.map { area ->
                AreaRow(
                    area = area,
                    days = days.map { Insights.scoresOn(rows, it)[area.id] },
                    average = averages[area.id]
                )
            },
            checkInDays = rows.map { it.dateString }.distinct().size,
            notes = noteList
        )
    }
}

package com.lately.app.data.repository

import androidx.compose.ui.graphics.Color
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.GoalEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.data.seed.SampleDataGenerator
import com.lately.app.domain.model.CategoryWeeklyData
import com.lately.app.domain.model.DayScore
import com.lately.app.domain.model.FlowerState
import com.lately.app.domain.model.LatelyInsights
import com.lately.app.domain.model.PetalData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class LatelyRepository(private val database: LatelyDatabase) {

    private val userDao = database.userDao()
    private val lifeAreaDao = database.lifeAreaDao()
    private val checkInDao = database.checkInDao()
    private val goalDao = database.goalDao()
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun getUserFlow(): Flow<UserEntity?> = userDao.getUserFlow()

    suspend fun getUser(): UserEntity? = userDao.getUser()

    suspend fun saveUserName(name: String) {
        val existing = userDao.getUser() ?: UserEntity(id = 1, name = name)
        userDao.insertOrUpdate(existing.copy(name = name))
    }

    suspend fun completeOnboarding(name: String, selectedAreaIds: List<String>) {
        val user = userDao.getUser() ?: UserEntity(id = 1, name = name)
        userDao.insertOrUpdate(user.copy(name = name, isOnboarded = true))

        val allAreas = lifeAreaDao.getAllAreasFlow()
        // Update selected areas
        for (id in selectedAreaIds) {
            lifeAreaDao.updateSelection(id, true)
        }
    }

    suspend fun setReminderPeriod(period: String) {
        val user = userDao.getUser() ?: UserEntity(id = 1, name = "Abdullah")
        userDao.insertOrUpdate(user.copy(reminderPeriod = period))
    }

    fun getAllAreasFlow(): Flow<List<LifeAreaEntity>> = lifeAreaDao.getAllAreasFlow()

    fun getSelectedAreasFlow(): Flow<List<LifeAreaEntity>> = lifeAreaDao.getSelectedAreasFlow()

    suspend fun updateAreaSelection(areaId: String, isSelected: Boolean) {
        lifeAreaDao.updateSelection(areaId, isSelected)
    }

    fun getTodayCheckInFlow(): Flow<DailyCheckInEntity?> {
        val todayStr = LocalDate.now().format(dateFormatter)
        return checkInDao.getCheckInByDateFlow(todayStr)
    }

    suspend fun getTodayCheckIn(): DailyCheckInEntity? {
        val todayStr = LocalDate.now().format(dateFormatter)
        return checkInDao.getCheckInByDate(todayStr)
    }

    suspend fun saveCheckIn(overallMood: Int, areaFeelings: Map<String, Int>, note: String) {
        val todayStr = LocalDate.now().format(dateFormatter)
        val dailyEntity = DailyCheckInEntity(
            dateString = todayStr,
            overallMood = overallMood,
            reflectionNote = note
        )
        val checkInId = checkInDao.insertDailyCheckIn(dailyEntity)

        val areaCheckIns = areaFeelings.map { (areaId, feeling) ->
            AreaCheckInEntity(
                checkInId = checkInId,
                areaId = areaId,
                feeling = feeling
            )
        }
        checkInDao.insertAreaCheckIns(areaCheckIns)
    }

    fun getTodayFlowerStateFlow(): Flow<FlowerState> {
        val todayStr = LocalDate.now().format(dateFormatter)
        return combine(
            lifeAreaDao.getSelectedAreasFlow(),
            checkInDao.getCheckInByDateFlow(todayStr)
        ) { areas, todayCheckIn ->
            if (areas.isEmpty()) {
                FlowerState(emptyList(), "😊", "Welcome to Lately", "Choose what matters to you.", false)
            } else if (todayCheckIn == null) {
                // Not checked in today: gentle balanced neutral flower (0.6f level) prompting today's check-in
                val petals = areas.map { area ->
                    PetalData(
                        areaId = area.id,
                        name = area.name,
                        iconEmoji = area.iconEmoji,
                        color = parseHexColor(area.hexColor),
                        level = 0.6f,
                        scoreLabel = "Ready"
                    )
                }
                FlowerState(
                    petals = petals,
                    centerMoodEmoji = "🌤️",
                    humanHeadline = "How are things lately?",
                    humanSubtext = "Pause and check in.",
                    isCheckedInToday = false
                )
            } else {
                // Checked in today: compute exact petal levels from area check-ins
                val areaCheckIns = checkInDao.getAreaCheckInsForCheckIn(todayCheckIn.id)
                val areaMap = areaCheckIns.associate { it.areaId to it.feeling }

                val petals = areas.map { area ->
                    val feeling = areaMap[area.id] ?: 3
                    val level = when (feeling) {
                        1 -> 0.35f
                        2 -> 0.55f
                        3 -> 0.80f
                        4 -> 1.0f
                        else -> 0.65f
                    }
                    val label = when (feeling) {
                        1 -> "Needs love"
                        2 -> "Okay"
                        3 -> "Good"
                        4 -> "Great"
                        else -> "Good"
                    }
                    PetalData(
                        areaId = area.id,
                        name = area.name,
                        iconEmoji = area.iconEmoji,
                        color = parseHexColor(area.hexColor),
                        level = level,
                        scoreLabel = label
                    )
                }

                val centerEmoji = when (todayCheckIn.overallMood) {
                    1 -> "🌱" // Gentle comfort
                    2 -> "🌤️"
                    3 -> "🙂"
                    4 -> "😊"
                    5 -> "✨"
                    else -> "😊"
                }

                val headline = when (todayCheckIn.overallMood) {
                    5 -> "Things are looking good."
                    4 -> "Things are looking good."
                    3 -> "You're finding your rhythm."
                    2 -> "A little unbalanced lately."
                    1 -> "Be gentle with yourself."
                    else -> "Things are looking good."
                }

                FlowerState(
                    petals = petals,
                    centerMoodEmoji = centerEmoji,
                    humanHeadline = headline,
                    humanSubtext = "Checked in today.",
                    isCheckedInToday = true
                )
            }
        }
    }

    fun getHistoricalFlowerStateFlow(daysBack: Int = 7): Flow<FlowerState> = flow {
        val today = LocalDate.now()
        val startDate = today.minusDays(daysBack.toLong() - 1).format(dateFormatter)
        val endDate = today.format(dateFormatter)

        val areas = lifeAreaDao.getSelectedAreas()
        val checkIns = checkInDao.getCheckInsBetween(startDate, endDate)

        if (checkIns.isEmpty() || areas.isEmpty()) {
            val petals = areas.map { area ->
                PetalData(
                    areaId = area.id,
                    name = area.name,
                    iconEmoji = area.iconEmoji,
                    color = parseHexColor(area.hexColor),
                    level = 0.5f
                )
            }
            emit(FlowerState(petals, "🌤️", "A new beginning", "Check in to see your flower bloom.", false))
            return@flow
        }

        // Aggregate area scores across checkIns
        val allAreaCheckIns = mutableListOf<AreaCheckInEntity>()
        for (ci in checkIns) {
            allAreaCheckIns.addAll(checkInDao.getAreaCheckInsForCheckIn(ci.id))
        }

        val areaAvgScores = areas.associate { area ->
            val scores = allAreaCheckIns.filter { it.areaId == area.id }.map { it.feeling }
            val avg = if (scores.isNotEmpty()) scores.average().toFloat() else 2.5f
            area.id to avg
        }

        val petals = areas.map { area ->
            val avgScore = areaAvgScores[area.id] ?: 2.5f // range 1.0..4.0
            // Normalized to 0.35f .. 1.0f
            val level = 0.35f + ((avgScore - 1.0f) / 3.0f) * 0.65f
            PetalData(
                areaId = area.id,
                name = area.name,
                iconEmoji = area.iconEmoji,
                color = parseHexColor(area.hexColor),
                level = level.coerceIn(0.35f, 1.0f),
                scoreLabel = String.format(Locale.getDefault(), "%.1f / 4", avgScore)
            )
        }

        val avgMood = checkIns.map { it.overallMood }.average()
        val centerEmoji = if (avgMood >= 4.0) "😊" else if (avgMood >= 3.0) "🙂" else "🌤️"
        val headline = if (avgMood >= 4.0) "Looking great this week." else if (avgMood >= 3.0) "Finding your rhythm." else "Taking it step by step."

        emit(FlowerState(petals, centerEmoji, headline, "Based on $daysBack days", true))
    }

    fun getWeeklyDataForArea(areaId: String): Flow<CategoryWeeklyData> = flow {
        val area = lifeAreaDao.getAreaById(areaId) ?: return@flow
        val today = LocalDate.now()
        val monday = today.with(DayOfWeek.MONDAY)

        val days = (0..6).map { offset ->
            monday.plusDays(offset.toLong())
        }

        val startStr = monday.format(dateFormatter)
        val endStr = monday.plusDays(6).format(dateFormatter)
        val checkIns = checkInDao.getCheckInsBetween(startStr, endStr)
        val checkInMap = checkIns.associateBy { it.dateString }

        var bestDayName = "Friday"
        var bestScore = 0

        val dayScores = days.map { date ->
            val dateStr = date.format(dateFormatter)
            val ci = checkInMap[dateStr]
            var score: Int? = null
            if (ci != null) {
                val areaCi = checkInDao.getAreaCheckInsForCheckIn(ci.id).firstOrNull { it.areaId == areaId }
                score = areaCi?.feeling
                if (score != null && score > bestScore) {
                    bestScore = score
                    bestDayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
                }
            }
            DayScore(
                dateString = dateStr,
                dayAbbreviation = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                score = score,
                isToday = (date == today)
            )
        }

        val validScores = dayScores.mapNotNull { it.score }
        val summary = if (validScores.isNotEmpty()) {
            val avg = validScores.average()
            if (avg >= 3.5) "😊 Mostly great this week."
            else if (avg >= 2.8) "🙂 Mostly good this week."
            else "🌱 A little slower this week."
        } else {
            "No entries recorded this week."
        }

        val peakText = if (validScores.isNotEmpty()) "You felt best on $bestDayName." else "Check in regularly to see patterns."
        val goals = goalDao.getGoalsForArea(areaId)

        emit(CategoryWeeklyData(
            area = area,
            weeklyDays = dayScores,
            summaryText = summary,
            peakDayText = peakText,
            activeGoal = goals.firstOrNull()
        ))
    }

    fun getLatelyInsights(): Flow<LatelyInsights> = flow {
        val today = LocalDate.now()
        val startDate = today.minusDays(6).format(dateFormatter)
        val endDate = today.format(dateFormatter)

        val areas = lifeAreaDao.getSelectedAreas()
        val checkIns = checkInDao.getCheckInsBetween(startDate, endDate)

        if (checkIns.isEmpty() || areas.isEmpty()) {
            emit(LatelyInsights())
            return@flow
        }

        val allAreaCheckIns = mutableListOf<AreaCheckInEntity>()
        for (ci in checkIns) {
            allAreaCheckIns.addAll(checkInDao.getAreaCheckInsForCheckIn(ci.id))
        }

        val areaScores = areas.map { area ->
            val scores = allAreaCheckIns.filter { it.areaId == area.id }.map { it.feeling }
            val avg = if (scores.isNotEmpty()) scores.average() else 0.0
            Triple(area, avg, scores.count())
        }.filter { it.third > 0 }

        if (areaScores.isEmpty()) {
            emit(LatelyInsights())
            return@flow
        }

        val sorted = areaScores.sortedByDescending { it.second }
        val best = sorted.first()
        val lowest = sorted.last()
        val improved = sorted.getOrNull(1) ?: best

        emit(
            LatelyInsights(
                goingWellArea = best.first,
                goingWellText = "You've felt good about this lately.",
                couldUseLoveArea = if (lowest.first.id != best.first.id) lowest.first else null,
                couldUseLoveText = "You've been feeling a little tired lately.",
                smallWinArea = if (improved.first.id != lowest.first.id) improved.first else null,
                smallWinText = "This has improved since last week."
            )
        )
    }

    fun getStreakDaysThisWeek(): Flow<Int> = flow {
        val today = LocalDate.now()
        val monday = today.with(DayOfWeek.MONDAY)
        val startStr = monday.format(dateFormatter)
        val endStr = today.format(dateFormatter)

        val checkIns = checkInDao.getCheckInsBetween(startStr, endStr)
        emit(checkIns.size)
    }

    suspend fun saveGoal(areaId: String, what: String, howOften: String) {
        goalDao.insertGoal(
            GoalEntity(
                areaId = areaId,
                what = what,
                howOften = howOften,
                isDone = false
            )
        )
    }

    suspend fun toggleGoal(goal: GoalEntity) {
        goalDao.updateGoal(goal.copy(isDone = !goal.isDone))
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        goalDao.deleteGoal(goal)
    }

    suspend fun loadSampleWeek() {
        SampleDataGenerator.populateSampleWeek(database)
    }

    suspend fun clearAll() {
        SampleDataGenerator.clearAllData(database)
    }

    private fun parseHexColor(hex: String): Color {
        return try {
            val clean = hex.removePrefix("#")
            val colorInt = clean.toLong(16).toInt()
            Color(0xFF000000 or colorInt.toLong())
        } catch (e: Exception) {
            Color(0xFFFFD35A)
        }
    }
}

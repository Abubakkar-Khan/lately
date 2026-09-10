package com.lately.app.data.seed

import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.GoalEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object SampleDataGenerator {

    suspend fun populateSampleWeek(database: LatelyDatabase) {
        val checkInDao = database.checkInDao()
        val goalDao = database.goalDao()
        val lifeAreaDao = database.lifeAreaDao()

        // Clear existing data first
        checkInDao.deleteAllAreaCheckIns()
        checkInDao.deleteAllCheckIns()
        goalDao.deleteAllGoals()

        // Ensure default areas are active
        val defaultAreas = LatelyDatabase.DEFAULT_AREAS
        lifeAreaDao.insertAll(defaultAreas)

        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE

        // 7 days of sample entries (from 6 days ago up to today)
        // Moods: 1=Not great, 2=Rough, 3=Okay, 4=Good, 5=Great
        // Area feelings: 1=Not great, 2=Okay, 3=Good, 4=Great
        val sampleDays = listOf(
            SampleDay(
                daysAgo = 6,
                overallMood = 3, // Okay
                note = "Slow start to the week, but had a nice morning tea.",
                areaScores = mapOf("relationships" to 3, "health" to 2, "learning" to 2, "work" to 2, "growth" to 3, "rest" to 2)
            ),
            SampleDay(
                daysAgo = 5,
                overallMood = 3,
                note = "Work was busy today. Read one chapter before bed.",
                areaScores = mapOf("relationships" to 4, "health" to 2, "learning" to 3, "work" to 3, "growth" to 3, "rest" to 2)
            ),
            SampleDay(
                daysAgo = 4,
                overallMood = 4, // Good
                note = "Caught up with an old friend. Felt really energized.",
                areaScores = mapOf("relationships" to 4, "health" to 3, "learning" to 3, "work" to 3, "growth" to 4, "rest" to 2)
            ),
            SampleDay(
                daysAgo = 3,
                overallMood = 2, // Rough mid-week slump
                note = "Feeling a bit drained. Need to get to bed earlier tonight.",
                areaScores = mapOf("relationships" to 3, "health" to 2, "learning" to 3, "work" to 2, "growth" to 2, "rest" to 1)
            ),
            SampleDay(
                daysAgo = 2,
                overallMood = 4,
                note = "Great progress on the project and walked in the park.",
                areaScores = mapOf("relationships" to 4, "health" to 4, "learning" to 4, "work" to 4, "growth" to 3, "rest" to 3)
            ),
            SampleDay(
                daysAgo = 1, // Yesterday (Friday vibe)
                overallMood = 5, // Great!
                note = "Felt best today! Wonderful evening with family and good rest.",
                areaScores = mapOf("relationships" to 4, "health" to 4, "learning" to 4, "work" to 4, "growth" to 4, "rest" to 4)
            ),
            SampleDay(
                daysAgo = 0, // Today
                overallMood = 4,
                note = "A quiet, calm morning reflecting on the week.",
                areaScores = mapOf("relationships" to 4, "health" to 3, "learning" to 4, "work" to 3, "growth" to 4, "rest" to 3)
            )
        )

        for (day in sampleDays) {
            val date = today.minusDays(day.daysAgo.toLong())
            val dateString = date.format(formatter)
            val checkIn = DailyCheckInEntity(
                dateString = dateString,
                overallMood = day.overallMood,
                reflectionNote = day.note
            )
            val checkInId = checkInDao.insertDailyCheckIn(checkIn)

            val areaCheckIns = day.areaScores.map { (areaId, feeling) ->
                AreaCheckInEntity(
                    checkInId = checkInId,
                    areaId = areaId,
                    feeling = feeling
                )
            }
            checkInDao.insertAreaCheckIns(areaCheckIns)
        }

        // Add small gentle goals per PRD Section 14
        goalDao.insertGoal(
            GoalEntity(
                areaId = "health",
                what = "Go for a walk more often",
                howOften = "3 times a week",
                isDone = true
            )
        )
        goalDao.insertGoal(
            GoalEntity(
                areaId = "learning",
                what = "Read 10 pages before sleep",
                howOften = "Every evening",
                isDone = false
            )
        )
        goalDao.insertGoal(
            GoalEntity(
                areaId = "rest",
                what = "Screens off 30m before bed",
                howOften = "Weekdays",
                isDone = false
            )
        )
    }

    suspend fun clearAllData(database: LatelyDatabase) {
        database.checkInDao().deleteAllAreaCheckIns()
        database.checkInDao().deleteAllCheckIns()
        database.goalDao().deleteAllGoals()
    }

    private data class SampleDay(
        val daysAgo: Int,
        val overallMood: Int,
        val note: String,
        val areaScores: Map<String, Int>
    )
}

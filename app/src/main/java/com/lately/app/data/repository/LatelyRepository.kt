package com.lately.app.data.repository

import androidx.room.withTransaction
import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class LatelyRepository(private val database: LatelyDatabase) {

    private val userDao = database.userDao()
    private val areaDao = database.lifeAreaDao()
    private val checkInDao = database.checkInDao()
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE

    // ---- Profile -------------------------------------------------------

    fun sessionFlow(): Flow<Session> = userDao.getUserFlow().map { user ->
        if (user == null || !user.isOnboarded) Session.SignedOut else Session.Ready(user)
    }

    /** Creates the local profile with its first areas. */
    suspend fun createProfile(name: String, areas: List<AreaDraft>) {
        database.withTransaction {
            areaDao.deleteAll()
            areaDao.insertAll(areas.mapIndexed { index, draft -> draft.toEntity(index) })
            userDao.insertOrUpdate(UserEntity(name = NameValidator.normalize(name), isOnboarded = true))
        }
    }

    suspend fun updateName(name: String) {
        val user = userDao.getUser() ?: return
        userDao.insertOrUpdate(user.copy(name = NameValidator.normalize(name)))
    }

    suspend fun setTheme(mode: String) {
        val user = userDao.getUser() ?: return
        userDao.insertOrUpdate(user.copy(themeMode = mode))
    }

    suspend fun setReminderPeriod(period: String) {
        val user = userDao.getUser() ?: return
        userDao.insertOrUpdate(user.copy(reminderPeriod = period))
    }

    // ---- Areas ---------------------------------------------------------

    fun areasFlow(): Flow<List<LifeAreaEntity>> = areaDao.getAllFlow()

    suspend fun getAreas(): List<LifeAreaEntity> = areaDao.getAll()

    suspend fun addArea(draft: AreaDraft) {
        areaDao.insertAll(listOf(draft.toEntity(areaDao.maxOrder() + 1)))
    }

    /** Removes the area and, through the cascade, its history. */
    suspend fun removeArea(areaId: String) = areaDao.delete(areaId)

    // ---- Check-ins -----------------------------------------------------

    fun scoresBetween(start: LocalDate, end: LocalDate): Flow<List<DayAreaScore>> =
        checkInDao.scoresBetweenFlow(start.format(iso), end.format(iso))

    fun notesBetween(start: LocalDate, end: LocalDate, limit: Int = 20): Flow<List<DailyCheckInEntity>> =
        checkInDao.notesBetweenFlow(start.format(iso), end.format(iso), limit)

    /** The day of the very first check-in, or null before any. */
    fun firstCheckInDate(): Flow<LocalDate?> = checkInDao.firstDateFlow().map { s -> s?.let(LocalDate::parse) }

    suspend fun getTodayScores(): Map<String, Int> =
        checkInDao.scoresOn(LocalDate.now().format(iso)).associate { it.areaId to it.score }

    suspend fun getTodayNote(): String =
        checkInDao.getByDate(LocalDate.now().format(iso))?.note.orEmpty()

    suspend fun saveCheckIn(scores: Map<String, Int>, note: String) {
        checkInDao.replaceCheckIn(
            dateString = LocalDate.now().format(iso),
            note = note.trim(),
            scores = scores.filterValues { it in 1..5 }
        )
    }

    // ---- Data ----------------------------------------------------------

    suspend fun clearCheckIns() = checkInDao.deleteAll()

    /** Deletes everything, including the profile. The app returns to the welcome flow. */
    suspend fun resetEverything() {
        database.withTransaction {
            checkInDao.deleteAll()
            areaDao.deleteAll()
            userDao.deleteAll()
        }
    }

    private fun AreaDraft.toEntity(order: Int) = LifeAreaEntity(
        id = id,
        name = name,
        iconKey = iconKey,
        hexColor = hexColor,
        displayOrder = order
    )
}

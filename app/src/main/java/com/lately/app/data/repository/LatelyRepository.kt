package com.lately.app.data.repository

import androidx.room.withTransaction
import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.local.DayMood
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.MoodContext
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.Session
import com.lately.app.domain.Counts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class LatelyRepository(private val database: LatelyDatabase) {
    private val userDao = database.userDao()
    private val areaDao = database.lifeAreaDao()
    private val checkInDao = database.checkInDao()
    private val journalDao = database.journalDao()
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE
    private val userLock = Mutex()

    // ---- Profile and settings -------------------------------------------

    fun sessionFlow(): Flow<Session> = userDao.getUserFlow().map { user ->
        if (user == null || !user.isOnboarded) Session.SignedOut else Session.Ready(user)
    }

    /** Creates the local profile, with the settings chosen during onboarding, and its first areas. */
    suspend fun createProfile(user: UserEntity, areas: List<AreaDraft>) {
        database.withTransaction {
            areaDao.deleteAll()
            areaDao.insertAll(areas.mapIndexed { index, draft -> draft.toEntity(index) })
            userDao.insertOrUpdate(user.copy(name = NameValidator.normalize(user.name), isOnboarded = true))
        }
    }

    /**
     * Applies one change to the profile or its settings. Changes run one at a time, so two quick
     * taps can never read the same old settings and overwrite each other.
     */
    suspend fun updateUser(change: (UserEntity) -> UserEntity) {
        userLock.withLock {
            val user = userDao.getUser() ?: return@withLock
            userDao.insertOrUpdate(change(user))
        }
    }

    // ---- Areas ---------------------------------------------------------

    fun areasFlow(): Flow<List<LifeAreaEntity>> = areaDao.getAllFlow()

    suspend fun getAreas(): List<LifeAreaEntity> = areaDao.getAll()

    suspend fun addArea(draft: AreaDraft) {
        areaDao.insertAll(listOf(draft.toEntity(areaDao.maxOrder() + 1)))
    }

    /** Removes the area and, through the cascade, its history. */
    suspend fun removeArea(areaId: String) = areaDao.delete(areaId)

    /** Sets the score an area should usually get (1..5), or 0 for no aim. */
    suspend fun setAreaGoal(areaId: String, goal: Int) = areaDao.setGoal(areaId, goal.coerceIn(0, 5))

    // ---- Check-ins -----------------------------------------------------

    fun scoresBetween(start: LocalDate, end: LocalDate): Flow<List<DayAreaScore>> =
        checkInDao.scoresBetweenFlow(start.format(iso), end.format(iso))

    fun moodsBetween(start: LocalDate, end: LocalDate): Flow<List<DayMood>> =
        checkInDao.moodsBetweenFlow(start.format(iso), end.format(iso))

    fun checkInOn(date: LocalDate): Flow<DailyCheckInEntity?> = checkInDao.getByDateFlow(date.format(iso))

    fun checkInsBetween(start: LocalDate, end: LocalDate): Flow<List<DailyCheckInEntity>> =
        checkInDao.checkInsBetweenFlow(start.format(iso), end.format(iso))

    fun notesBetween(start: LocalDate, end: LocalDate, limit: Int = 20): Flow<List<DailyCheckInEntity>> =
        checkInDao.notesBetweenFlow(start.format(iso), end.format(iso), limit)

    /** The day of the very first check-in, or null before any. */
    fun firstCheckInDate(): Flow<LocalDate?> = checkInDao.firstDateFlow().map { s -> s?.let(LocalDate::parse) }

    suspend fun getTodayScores(): Map<String, Int> =
        checkInDao.scoresOn(LocalDate.now().format(iso)).associate { it.areaId to it.score }

    suspend fun getTodayCheckIn(): DailyCheckInEntity? = checkInDao.getByDate(LocalDate.now().format(iso))

    suspend fun saveCheckIn(
        scores: Map<String, Int>,
        note: String,
        mood: String?,
        moodStrength: Int,
        contexts: Set<MoodContext>
    ) {
        checkInDao.replaceCheckIn(
            dateString = LocalDate.now().format(iso),
            note = note.trim(),
            mood = mood,
            moodStrength = moodStrength.coerceIn(1, 3),
            contexts = if (mood == null) "" else MoodContext.encode(contexts),
            scores = scores.filterValues { it in 1..5 }
        )
    }

    // ---- Journal -------------------------------------------------------

    fun journalFlow(): Flow<List<JournalEntryEntity>> = journalDao.entriesFlow()

    fun journalEntryFlow(id: Long): Flow<JournalEntryEntity?> = journalDao.entryFlow(id)

    suspend fun getJournalEntry(id: Long): JournalEntryEntity? = journalDao.get(id)

    /** Saves or updates an entry. Returns its id. */
    suspend fun saveJournalEntry(entry: JournalEntryEntity): Long =
        journalDao.upsert(entry.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteJournalEntry(id: Long) = journalDao.delete(id)

    // ---- Keepsakes -----------------------------------------------------

    fun countsFlow(): Flow<Counts> = combine(
        checkInDao.countFlow(), journalDao.finishedCountFlow(), checkInDao.distinctMoodsFlow()
    ) { checkIns, journal, moods -> Counts(checkIns, journal, moods) }

    suspend fun totalCheckIns(): Int = checkInDao.count()

    fun daySummaries(): Flow<List<com.lately.app.data.local.DaySummary>> = checkInDao.daySummariesFlow()

    /** Dates of finished journal entries, for XP and quests. */
    fun journalDates(): Flow<List<String>> = journalDao.entriesFlow().map { list -> list.filterNot { it.isDraft }.map { it.dateString } }

    // ---- Data ----------------------------------------------------------

    suspend fun clearCheckIns() = checkInDao.deleteAll()

    suspend fun clearJournal() = journalDao.deleteAll()

    /** Deletes everything, including the profile and photos. The app returns to the welcome flow. */
    suspend fun resetEverything() {
        database.withTransaction {
            checkInDao.deleteAll()
            journalDao.deleteAll()
            areaDao.deleteAll()
            userDao.deleteAll()
        }
    }

    /** Everything as readable JSON. Photos are not included, only their captions. */
    suspend fun exportJson(): String {
        val user = userDao.getUser()
        val areas = areaDao.getAll()
        val scores = checkInDao.getAllAreaCheckIns().groupBy { it.checkInId }
        val root = JSONObject()
        root.put("app", "Lately")
        root.put("exportedOn", LocalDate.now().format(iso))
        root.put("name", user?.name ?: "")
        root.put("areas", JSONArray(areas.map { JSONObject().put("id", it.id).put("name", it.name).put("goal", it.goal) }))
        root.put("checkIns", JSONArray(checkInDao.getAll().map { c ->
            JSONObject()
                .put("date", c.dateString)
                .put("mood", c.mood ?: JSONObject.NULL)
                .put("moodStrength", c.moodStrength)
                .put("contexts", c.contexts)
                .put("note", c.note)
                .put("scores", JSONObject().also { o ->
                    scores[c.id].orEmpty().forEach { o.put(it.areaId, it.score) }
                })
        }))
        root.put("journal", JSONArray(journalDao.getAll().filterNot { it.isDraft }.map { e ->
            JSONObject()
                .put("date", e.dateString)
                .put("prompt", e.prompt ?: JSONObject.NULL)
                .put("mood", e.mood ?: JSONObject.NULL)
                .put("text", e.body)
        }))
        return root.toString(2)
    }

    private fun AreaDraft.toEntity(order: Int) = LifeAreaEntity(
        id = id,
        name = name,
        iconKey = iconKey,
        hexColor = hexColor,
        displayOrder = order
    )
}

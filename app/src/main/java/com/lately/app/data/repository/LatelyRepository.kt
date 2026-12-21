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

    /** Called after a check-in is saved, so the home-screen widget can redraw. */
    var onCheckInSaved: (() -> Unit)? = null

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

    suspend fun setAreaColor(areaId: String, hex: String) = areaDao.setColor(areaId, hex)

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
        onCheckInSaved?.invoke()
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


    // ---- Backup and restore ---------------------------------------------

    /** A complete copy of the profile, settings, areas, check-ins and journal that [restoreBackup] can read. */
    suspend fun backupJson(prefs: com.lately.app.data.AppPrefs): String {
        val u = userDao.getUser()
        val scores = checkInDao.getAllAreaCheckIns().groupBy { it.checkInId }
        val root = JSONObject().put("app", "Lately").put("backupVersion", 2).put("madeOn", LocalDate.now().format(iso))
        if (u != null) {
            root.put("user", JSONObject()
                .put("name", u.name).put("reminderPeriod", u.reminderPeriod).put("themeMode", u.themeMode)
                .put("reminderTime", u.reminderTime).put("textScale", u.textScale.toDouble())
                .put("reduceMotion", u.reduceMotion).put("haptics", u.haptics)
                .put("privateNotifications", u.privateNotifications).put("petalShape", u.petalShape)
                .put("faceStyle", u.faceStyle).put("accessory", u.accessory).put("faceColor", u.faceColor)
                .put("fillStyle", u.fillStyle).put("faceKind", u.faceKind).put("accent", u.accent))
        }
        root.put("areas", JSONArray(areaDao.getAll().map {
            JSONObject().put("id", it.id).put("name", it.name).put("iconKey", it.iconKey)
                .put("hexColor", it.hexColor).put("displayOrder", it.displayOrder).put("goal", it.goal)
        }))
        root.put("checkIns", JSONArray(checkInDao.getAll().map { c ->
            JSONObject().put("date", c.dateString).put("timestamp", c.timestamp).put("note", c.note)
                .put("mood", c.mood ?: JSONObject.NULL).put("strength", c.moodStrength).put("contexts", c.contexts)
                .put("scores", JSONObject().also { o -> scores[c.id].orEmpty().forEach { o.put(it.areaId, it.score) } })
        }))
        root.put("journal", JSONArray(journalDao.getAll().map { e ->
            JSONObject().put("date", e.dateString).put("createdAt", e.createdAt).put("updatedAt", e.updatedAt)
                .put("body", e.body).put("prompt", e.prompt ?: JSONObject.NULL)
                .put("mood", e.mood ?: JSONObject.NULL).put("draft", e.isDraft)
        }))
        root.put("prefs", JSONObject(prefs.snapshot()))
        return root.toString(2)
    }

    /** Replaces everything with the contents of a backup. Returns false if the file is not a Lately backup. */
    suspend fun restoreBackup(json: String, prefs: com.lately.app.data.AppPrefs): Boolean {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return false
        if (root.optString("app") != "Lately" || root.optInt("backupVersion", 0) < 2) return false
        val u = root.optJSONObject("user") ?: return false
        database.withTransaction {
            checkInDao.deleteAll()
            journalDao.deleteAll()
            areaDao.deleteAll()
            val areas = root.optJSONArray("areas") ?: JSONArray()
            areaDao.insertAll((0 until areas.length()).map { i ->
                val a = areas.getJSONObject(i)
                LifeAreaEntity(a.getString("id"), a.getString("name"), a.getString("iconKey"), a.getString("hexColor"), a.optInt("displayOrder", i), a.optInt("goal", 0))
            })
            val checkIns = root.optJSONArray("checkIns") ?: JSONArray()
            for (i in 0 until checkIns.length()) {
                val c = checkIns.getJSONObject(i)
                val sc = c.optJSONObject("scores")
                val map = buildMap { sc?.keys()?.forEach { k -> put(k, sc.getInt(k)) } }
                checkInDao.replaceCheckIn(
                    c.getString("date"), c.optString("note"), if (c.isNull("mood")) null else c.getString("mood"),
                    c.optInt("strength", 2), c.optString("contexts"), map
                )
            }
            val journal = root.optJSONArray("journal") ?: JSONArray()
            for (i in 0 until journal.length()) {
                val e = journal.getJSONObject(i)
                journalDao.upsert(
                    JournalEntryEntity(
                        dateString = e.getString("date"), createdAt = e.getLong("createdAt"), updatedAt = e.getLong("updatedAt"),
                        body = e.getString("body"), prompt = if (e.isNull("prompt")) null else e.getString("prompt"),
                        mood = if (e.isNull("mood")) null else e.getString("mood"), isDraft = e.optBoolean("draft")
                    )
                )
            }
            userDao.insertOrUpdate(
                UserEntity(
                    name = u.getString("name"), isOnboarded = true, reminderPeriod = u.optString("reminderPeriod", "NONE"),
                    themeMode = u.optString("themeMode", "DARK"), reminderTime = u.optString("reminderTime"),
                    textScale = u.optDouble("textScale", 1.0).toFloat(), reduceMotion = u.optBoolean("reduceMotion"),
                    haptics = u.optBoolean("haptics"), privateNotifications = u.optBoolean("privateNotifications"),
                    petalShape = u.optString("petalShape", "ROUND"), faceStyle = u.optString("faceStyle", "CLASSIC"),
                    accessory = u.optString("accessory", "NONE"), faceColor = u.optString("faceColor", "BUTTER"),
                    fillStyle = u.optString("fillStyle", "SOFT"), faceKind = u.optString("faceKind", "CAT"),
                    accent = u.optString("accent", "AUTO")
                )
            )
        }
        root.optJSONObject("prefs")?.let { p ->
            prefs.restore(buildMap { p.keys().forEach { k -> put(k, p.getString(k)) } })
        }
        return true
    }
    private fun AreaDraft.toEntity(order: Int) = LifeAreaEntity(
        id = id,
        name = name,
        iconKey = iconKey,
        hexColor = hexColor,
        displayOrder = order
    )
}

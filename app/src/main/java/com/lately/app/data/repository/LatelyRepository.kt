package com.lately.app.data.repository

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.local.DayMood
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.MemoryEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.data.photo.PhotoStore
import com.lately.app.domain.MoodContext
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class LatelyRepository(
    private val database: LatelyDatabase,
    filesDir: File
) {
    private val userDao = database.userDao()
    private val areaDao = database.lifeAreaDao()
    private val checkInDao = database.checkInDao()
    private val journalDao = database.journalDao()
    private val memoryDao = database.memoryDao()
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE

    val photos = PhotoStore(File(filesDir, "memories"))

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

    /** Applies one change to the profile or its settings. */
    suspend fun updateUser(change: (UserEntity) -> UserEntity) {
        val user = userDao.getUser() ?: return
        userDao.insertOrUpdate(change(user))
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

    fun moodsBetween(start: LocalDate, end: LocalDate): Flow<List<DayMood>> =
        checkInDao.moodsBetweenFlow(start.format(iso), end.format(iso))

    fun checkInOn(date: LocalDate): Flow<DailyCheckInEntity?> = checkInDao.getByDateFlow(date.format(iso))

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

    // ---- Memories ------------------------------------------------------

    fun memoriesFlow(): Flow<List<MemoryEntity>> = memoryDao.memoriesFlow()

    fun memoryFlow(id: Long): Flow<MemoryEntity?> = memoryDao.memoryFlow(id)

    suspend fun getMemory(id: Long): MemoryEntity? = memoryDao.get(id)

    /** Copies a picked photo into private storage and returns its file name, or null if unreadable. */
    suspend fun importPhoto(resolver: ContentResolver, uri: Uri): String? = photos.import(resolver, uri)

    /** Throws away a photo that was imported but never attached to a saved memory. */
    fun discardPhoto(file: String?) = photos.delete(file)

    /**
     * Creates (id = 0) or updates a memory. If [photoFile] differs from what was stored,
     * the old photo is deleted. Returns the memory's id.
     */
    suspend fun saveMemory(id: Long, title: String, note: String, photoFile: String?): Long {
        val existing = if (id != 0L) memoryDao.get(id) else null
        if (existing?.photoFile != null && existing.photoFile != photoFile) photos.delete(existing.photoFile)
        val now = System.currentTimeMillis()
        return memoryDao.upsert(
            MemoryEntity(
                id = existing?.id ?: 0,
                dateString = existing?.dateString ?: LocalDate.now().format(iso),
                createdAt = existing?.createdAt ?: now,
                title = title.trim(),
                note = note.trim(),
                photoFile = photoFile
            )
        )
    }
    suspend fun deleteMemory(id: Long) {
        photos.delete(memoryDao.get(id)?.photoFile)
        memoryDao.delete(id)
    }

    // ---- Data ----------------------------------------------------------

    suspend fun clearCheckIns() = checkInDao.deleteAll()

    suspend fun clearJournal() = journalDao.deleteAll()

    suspend fun clearMemories() {
        memoryDao.deleteAll()
        photos.deleteAll()
    }

    /** Deletes everything, including the profile and photos. The app returns to the welcome flow. */
    suspend fun resetEverything() {
        database.withTransaction {
            checkInDao.deleteAll()
            journalDao.deleteAll()
            memoryDao.deleteAll()
            areaDao.deleteAll()
            userDao.deleteAll()
        }
        photos.deleteAll()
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
        root.put("areas", JSONArray(areas.map { JSONObject().put("id", it.id).put("name", it.name) }))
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
        root.put("memories", JSONArray(memoryDao.getAll().map { m ->
            JSONObject().put("date", m.dateString).put("title", m.title).put("note", m.note)
                .put("hasPhoto", m.photoFile != null)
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

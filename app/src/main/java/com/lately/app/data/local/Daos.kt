package com.lately.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

/** One area's score on one day. */
data class DayAreaScore(
    val dateString: String,
    val areaId: String,
    val score: Int
)

/** The mood picked on one day. */
data class DayMood(
    val dateString: String,
    val mood: String,
    val moodStrength: Int
)

/** What one check-in contained, for working out XP. */
data class DaySummary(
    val dateString: String,
    val hasMood: Boolean,
    val hasNote: Boolean,
    val areas: Int
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}

@Dao
interface LifeAreaDao {
    @Query("SELECT * FROM life_areas ORDER BY displayOrder ASC")
    fun getAllFlow(): Flow<List<LifeAreaEntity>>

    @Query("SELECT * FROM life_areas ORDER BY displayOrder ASC")
    suspend fun getAll(): List<LifeAreaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(areas: List<LifeAreaEntity>)

    @Query("SELECT COALESCE(MAX(displayOrder), -1) FROM life_areas")
    suspend fun maxOrder(): Int

    @Query("UPDATE life_areas SET goal = :goal WHERE id = :areaId")
    suspend fun setGoal(areaId: String, goal: Int)

    @Query("UPDATE life_areas SET hexColor = :hex WHERE id = :areaId")
    suspend fun setColor(areaId: String, hex: String)

    @Query("DELETE FROM life_areas WHERE id = :areaId")
    suspend fun delete(areaId: String)

    @Query("DELETE FROM life_areas")
    suspend fun deleteAll()
}

@Dao
abstract class CheckInDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertDaily(checkIn: DailyCheckInEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAreaCheckIns(items: List<AreaCheckInEntity>)

    @Query("SELECT * FROM daily_checkins WHERE dateString = :dateString LIMIT 1")
    abstract suspend fun getByDate(dateString: String): DailyCheckInEntity?

    @Query("SELECT * FROM daily_checkins WHERE dateString = :dateString LIMIT 1")
    abstract fun getByDateFlow(dateString: String): Flow<DailyCheckInEntity?>

    @Query("DELETE FROM daily_checkins WHERE dateString = :dateString")
    abstract suspend fun deleteByDate(dateString: String)

    @Query(
        "SELECT d.dateString AS dateString, a.areaId AS areaId, a.score AS score " +
            "FROM area_checkins a INNER JOIN daily_checkins d ON a.checkInId = d.id " +
            "WHERE d.dateString >= :start AND d.dateString <= :end"
    )
    abstract fun scoresBetweenFlow(start: String, end: String): Flow<List<DayAreaScore>>

    @Query(
        "SELECT d.dateString AS dateString, a.areaId AS areaId, a.score AS score " +
            "FROM area_checkins a INNER JOIN daily_checkins d ON a.checkInId = d.id " +
            "WHERE d.dateString = :date"
    )
    abstract suspend fun scoresOn(date: String): List<DayAreaScore>

    @Query(
        "SELECT dateString, mood, moodStrength FROM daily_checkins " +
            "WHERE mood IS NOT NULL AND dateString >= :start AND dateString <= :end"
    )
    abstract fun moodsBetweenFlow(start: String, end: String): Flow<List<DayMood>>

    @Query(
        "SELECT * FROM daily_checkins WHERE note != '' AND dateString >= :start AND dateString <= :end " +
            "ORDER BY dateString DESC LIMIT :limit"
    )
    abstract fun notesBetweenFlow(start: String, end: String, limit: Int): Flow<List<DailyCheckInEntity>>

    @Query("SELECT * FROM daily_checkins WHERE dateString >= :start AND dateString <= :end ORDER BY dateString ASC")
    abstract fun checkInsBetweenFlow(start: String, end: String): Flow<List<DailyCheckInEntity>>

    @Query(
        "SELECT d.dateString AS dateString, (d.mood IS NOT NULL) AS hasMood, (d.note != '') AS hasNote, " +
            "COUNT(a.id) AS areas FROM daily_checkins d LEFT JOIN area_checkins a ON a.checkInId = d.id " +
            "GROUP BY d.id ORDER BY d.dateString ASC"
    )
    abstract fun daySummariesFlow(): Flow<List<DaySummary>>

    @Query("SELECT COUNT(*) FROM daily_checkins")
    abstract fun countFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM daily_checkins")
    abstract suspend fun count(): Int

    @Query("SELECT COUNT(DISTINCT mood) FROM daily_checkins WHERE mood IS NOT NULL")
    abstract fun distinctMoodsFlow(): Flow<Int>

    @Query("SELECT MIN(dateString) FROM daily_checkins")
    abstract fun firstDateFlow(): Flow<String?>

    @Query("SELECT * FROM daily_checkins ORDER BY dateString ASC")
    abstract suspend fun getAll(): List<DailyCheckInEntity>

    @Query("SELECT * FROM area_checkins")
    abstract suspend fun getAllAreaCheckIns(): List<AreaCheckInEntity>

    @Query("DELETE FROM daily_checkins")
    abstract suspend fun deleteAll()

    /** Replaces today's check-in (if any) with the new mood, scores and note. */
    @Transaction
    open suspend fun replaceCheckIn(
        dateString: String,
        note: String,
        mood: String?,
        moodStrength: Int,
        contexts: String,
        scores: Map<String, Int>
    ) {
        deleteByDate(dateString)
        val id = insertDaily(
            DailyCheckInEntity(
                dateString = dateString,
                note = note,
                mood = mood,
                moodStrength = moodStrength,
                contexts = contexts
            )
        )
        insertAreaCheckIns(scores.map { (areaId, score) ->
            AreaCheckInEntity(checkInId = id, areaId = areaId, score = score)
        })
    }
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun entriesFlow(): Flow<List<JournalEntryEntity>>

    @Query("SELECT COUNT(*) FROM journal_entries WHERE isDraft = 0")
    fun finishedCountFlow(): Flow<Int>

    @Query("SELECT * FROM journal_entries WHERE id = :id LIMIT 1")
    fun entryFlow(id: Long): Flow<JournalEntryEntity?>

    @Query("SELECT * FROM journal_entries WHERE id = :id LIMIT 1")
    suspend fun get(id: Long): JournalEntryEntity?

    @Query("SELECT * FROM journal_entries ORDER BY createdAt ASC")
    suspend fun getAll(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: JournalEntryEntity): Long

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM journal_entries")
    suspend fun deleteAll()
}

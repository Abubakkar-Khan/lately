package com.lately.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

/** One area's score on one day. */
data class DayAreaScore(
    val dateString: String,
    val areaId: String,
    val score: Int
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
        "SELECT * FROM daily_checkins WHERE note != '' AND dateString >= :start AND dateString <= :end " +
            "ORDER BY dateString DESC LIMIT :limit"
    )
    abstract fun notesBetweenFlow(start: String, end: String, limit: Int): Flow<List<DailyCheckInEntity>>

    @Query("SELECT MIN(dateString) FROM daily_checkins")
    abstract fun firstDateFlow(): Flow<String?>

    @Query("DELETE FROM daily_checkins")
    abstract suspend fun deleteAll()

    /** Replaces today's check-in (if any) with the new scores and note. */
    @Transaction
    open suspend fun replaceCheckIn(
        dateString: String,
        note: String,
        scores: Map<String, Int>
    ) {
        deleteByDate(dateString)
        val id = insertDaily(DailyCheckInEntity(dateString = dateString, note = note))
        insertAreaCheckIns(scores.map { (areaId, score) ->
            AreaCheckInEntity(checkInId = id, areaId = areaId, score = score)
        })
    }
}

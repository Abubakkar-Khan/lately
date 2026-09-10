package com.lately.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.GoalEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    fun getUserFlow(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = 1 LIMIT 1")
    suspend fun getUser(): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(user: UserEntity)
}

@Dao
interface LifeAreaDao {
    @Query("SELECT * FROM life_areas ORDER BY displayOrder ASC")
    fun getAllAreasFlow(): Flow<List<LifeAreaEntity>>

    @Query("SELECT * FROM life_areas WHERE isSelected = 1 ORDER BY displayOrder ASC")
    fun getSelectedAreasFlow(): Flow<List<LifeAreaEntity>>

    @Query("SELECT * FROM life_areas WHERE isSelected = 1 ORDER BY displayOrder ASC")
    suspend fun getSelectedAreas(): List<LifeAreaEntity>

    @Query("SELECT * FROM life_areas WHERE id = :areaId LIMIT 1")
    suspend fun getAreaById(areaId: String): LifeAreaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(areas: List<LifeAreaEntity>)

    @Query("UPDATE life_areas SET isSelected = :isSelected WHERE id = :areaId")
    suspend fun updateSelection(areaId: String, isSelected: Boolean)
}

@Dao
interface CheckInDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyCheckIn(checkIn: DailyCheckInEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAreaCheckIns(areaCheckIns: List<AreaCheckInEntity>)

    @Query("SELECT * FROM daily_checkins WHERE dateString = :dateString LIMIT 1")
    fun getCheckInByDateFlow(dateString: String): Flow<DailyCheckInEntity?>

    @Query("SELECT * FROM daily_checkins WHERE dateString = :dateString LIMIT 1")
    suspend fun getCheckInByDate(dateString: String): DailyCheckInEntity?

    @Query("SELECT * FROM daily_checkins ORDER BY dateString DESC LIMIT :limit")
    fun getRecentCheckInsFlow(limit: Int): Flow<List<DailyCheckInEntity>>

    @Query("SELECT * FROM daily_checkins WHERE dateString >= :startDate AND dateString <= :endDate ORDER BY dateString ASC")
    fun getCheckInsBetweenFlow(startDate: String, endDate: String): Flow<List<DailyCheckInEntity>>

    @Query("SELECT * FROM daily_checkins WHERE dateString >= :startDate AND dateString <= :endDate ORDER BY dateString ASC")
    suspend fun getCheckInsBetween(startDate: String, endDate: String): List<DailyCheckInEntity>

    @Query("SELECT * FROM area_checkins WHERE checkInId = :checkInId")
    suspend fun getAreaCheckInsForCheckIn(checkInId: Long): List<AreaCheckInEntity>

    @Query("SELECT * FROM area_checkins WHERE checkInId = :checkInId")
    fun getAreaCheckInsForCheckInFlow(checkInId: Long): Flow<List<AreaCheckInEntity>>

    @Query("SELECT * FROM area_checkins WHERE areaId = :areaId")
    suspend fun getAllCheckInsForArea(areaId: String): List<AreaCheckInEntity>

    @Query("DELETE FROM daily_checkins")
    suspend fun deleteAllCheckIns()

    @Query("DELETE FROM area_checkins")
    suspend fun deleteAllAreaCheckIns()
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE areaId = :areaId")
    fun getGoalsForAreaFlow(areaId: String): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals WHERE areaId = :areaId")
    suspend fun getGoalsForArea(areaId: String): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()
}

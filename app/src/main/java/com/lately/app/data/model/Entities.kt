package com.lately.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val isOnboarded: Boolean = false,
    val reminderPeriod: String = "NONE" // NONE, MORNING, AFTERNOON, EVENING
)

@Entity(tableName = "life_areas")
data class LifeAreaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconEmoji: String,
    val hexColor: String,
    val isSelected: Boolean = true,
    val displayOrder: Int = 0
)

@Entity(
    tableName = "daily_checkins",
    indices = [Index(value = ["dateString"], unique = true)]
)
data class DailyCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // Format: YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val overallMood: Int, // 1=Not great, 2=Rough, 3=Okay, 4=Good, 5=Great
    val reflectionNote: String = ""
)

@Entity(
    tableName = "area_checkins",
    foreignKeys = [
        ForeignKey(
            entity = DailyCheckInEntity::class,
            parentColumns = ["id"],
            childColumns = ["checkInId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LifeAreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["checkInId"]),
        Index(value = ["areaId"]),
        Index(value = ["checkInId", "areaId"], unique = true)
    ]
)
data class AreaCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val checkInId: Long,
    val areaId: String,
    val feeling: Int // 1=Not great, 2=Okay, 3=Good, 4=Great
)

@Entity(
    tableName = "goals",
    foreignKeys = [
        ForeignKey(
            entity = LifeAreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["areaId"])]
)
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val areaId: String,
    val what: String,
    val howOften: String,
    val isDone: Boolean = false
)

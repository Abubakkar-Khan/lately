package com.lately.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** The single local profile. Everything lives on this device. */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val isOnboarded: Boolean = false,
    val reminderPeriod: String = "NONE", // NONE, MORNING, AFTERNOON, EVENING
    val themeMode: String = "DARK" // DARK, DUSK, LIGHT
)

/** A part of life the person chooses to track (work, health, faith, ...). */
@Entity(tableName = "life_areas")
data class LifeAreaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val hexColor: String,
    val displayOrder: Int = 0
)

@Entity(
    tableName = "daily_checkins",
    indices = [Index(value = ["dateString"], unique = true)]
)
data class DailyCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
)

/** How much time and energy the person gave an area, scored 1..5 by them. */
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
    val score: Int
)

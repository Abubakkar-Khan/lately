package com.lately.app.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** The single local profile and all of its settings. Everything lives on this device. */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val isOnboarded: Boolean = false,
    val reminderPeriod: String = "NONE", // NONE, MORNING, AFTERNOON, EVENING, CUSTOM
    val themeMode: String = "DARK", // DARK, DUSK, LIGHT
    @ColumnInfo(defaultValue = "''") val reminderTime: String = "", // HH:mm, used when CUSTOM
    @ColumnInfo(defaultValue = "1.0") val textScale: Float = 1f,
    @ColumnInfo(defaultValue = "0") val reduceMotion: Boolean = false,
    @ColumnInfo(defaultValue = "0") val haptics: Boolean = false,
    @ColumnInfo(defaultValue = "0") val privateNotifications: Boolean = false,
    @ColumnInfo(defaultValue = "'ROUND'") val petalShape: String = "ROUND",
    @ColumnInfo(defaultValue = "'CLASSIC'") val faceStyle: String = "CLASSIC",
    @ColumnInfo(defaultValue = "'NONE'") val accessory: String = "NONE",
    @ColumnInfo(defaultValue = "'BUTTER'") val faceColor: String = "BUTTER",
    @ColumnInfo(defaultValue = "'SOFT'") val fillStyle: String = "SOFT",
    @ColumnInfo(defaultValue = "'CAT'") val faceKind: String = "CAT", // FLOWER or CAT
    @ColumnInfo(defaultValue = "'AUTO'") val accent: String = "AUTO" // AUTO follows the theme
)

/** A part of life the person chooses to track (work, health, faith, ...). */
@Entity(tableName = "life_areas")
data class LifeAreaEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconKey: String,
    val hexColor: String,
    val displayOrder: Int = 0,
    /** The score the person would like this area to usually get, 1..5. 0 means no aim. */
    @ColumnInfo(defaultValue = "0") val goal: Int = 0
)

@Entity(
    tableName = "daily_checkins",
    indices = [Index(value = ["dateString"], unique = true)]
)
data class DailyCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val mood: String? = null, // Mood.key, optional
    @ColumnInfo(defaultValue = "2") val moodStrength: Int = 2, // 1 gentle, 2 medium, 3 strong
    @ColumnInfo(defaultValue = "''") val contexts: String = "" // comma separated context keys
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

/** A written entry. A draft is saved as you type and shows in the list until it is finished. */
@Entity(
    tableName = "journal_entries",
    indices = [Index(value = ["createdAt"])]
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateString: String,
    val createdAt: Long,
    val updatedAt: Long,
    val body: String,
    val prompt: String? = null,
    val mood: String? = null,
    val isDraft: Boolean = false
)

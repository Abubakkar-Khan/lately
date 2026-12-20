package com.lately.app.ui.navigation

import androidx.compose.runtime.compositionLocalOf

enum class MainTab(val label: String, val glyph: String) {
    Today("Today", "today"),
    Lately("Lately", "lately"),
    Journal("Journal", "journal"),
    You("You", "me")
}

/** Full-screen pages that open over the tabs. Encoded as strings so they survive rotation. */
sealed interface Route {
    data object CheckIn : Route
    data object MoodCalendar : Route
    data class JournalEdit(val id: Long) : Route   // 0 = a new entry
    data class JournalView(val id: Long) : Route

    fun encode(): String = when (this) {
        CheckIn -> "checkin"
        MoodCalendar -> "mood-calendar"
        is JournalEdit -> "journal-edit:$id"
        is JournalView -> "journal-view:$id"
    }

    companion object {
        /** [encoded] may carry a "#token" suffix that only exists to keep screens apart. */
        fun decode(encoded: String): Route? {
            val key = encoded.substringBefore('#')
            val id = key.substringAfter(':', "0").toLongOrNull() ?: 0L
            return when (key.substringBefore(':')) {
                "checkin" -> CheckIn
                "mood-calendar" -> MoodCalendar
                "journal-edit" -> JournalEdit(id)
                "journal-view" -> JournalView(id)
                else -> null
            }
        }
    }
}

/** True for the tab the person is looking at. Hidden tabs stay composed but must not react to Back. */
val LocalTabActive = compositionLocalOf { true }

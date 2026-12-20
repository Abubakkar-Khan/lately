package com.lately.app.ui.navigation

import androidx.compose.runtime.compositionLocalOf

enum class MainTab(val label: String, val glyph: String) {
    Today("Today", "today"),
    Journal("Journal", "journal"),
    Memories("Memories", "memories"),
    You("You", "me")
}

/** Full-screen pages that open over the tabs. Encoded as strings so they survive rotation. */
sealed interface Route {
    data object CheckIn : Route
    data object Lately : Route
    data class JournalEdit(val id: Long) : Route   // 0 = a new entry
    data class JournalView(val id: Long) : Route
    data class MemoryEdit(val id: Long) : Route    // 0 = a new memory
    data class MemoryView(val id: Long) : Route

    fun encode(): String = when (this) {
        CheckIn -> "checkin"
        Lately -> "lately"
        is JournalEdit -> "journal-edit:$id"
        is JournalView -> "journal-view:$id"
        is MemoryEdit -> "memory-edit:$id"
        is MemoryView -> "memory-view:$id"
    }

    companion object {
        /** [encoded] may carry a "#token" suffix that only exists to keep screens apart. */
        fun decode(encoded: String): Route? {
            val key = encoded.substringBefore('#')
            val id = key.substringAfter(':', "0").toLongOrNull() ?: 0L
            return when (key.substringBefore(':')) {
                "checkin" -> CheckIn
                "lately" -> Lately
                "journal-edit" -> JournalEdit(id)
                "journal-view" -> JournalView(id)
                "memory-edit" -> MemoryEdit(id)
                "memory-view" -> MemoryView(id)
                else -> null
            }
        }
    }
}

/** True for the tab the person is looking at. Hidden tabs stay composed but must not react to Back. */
val LocalTabActive = compositionLocalOf { true }

package com.lately.app.domain

import com.lately.app.domain.model.AreaDraft
import java.util.UUID

object AreaPresets {

    /** Suggested areas. People can add their own on top of these. */
    val suggestions: List<AreaDraft> = listOf(
        AreaDraft("work", "Work", "case", "#7DB4F5"),
        AreaDraft("health", "Health", "pulse", "#A8D672"),
        AreaDraft("spirit", "Spirituality", "sun", "#FFD166"),
        AreaDraft("relationships", "Relationships", "heart", "#F28BA8"),
        AreaDraft("learning", "Learning", "book", "#B79CF2"),
        AreaDraft("rest", "Rest", "moon", "#6FD6C0"),
        AreaDraft("family", "Family", "home", "#FF9E7A"),
        AreaDraft("fun", "Fun", "spark", "#F5A3E0")
    )

    /** Colors handed out to custom areas, in order. */
    val palette: List<String> = listOf(
        "#7DB4F5", "#A8D672", "#FFD166", "#F28BA8",
        "#B79CF2", "#6FD6C0", "#FF9E7A", "#F5A3E0",
        "#9AD1F0", "#E2C27A"
    )

    val glyphChoices: List<String> = listOf(
        "heart", "pulse", "book", "case", "leaf", "moon", "home", "spark", "sun"
    )

    const val MAX_AREAS = 10

    fun custom(name: String, iconKey: String, usedColors: Collection<String>): AreaDraft {
        val color = palette.firstOrNull { it !in usedColors }
            ?: palette[usedColors.size % palette.size]
        return AreaDraft(UUID.randomUUID().toString(), NameValidator.normalize(name), iconKey, color)
    }
}

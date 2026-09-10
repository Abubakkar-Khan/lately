package com.lately.app.domain.usecase

import androidx.compose.ui.graphics.Color
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.model.FlowerState
import com.lately.app.domain.model.PetalData

class CalculateFlowerStateUseCase {

    fun execute(
        areas: List<LifeAreaEntity>,
        areaFeelings: Map<String, Int>?,
        overallMood: Int?
    ): FlowerState {
        if (areas.isEmpty()) {
            return FlowerState(
                petals = emptyList(),
                centerMoodEmoji = "😊",
                humanHeadline = "Welcome to Lately",
                humanSubtext = "Choose what matters to you.",
                isCheckedInToday = false
            )
        }

        val isCheckedIn = (overallMood != null)
        val petals = areas.map { area ->
            val color = parseHexColor(area.hexColor)
            if (!isCheckedIn) {
                // Inviting neutral bloom
                PetalData(
                    areaId = area.id,
                    name = area.name,
                    iconEmoji = area.iconEmoji,
                    color = color,
                    level = 0.65f,
                    scoreLabel = ""
                )
            } else {
                val feeling = areaFeelings?.get(area.id) ?: 3
                val level = when (feeling) {
                    1 -> 0.35f
                    2 -> 0.55f
                    3 -> 0.80f
                    4 -> 1.0f
                    else -> 0.65f
                }
                val label = when (feeling) {
                    1 -> "Needs love"
                    2 -> "Okay"
                    3 -> "Good"
                    4 -> "Great"
                    else -> "Good"
                }
                PetalData(
                    areaId = area.id,
                    name = area.name,
                    iconEmoji = area.iconEmoji,
                    color = color,
                    level = level,
                    scoreLabel = label
                )
            }
        }

        val centerEmoji = when (overallMood) {
            1 -> "🌱"
            2 -> "🌤️"
            3 -> "🙂"
            4 -> "😊"
            5 -> "✨"
            else -> "😊"
        }

        val headline = when (overallMood) {
            5 -> "Things are looking good."
            4 -> "Things are looking good."
            3 -> "You're finding your rhythm."
            2 -> "A little unbalanced lately."
            1 -> "Be gentle with yourself."
            else -> "How are things lately?"
        }

        val subtext = if (isCheckedIn) "Checked in today." else "Pause and check in."

        return FlowerState(
            petals = petals,
            centerMoodEmoji = centerEmoji,
            humanHeadline = headline,
            humanSubtext = subtext,
            isCheckedInToday = isCheckedIn
        )
    }

    private fun parseHexColor(hex: String): Color {
        return try {
            val clean = hex.removePrefix("#")
            val colorInt = clean.toLong(16).toInt()
            Color(0xFF000000 or colorInt.toLong())
        } catch (e: Exception) {
            Color(0xFFFFD35A)
        }
    }
}

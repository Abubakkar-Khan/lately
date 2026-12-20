package com.lately.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class PetalShape(val label: String) {
    ROUND("Round"),
    POINTED("Pointed"),
    NOTCHED("Notched")
}

enum class FaceStyle(val label: String) {
    CLASSIC("Classic"),
    DOTS("Dots"),
    CHILL("Chill")
}

enum class Accessory(val label: String) {
    NONE("None"),
    SPROUT("Sprout"),
    BOW("Bow"),
    SHADES("Shades")
}

enum class FaceColor(val label: String, val color: Color) {
    BUTTER("Butter", Color(0xFFFFD166)),
    PEACH("Peach", Color(0xFFFFB59E)),
    MINT("Mint", Color(0xFF9EE6C4)),
    SKY("Sky", Color(0xFF9CCBFF)),
    LILAC("Lilac", Color(0xFFC7B2FF)),
    BERRY("Berry", Color(0xFFFF9EC0))
}

/** How the person has dressed Blossom. Nothing is locked; every choice is free. */
@Immutable
data class FlowerLook(
    val shape: PetalShape = PetalShape.ROUND,
    val face: FaceStyle = FaceStyle.CLASSIC,
    val accessory: Accessory = Accessory.NONE,
    val color: FaceColor = FaceColor.BUTTER
) {
    companion object {
        val Default = FlowerLook()

        fun parse(shape: String, face: String, accessory: String, color: String) = FlowerLook(
            shape = PetalShape.entries.firstOrNull { it.name == shape } ?: PetalShape.ROUND,
            face = FaceStyle.entries.firstOrNull { it.name == face } ?: FaceStyle.CLASSIC,
            accessory = Accessory.entries.firstOrNull { it.name == accessory } ?: Accessory.NONE,
            color = FaceColor.entries.firstOrNull { it.name == color } ?: FaceColor.BUTTER
        )
    }
}

val LocalFlowerLook = compositionLocalOf { FlowerLook.Default }

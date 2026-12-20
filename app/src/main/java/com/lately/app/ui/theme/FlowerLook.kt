package com.lately.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class PetalShape(val label: String) {
    ROUND("Soft"),
    POINTED("Leaf"),
    NOTCHED("Heart"),
    FLOWING("Mane")
}

/** How a petal shows how full it is. All of them read well when half full. */
enum class FillStyle(val label: String) {
    SOFT("Soft curve"),
    LIQUID("Liquid flow"),
    BANDS("Bands")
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
    val color: FaceColor = FaceColor.BUTTER,
    val fill: FillStyle = FillStyle.SOFT
) {
    companion object {
        val Default = FlowerLook()

        fun parse(shape: String, face: String, accessory: String, color: String, fill: String = "SOFT") = FlowerLook(
            shape = PetalShape.entries.firstOrNull { it.name == shape } ?: PetalShape.ROUND,
            face = FaceStyle.entries.firstOrNull { it.name == face } ?: FaceStyle.CLASSIC,
            accessory = Accessory.entries.firstOrNull { it.name == accessory } ?: Accessory.NONE,
            color = FaceColor.entries.firstOrNull { it.name == color } ?: FaceColor.BUTTER,
            fill = FillStyle.entries.firstOrNull { it.name == fill } ?: FillStyle.SOFT
        )
    }
}

val LocalFlowerLook = compositionLocalOf { FlowerLook.Default }

package com.lately.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.lately.app.data.model.UserEntity

/** Blossom's whole face: a plain flower face, a small cat, or Mochi, a round bunny-kitten with floppy ears. */
enum class FaceKind(val label: String) {
    FLOWER("Flower"),
    CAT("Cat"),
    MOCHI("Mochi")
}

enum class PetalShape(val label: String) {
    ROUND("Soft"),
    POINTED("Leaf"),
    NOTCHED("Heart"),
    FLOWING("Mane"),
    DAISY("Daisy"),
    SPOON("Spoon"),
    BLADE("Blade"),
    CLOUD("Cloud")
}

/** How a petal shows how full it is. All of them read well when half full. */
enum class FillStyle(val label: String) {
    SOFT("Soft curve"),
    LIQUID("Liquid flow"),
    BANDS("Bands"),
    BUBBLES("Bubbles"),
    GRADIENT("Gradient"),
    STRIPES("Stripes")
}

enum class FaceStyle(val label: String) {
    CLASSIC("Classic"),
    SPARKLE("Sparkle"),
    DOTS("Dots"),
    CHILL("Chill")
}

enum class Accessory(val label: String) {
    NONE("None"),
    SPROUT("Sprout"),
    BOW("Bow"),
    CROWN("Crown"),
    GLASSES("Glasses"),
    SHADES("Shades"),
    SPARKLES("Sparkles"),
    HALO("Halo"),
    HEADPHONES("Headphones"),
    WIZARD("Wizard hat"),
    PARTY("Party hat")
}

enum class FaceColor(val label: String, val color: Color) {
    BUTTER("Butter", Color(0xFFFFD166)),
    PEACH("Peach", Color(0xFFFFB59E)),
    CORAL("Coral", Color(0xFFFF9585)),
    BERRY("Berry", Color(0xFFFF9EC0)),
    LILAC("Lilac", Color(0xFFC7B2FF)),
    SKY("Sky", Color(0xFF9CCBFF)),
    MINT("Mint", Color(0xFF9EE6C4)),
    SAGE("Sage", Color(0xFFBFDDA8)),
    CREAM("Cream", Color(0xFFF7E8CC)),
    SNOW("Snow", Color(0xFFFFFFFF)),
    CUSTOM("Any color", Color(0xFFFFD166))
}

/** How Blossom is dressed. Nothing is locked; every choice is free. */
@Immutable
data class FlowerLook(
    val kind: FaceKind = FaceKind.CAT,
    val shape: PetalShape = PetalShape.ROUND,
    val face: FaceStyle = FaceStyle.CLASSIC,
    val accessory: Accessory = Accessory.NONE,
    val color: FaceColor = FaceColor.BUTTER,
    val fill: FillStyle = FillStyle.SOFT
) {
    companion object {
        val Default = FlowerLook()

        fun parse(
            kind: String, shape: String, face: String, accessory: String, color: String, fill: String
        ) = FlowerLook(
            kind = FaceKind.entries.firstOrNull { it.name == kind } ?: FaceKind.CAT,
            shape = PetalShape.entries.firstOrNull { it.name == shape } ?: PetalShape.ROUND,
            face = FaceStyle.entries.firstOrNull { it.name == face } ?: FaceStyle.CLASSIC,
            accessory = Accessory.entries.firstOrNull { it.name == accessory } ?: Accessory.NONE,
            color = FaceColor.entries.firstOrNull { it.name == color } ?: FaceColor.BUTTER,
            fill = FillStyle.entries.firstOrNull { it.name == fill } ?: FillStyle.SOFT
        )
    }
}

fun UserEntity.flowerLook() = FlowerLook.parse(faceKind, petalShape, faceStyle, accessory, faceColor, fillStyle)

/** The same profile with [look] written into it, in one piece. */
fun UserEntity.withLook(look: FlowerLook) = copy(
    faceKind = look.kind.name,
    petalShape = look.shape.name,
    faceStyle = look.face.name,
    accessory = look.accessory.name,
    faceColor = look.color.name,
    fillStyle = look.fill.name
)

val LocalFlowerLook = compositionLocalOf { FlowerLook.Default }

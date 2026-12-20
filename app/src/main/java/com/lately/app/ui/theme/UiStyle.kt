package com.lately.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

/** How buttons, cards and chips are built. Every style keeps the same layout and colors. */
enum class UiStyle(val label: String) {
    FLAT("Flat"),
    CHUNKY("Chunky"),
    OUTLINE("Outline"),
    SOFT("Soft depth"),
    GLASS("Liquid glass");

    companion object {
        const val KEY = "uiStyle"
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: FLAT
    }
}

val LocalUiStyle = staticCompositionLocalOf { UiStyle.FLAT }

private fun darken(c: Color, by: Float) = lerp(c, Color.Black, by)
private fun lighten(c: Color, by: Float) = lerp(c, Color.White, by)

/**
 * Paints a button, card or chip in the chosen [UiStyle]. [raised] is true for things that should
 * pop (primary buttons) and false for resting surfaces (cards). [outlineColor] is used by the
 * outline and chunky styles.
 */
@Composable
fun Modifier.surfaceStyle(color: Color, shape: Shape, raised: Boolean = false, outlineColor: Color = Lately.palette.line): Modifier {
    val style = LocalUiStyle.current
    val palette = Lately.palette
    val brush: Brush = SolidColor(color)

    return when (style) {
        UiStyle.FLAT -> this.background(brush, shape)

        UiStyle.CHUNKY -> {
            // A solid lip under the shape, like a physical key. The lip adds 4dp of height.
            val lip = if (raised) darken(color, 0.28f) else palette.line
            this
                .padding(bottom = 4.dp)
                .drawBehind {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    translate(0f, 4.dp.toPx()) { fillOutline(outline, lip) }
                }
                .background(brush, shape)
                .border(2.dp, if (raised) darken(color, 0.28f) else outlineColor, shape)
        }

        // Outline keeps every fill as it is (so a chosen option never changes color) and adds a clear border.
        UiStyle.OUTLINE -> this
            .background(brush, shape)
            .border(2.dp, if (raised) darken(color, 0.3f) else palette.ink.copy(alpha = 0.55f), shape)

        // Frosted glass: see-through fill, a bright edge at the top-left fading to nothing, and a soft shadow.
        UiStyle.GLASS -> {
            val a = if (raised) 0.92f else if (palette.isDark) 0.34f else 0.52f
            this
                .shadow(
                    if (raised) 10.dp else 6.dp, shape,
                    ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.2f)
                )
                .background(
                    Brush.verticalGradient(listOf(lighten(color, 0.22f).copy(alpha = a), color.copy(alpha = a * 0.78f))),
                    shape
                )
                .border(
                    1.dp,
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.3f))),
                    shape
                )
        }

        UiStyle.SOFT -> this
            .shadow(
                if (raised) 8.dp else 4.dp, shape,
                ambientColor = palette.ink.copy(alpha = 0.18f), spotColor = palette.ink.copy(alpha = 0.28f)
            )
            .background(brush, shape)
    }
}


// ---- Fonts ---------------------------------------------------------------------------

enum class AppFont(val label: String, val family: () -> FontFamily) {
    NUNITO("Friendly", { Nunito }),
    CLEAN("Clean", { FontFamily.SansSerif }),
    SERIF("Classic", { FontFamily.Serif }),
    TYPEWRITER("Typewriter", { FontFamily.Monospace }),
    HANDWRITTEN("Handwritten", { FontFamily.Cursive });

    companion object {
        const val KEY = "font"
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: NUNITO
    }
}

fun typographyFor(font: AppFont): Typography {
    if (font == AppFont.NUNITO) return Typography
    val f = font.family()
    return Typography.copy(
        displayLarge = Typography.displayLarge.copy(fontFamily = f),
        displayMedium = Typography.displayMedium.copy(fontFamily = f),
        headlineMedium = Typography.headlineMedium.copy(fontFamily = f),
        headlineSmall = Typography.headlineSmall.copy(fontFamily = f),
        titleMedium = Typography.titleMedium.copy(fontFamily = f),
        bodyLarge = Typography.bodyLarge.copy(fontFamily = f),
        bodyMedium = Typography.bodyMedium.copy(fontFamily = f),
        labelLarge = Typography.labelLarge.copy(fontFamily = f),
        labelSmall = Typography.labelSmall.copy(fontFamily = f)
    )
}

private fun DrawScope.fillOutline(outline: Outline, color: Color) {
    when (outline) {
        is Outline.Rectangle -> drawRect(color, outline.rect.topLeft, outline.rect.size)
        is Outline.Rounded -> drawPath(Path().apply { addRoundRect(outline.roundRect) }, color)
        is Outline.Generic -> drawPath(outline.path, color)
    }
}
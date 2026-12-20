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
    SOFT("Soft depth");

    companion object {
        const val KEY = "uiStyle"
        const val GRADIENT_KEY = "gradients"
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: FLAT
    }
}

val LocalUiStyle = staticCompositionLocalOf { UiStyle.FLAT }
val LocalGradients = staticCompositionLocalOf { false }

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
    val gradients = LocalGradients.current
    val palette = Lately.palette
    val brush: Brush = if (gradients) {
        Brush.verticalGradient(listOf(lighten(color, 0.14f), color, darken(color, 0.08f)))
    } else SolidColor(color)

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

        UiStyle.OUTLINE -> this
            .background(if (raised) Color.Transparent else palette.bg, shape)
            .border(2.dp, if (raised) color else outlineColor, shape)

        UiStyle.SOFT -> this
            .shadow(
                if (raised) 8.dp else 4.dp, shape,
                ambientColor = palette.ink.copy(alpha = 0.18f), spotColor = palette.ink.copy(alpha = 0.28f)
            )
            .background(brush, shape)
    }
}

/** Whether text on a primary button must switch to the accent color (outline style has no fill). */
@Composable
fun primaryTextOnOutline(): Boolean = LocalUiStyle.current == UiStyle.OUTLINE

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
package com.lately.app.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Mood
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.drawFaceFeatures
import com.lately.app.ui.theme.FaceColor
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FaceKind
import com.lately.app.ui.theme.FaceStyle
import com.lately.app.ui.theme.blobPath
import com.lately.app.ui.theme.flowerLook
import com.lately.app.ui.theme.paletteFor
import com.lately.app.ui.theme.tone
import kotlin.math.max
import kotlin.math.sin
import androidx.compose.ui.graphics.Canvas as GCanvas

/**
 * Draws pictures for the widget. A widget cannot run Compose, so Blossom and the mood faces are drawn
 * into bitmaps with the same drawing code the app uses, and set on image views.
 */
object WidgetArt {
    private fun draw(context: Context, px: Int, block: DrawScope.() -> Unit): Bitmap {
        val img = ImageBitmap(px, px)
        CanvasDrawScope().draw(Density(context.resources.displayMetrics.density), LayoutDirection.Ltr, GCanvas(img), Size(px.toFloat(), px.toFloat()), block)
        return img.asAndroidBitmap()
    }

    private fun themeFor(context: Context, user: UserEntity?): String {
        val mode = user?.themeMode ?: "DARK"
        if (mode != "AUTO") return mode
        val night = context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES
        return if (night) "DARK" else "LIGHT"
    }

    /** Your Blossom: one liquid-filled petal per area at today's level, and the face for today's mood. */
    fun flower(context: Context, user: UserEntity?, areas: List<LifeAreaEntity>, scores: Map<String, Int>, expression: FaceExpression, custom: String?, px: Int): Bitmap {
        val palette = paletteFor(themeFor(context, user))
        val look = user?.flowerLook() ?: com.lately.app.ui.theme.FlowerLook.Default
        val faceColor = if (look.color == FaceColor.CUSTOM && custom != null) parseHexColor(custom) else look.color.color
        val list = areas.ifEmpty {
            listOf("#7DB4F5", "#A8D672", "#FFD166", "#F28BA8", "#B79CF2").mapIndexed { i, h -> LifeAreaEntity("w$i", "", "leaf", h, i) }
        }
        return draw(context, px) {
            val r = size.minDimension / 2f * 0.97f
            val c = Offset(size.width / 2f, size.height / 2f)
            val n = list.size
            val rIn = r * 0.2f
            val len = r - rIn
            val halfW = (r * 0.5f * sin(Math.PI / max(n, 3)).toFloat() * 1.35f).coerceAtMost(r * 0.4f)
            list.forEachIndexed { i, area ->
                val tone = palette.tone(parseHexColor(area.hexColor))
                val level = (scores[area.id] ?: 0) / 5f
                rotate(360f * i / n, c) {
                    val top = c.y - rIn - len
                    val base = c.y - rIn
                    val petal = Path().apply {
                        moveTo(c.x, base)
                        cubicTo(c.x + halfW * 1.3f, base - len * 0.1f, c.x + halfW * 1.2f, top + len * 0.05f, c.x, top)
                        cubicTo(c.x - halfW * 1.2f, top + len * 0.05f, c.x - halfW * 1.3f, base - len * 0.1f, c.x, base)
                        close()
                    }
                    drawPath(petal, lerp(palette.surfaceHigh, tone.fill, 0.18f))
                    if (level > 0f) {
                        val surface = base - (base - top) * level
                        clipPath(petal) {
                            val wave = Path().apply {
                                moveTo(c.x - halfW * 2f, base + 2f)
                                val steps = 12
                                for (s in 0..steps) {
                                    val x = c.x - halfW * 2f + halfW * 4f * s / steps
                                    lineTo(x, surface + sin(s * 1.1f + i) * len * 0.022f)
                                }
                                lineTo(c.x + halfW * 2f, base + 2f)
                                close()
                            }
                            drawPath(wave, tone.fill)
                        }
                    }
                    drawPath(petal, tone.fill.copy(alpha = 0.85f), style = Stroke(r * 0.018f))
                }
            }
            val fr = r * 0.34f
            drawCircle(faceColor, fr, c)
            drawFaceFeatures(c, fr, expression, FaceStyle.CLASSIC, if (look.kind == FaceKind.CAT) FaceKind.FLOWER else look.kind, FaceInk, 0f, Offset.Zero, 0f)
        }
    }

    /** A round mood badge with its face, in the mood's color for the current theme. */
    fun moodBadge(context: Context, user: UserEntity?, mood: Mood, px: Int, selected: Boolean): Bitmap {
        val palette = paletteFor(themeFor(context, user))
        val tone = palette.tone(parseHexColor(mood.hex))
        return draw(context, px) {
            val w = size.width
            val blob = blobPath(w * 0.92f, w * 0.92f, mood.ordinal + 3, 0.07f)
            translate(w * 0.04f, w * 0.04f) {
                drawPath(blob, if (selected) tone.fill else tone.fill.copy(alpha = 0.92f))
            }
            if (selected) drawRoundRect(Color.White.copy(alpha = 0.0f), Offset.Zero, size, CornerRadius(1f))
            val r = w * 0.34f
            drawFaceFeatures(Offset(w / 2f, w / 2f), r, mood.expression, FaceStyle.CLASSIC, FaceKind.FLOWER, FaceInk, 0f, Offset.Zero, 0f)
        }
    }
}
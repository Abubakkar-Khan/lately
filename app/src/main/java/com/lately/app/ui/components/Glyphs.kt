package com.lately.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Every icon in the app is drawn here as a stroked path on a 24 x 24 grid.
 * No emoji, no icon fonts.
 */
@Composable
fun GlyphIcon(
    key: String,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    strokeWidth: Float = 1.9f
) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension / 24f
        scale(scale = s, pivot = Offset.Zero) {
            drawGlyph(key, tint, strokeWidth)
        }
    }
}

private fun DrawScope.line(color: Color, w: Float, x1: Float, y1: Float, x2: Float, y2: Float) {
    drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = w, cap = StrokeCap.Round)
}

private fun DrawScope.drawGlyph(key: String, color: Color, w: Float) {
    val stroke = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (key) {
        "heart" -> drawPath(Path().apply {
            moveTo(12f, 20f)
            cubicTo(5f, 15f, 3f, 11f, 3f, 8.5f)
            cubicTo(3f, 6f, 5f, 4.5f, 7.2f, 4.5f)
            cubicTo(9.2f, 4.5f, 11f, 5.8f, 12f, 7.8f)
            cubicTo(13f, 5.8f, 14.8f, 4.5f, 16.8f, 4.5f)
            cubicTo(19f, 4.5f, 21f, 6f, 21f, 8.5f)
            cubicTo(21f, 11f, 19f, 15f, 12f, 20f)
            close()
        }, color, style = stroke)

        "pulse" -> drawPath(Path().apply {
            moveTo(2.5f, 12f); lineTo(7f, 12f); lineTo(9.5f, 6f)
            lineTo(13.5f, 18f); lineTo(16f, 12f); lineTo(21.5f, 12f)
        }, color, style = stroke)

        "book" -> {
            drawPath(Path().apply {
                moveTo(7f, 3.5f); lineTo(18.5f, 3.5f); lineTo(18.5f, 20.5f); lineTo(7f, 20.5f)
                quadraticBezierTo(5f, 20.5f, 5f, 18.5f); lineTo(5f, 5.5f)
                quadraticBezierTo(5f, 3.5f, 7f, 3.5f); close()
            }, color, style = stroke)
            line(color, w, 5f, 16.5f, 18.5f, 16.5f)
        }

        "case" -> {
            drawPath(Path().apply {
                addRoundRect(RoundRect(Rect(3f, 7.5f, 21f, 19.5f), CornerRadius(3.5f)))
                moveTo(9f, 7.5f); lineTo(9f, 5.8f)
                quadraticBezierTo(9f, 4.5f, 10.3f, 4.5f); lineTo(13.7f, 4.5f)
                quadraticBezierTo(15f, 4.5f, 15f, 5.8f); lineTo(15f, 7.5f)
            }, color, style = stroke)
            line(color, w, 3f, 13f, 21f, 13f)
        }

        "leaf" -> {
            drawPath(Path().apply {
                moveTo(5f, 19f)
                cubicTo(5f, 10f, 10f, 5f, 19f, 5f)
                cubicTo(19f, 14f, 14f, 19f, 5f, 19f)
                close()
            }, color, style = stroke)
            line(color, w, 5f, 19f, 13f, 11f)
        }

        "moon" -> drawPath(Path().apply {
            moveTo(20f, 14.5f)
            cubicTo(19f, 18.5f, 15f, 21f, 11f, 20.5f)
            cubicTo(6.5f, 20f, 3f, 16.5f, 3f, 12f)
            cubicTo(3f, 8f, 5.8f, 4.8f, 9.5f, 4f)
            cubicTo(7.5f, 7.5f, 8f, 12f, 11f, 14.8f)
            cubicTo(13.8f, 17.3f, 17.5f, 16.5f, 20f, 14.5f)
            close()
        }, color, style = stroke)

        "home" -> {
            drawPath(Path().apply {
                moveTo(3.5f, 11.5f); lineTo(12f, 4f); lineTo(20.5f, 11.5f)
                moveTo(6f, 10f); lineTo(6f, 19.5f); lineTo(18f, 19.5f); lineTo(18f, 10f)
                moveTo(10f, 19.5f); lineTo(10f, 14.5f); lineTo(14f, 14.5f); lineTo(14f, 19.5f)
            }, color, style = stroke)
        }

        "spark" -> drawPath(Path().apply {
            moveTo(12f, 3f)
            cubicTo(12.5f, 8f, 16f, 11.5f, 21f, 12f)
            cubicTo(16f, 12.5f, 12.5f, 16f, 12f, 21f)
            cubicTo(11.5f, 16f, 8f, 12.5f, 3f, 12f)
            cubicTo(8f, 11.5f, 11.5f, 8f, 12f, 3f)
            close()
        }, color, style = stroke)

        "sun" -> {
            drawCircle(color, radius = 4f, center = Offset(12f, 12f), style = stroke)
            for (i in 0 until 8) {
                val a = (PI / 4 * i).toFloat()
                line(
                    color, w,
                    12f + 7.2f * cos(a), 12f + 7.2f * sin(a),
                    12f + 9.6f * cos(a), 12f + 9.6f * sin(a)
                )
            }
        }

        "plus" -> {
            line(color, w, 12f, 5f, 12f, 19f)
            line(color, w, 5f, 12f, 19f, 12f)
        }

        "close" -> {
            line(color, w, 6f, 6f, 18f, 18f)
            line(color, w, 18f, 6f, 6f, 18f)
        }

        "check" -> drawPath(Path().apply {
            moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f)
        }, color, style = stroke)

        "up" -> drawPath(Path().apply {
            moveTo(12f, 19f); lineTo(12f, 5.5f)
            moveTo(6.5f, 11f); lineTo(12f, 5.5f); lineTo(17.5f, 11f)
        }, color, style = stroke)

        "down" -> drawPath(Path().apply {
            moveTo(12f, 5f); lineTo(12f, 18.5f)
            moveTo(6.5f, 13f); lineTo(12f, 18.5f); lineTo(17.5f, 13f)
        }, color, style = stroke)

        "back" -> drawPath(Path().apply {
            moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
        }, color, style = stroke)

        "trash" -> {
            line(color, w, 5f, 7f, 19f, 7f)
            drawPath(Path().apply {
                moveTo(9.5f, 7f); lineTo(9.5f, 5f); lineTo(14.5f, 5f); lineTo(14.5f, 7f)
                moveTo(6.5f, 7f); lineTo(7.5f, 19f)
                quadraticBezierTo(7.6f, 20f, 8.6f, 20f); lineTo(15.4f, 20f)
                quadraticBezierTo(16.4f, 20f, 16.5f, 19f); lineTo(17.5f, 7f)
            }, color, style = stroke)
        }

        // Navigation glyphs
        "today" -> {
            drawCircle(color, radius = 2.6f, center = Offset(12f, 12f), style = stroke)
            for (i in 0 until 5) {
                val a = (2 * PI / 5 * i - PI / 2).toFloat()
                drawCircle(
                    color, radius = 3f,
                    center = Offset(12f + 6.4f * cos(a), 12f + 6.4f * sin(a)),
                    style = stroke
                )
            }
        }

        "lately" -> {
            line(color, w + 0.8f, 6f, 19f, 6f, 12f)
            line(color, w + 0.8f, 12f, 19f, 12f, 5f)
            line(color, w + 0.8f, 18f, 19f, 18f, 9f)
        }

        "me" -> {
            drawCircle(color, radius = 3.8f, center = Offset(12f, 8.5f), style = stroke)
            drawPath(Path().apply {
                moveTo(4.8f, 20.2f)
                cubicTo(4.8f, 15.5f, 8.2f, 13.6f, 12f, 13.6f)
                cubicTo(15.8f, 13.6f, 19.2f, 15.5f, 19.2f, 20.2f)
            }, color, style = stroke)
        }

        "spin" -> {
            drawArc(color, -60f, 270f, false, Offset(4.5f, 4.5f), androidx.compose.ui.geometry.Size(15f, 15f), style = stroke)
            drawPath(Path().apply {
                moveTo(3.2f, 10.6f); lineTo(5.5f, 8.2f); lineTo(8.4f, 9.7f)
            }, color, style = stroke)
        }
        "journal" -> {
            drawPath(Path().apply {
                addRoundRect(RoundRect(Rect(5f, 3.5f, 19f, 20.5f), CornerRadius(3f)))
            }, color, style = stroke)
            line(color, w, 9f, 3.5f, 9f, 20.5f)
            line(color, w, 12.5f, 8.5f, 16f, 8.5f)
            line(color, w, 12.5f, 12.5f, 16f, 12.5f)
        }

        "memories" -> {
            drawPath(Path().apply {
                addRoundRect(RoundRect(Rect(3.5f, 5f, 20.5f, 19f), CornerRadius(3.5f)))
                moveTo(3.8f, 16.5f); lineTo(9f, 11.5f); lineTo(13f, 15.2f); lineTo(16f, 12.8f); lineTo(20.2f, 16.8f)
            }, color, style = stroke)
            drawCircle(color, radius = 1.5f, center = Offset(16.2f, 9.2f))
        }

        "pencil" -> {
            drawPath(Path().apply {
                moveTo(5f, 19f); lineTo(5.9f, 15f); lineTo(15.6f, 5.3f); lineTo(18.7f, 8.4f)
                lineTo(9f, 18.1f); close()
            }, color, style = stroke)
            line(color, w, 13.6f, 7.4f, 16.6f, 10.4f)
        }

        "gear" -> {
            drawCircle(color, radius = 3.2f, center = Offset(12f, 12f), style = stroke)
            drawCircle(color, radius = 7f, center = Offset(12f, 12f), style = stroke)
            for (i in 0 until 8) {
                val a = (PI / 4 * i).toFloat()
                line(color, w + 0.4f, 12f + 7f * cos(a), 12f + 7f * sin(a), 12f + 9.6f * cos(a), 12f + 9.6f * sin(a))
            }
        }

        "chevron" -> drawPath(Path().apply {
            moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f)
        }, color, style = stroke)

        "download" -> {
            drawPath(Path().apply {
                moveTo(12f, 4f); lineTo(12f, 15f)
                moveTo(7.5f, 10.8f); lineTo(12f, 15.3f); lineTo(16.5f, 10.8f)
            }, color, style = stroke)
            line(color, w, 5f, 19.5f, 19f, 19.5f)
        }

        "shield" -> drawPath(Path().apply {
            moveTo(12f, 3.5f); lineTo(19f, 6.5f); lineTo(19f, 11.5f)
            cubicTo(19f, 16f, 15.5f, 19f, 12f, 20.5f)
            cubicTo(8.5f, 19f, 5f, 16f, 5f, 11.5f)
            lineTo(5f, 6.5f); close()
        }, color, style = stroke)

        "lock" -> drawPath(Path().apply {
            moveTo(6.5f, 11f); lineTo(17.5f, 11f); lineTo(17.5f, 19.5f); lineTo(6.5f, 19.5f); close()
            moveTo(8.8f, 11f); lineTo(8.8f, 8f); cubicTo(8.8f, 3.6f, 15.2f, 3.6f, 15.2f, 8f); lineTo(15.2f, 11f)
        }, color, style = stroke)
        "sound", "mute" -> {
            drawPath(Path().apply {
                moveTo(4f, 9.5f); lineTo(8f, 9.5f); lineTo(12.5f, 5.5f); lineTo(12.5f, 18.5f); lineTo(8f, 14.5f); lineTo(4f, 14.5f); close()
            }, color, style = stroke)
            if (key == "sound") {
                drawPath(Path().apply {
                    moveTo(15.5f, 9f); quadraticBezierTo(17.6f, 12f, 15.5f, 15f)
                    moveTo(18.2f, 6.6f); quadraticBezierTo(21.8f, 12f, 18.2f, 17.4f)
                }, color, style = stroke)
            } else {
                drawPath(Path().apply {
                    moveTo(16f, 9.5f); lineTo(21f, 14.5f); moveTo(21f, 9.5f); lineTo(16f, 14.5f)
                }, color, style = stroke)
            }
        }
        "textsize" -> {
            drawPath(Path().apply {
                moveTo(3f, 19f); lineTo(8f, 6f); lineTo(13f, 19f)
                moveTo(4.9f, 14.5f); lineTo(11.1f, 14.5f)
                moveTo(14.8f, 19f); lineTo(18f, 11.5f); lineTo(21.2f, 19f)
                moveTo(16f, 16.6f); lineTo(20f, 16.6f)
            }, color, style = stroke)
        }

        "bell" -> {
            drawPath(Path().apply {
                moveTo(6f, 17f)
                cubicTo(6f, 17f, 7f, 15.5f, 7f, 11f)
                cubicTo(7f, 7.5f, 9.2f, 5.5f, 12f, 5.5f)
                cubicTo(14.8f, 5.5f, 17f, 7.5f, 17f, 11f)
                cubicTo(17f, 15.5f, 18f, 17f, 18f, 17f)
                close()
                moveTo(10f, 19.8f); quadraticBezierTo(12f, 21.8f, 14f, 19.8f)
            }, color, style = stroke)
            line(color, w, 12f, 3.5f, 12f, 5.5f)
        }

        "palette" -> {
            drawCircle(color, radius = 8.5f, center = Offset(12f, 12f), style = stroke)
            drawCircle(color, radius = 1.2f, center = Offset(8.2f, 10.8f))
            drawCircle(color, radius = 1.2f, center = Offset(12f, 7.6f))
            drawCircle(color, radius = 1.2f, center = Offset(15.8f, 10.8f))
            drawCircle(color, radius = 1.2f, center = Offset(15.2f, 15.2f))
        }

        "eye" -> {
            drawPath(Path().apply {
                moveTo(2.8f, 12f)
                cubicTo(6f, 6.5f, 18f, 6.5f, 21.2f, 12f)
                cubicTo(18f, 17.5f, 6f, 17.5f, 2.8f, 12f)
                close()
            }, color, style = stroke)
            drawCircle(color, radius = 3f, center = Offset(12f, 12f), style = stroke)
        }

        "info" -> {
            drawCircle(color, radius = 9f, center = Offset(12f, 12f), style = stroke)
            line(color, w, 12f, 11f, 12f, 16.5f)
            drawCircle(color, radius = 1.1f, center = Offset(12f, 7.9f))
        }

        "calendar" -> {
            drawPath(Path().apply {
                addRoundRect(RoundRect(Rect(4f, 5.5f, 20f, 20f), CornerRadius(3.5f)))
            }, color, style = stroke)
            line(color, w, 4f, 10f, 20f, 10f)
            line(color, w, 8f, 3.5f, 8f, 7f)
            line(color, w, 16f, 3.5f, 16f, 7f)
        }
        else -> drawCircle(color, radius = 6f, center = Offset(12f, 12f), style = stroke)
    }
}

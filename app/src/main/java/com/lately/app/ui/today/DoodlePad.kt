package com.lately.app.ui.today

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.lately.app.data.GameEngine
import com.lately.app.domain.Mood
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.ColorDot
import com.lately.app.ui.components.WheelDialog
import com.lately.app.ui.components.starPath
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.overshoot
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberTick
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import androidx.compose.ui.graphics.Canvas as GCanvas

private enum class Pen(val label: String) {
    PEN("Pen"), MARKER("Marker"), NEON("Neon"), RAINBOW("Rainbow"), SPARKLE("Sparkle"), SAND("Sand rake"), STAMP("Stamps"), ERASER("Eraser")
}

private enum class Stamp(val label: String) { BLOSSOM("Blossom"), FLOWER("Flower"), STAR("Star"), HEART("Heart"), LEAF("Leaf") }

private enum class Paper(val label: String) { PAPER("Paper"), SAND("Sand"), NIGHT("Night"), DOTS("Dots"), SUNSET("Sunset") }

/** One thing drawn: a stroke or a trail of stamps. Widths and points are in pixels. */
private class Mark(
    val pen: Pen, val color: Color, val width: Float, val sym: Int, val points: List<Offset>, val stamp: Stamp, val born: Float
) {
    val path: Path by lazy { smooth(points) }
}

private val Rainbow = listOf(Color(0xFFFF5E7E), Color(0xFFFFA24C), Color(0xFFFFE066), Color(0xFF6BE675), Color(0xFF4CC9F0), Color(0xFF7B6CF6), Color(0xFFD86BFF))

private val Prompts = listOf(
    "Draw how today feels.", "Draw something that made you smile.", "Doodle your worry, then draw it very small.",
    "Draw a place where you feel safe.", "Draw your mood as weather.", "Draw what you want more of.",
    "Draw yourself as a plant.", "Draw something you are thankful for.", "Doodle with your eyes closed.",
    "Draw the color of this moment.", "Draw a tiny home for your feelings.", "Fill the page with one shape.",
    "Draw a gift for future you.", "Draw what rest looks like."
)

/** Swatches: the ten mood colors, plus white and ink. */
private val MoodSwatches: List<Color> = Mood.entries.map { parseHexColor(it.hex) }

/** Pentatonic ratios, so any notes the brush plays sound good together. */
private val Scale = floatArrayOf(1f, 1.125f, 1.25f, 1.5f, 1.667f, 2f)

private fun smooth(pts: List<Offset>): Path = Path().apply {
    if (pts.isEmpty()) return@apply
    moveTo(pts[0].x, pts[0].y)
    if (pts.size == 1) { lineTo(pts[0].x + 0.1f, pts[0].y); return@apply }
    for (i in 1 until pts.size) {
        val a = pts[i - 1]
        val b = pts[i]
        quadraticTo(a.x, a.y, (a.x + b.x) / 2f, (a.y + b.y) / 2f)
    }
    lineTo(pts.last().x, pts.last().y)
}

/** Three parallel grooves along a path, like a rake in sand. */
private fun rakePaths(pts: List<Offset>, spacing: Float): List<Path> {
    if (pts.size < 2) return emptyList()
    return (-1..1).map { k ->
        Path().apply {
            pts.forEachIndexed { i, p ->
                val a = pts[max(i - 1, 0)]
                val b = pts[min(i + 1, pts.lastIndex)]
                val ang = atan2(b.y - a.y, b.x - a.x) + (PI / 2).toFloat()
                val o = Offset(p.x + cos(ang) * k * spacing, p.y + sin(ang) * k * spacing)
                if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y)
            }
        }
    }
}

// ---- Drawing -------------------------------------------------------------------------------

private fun DrawScope.drawPaper(paper: Paper, dark: Boolean) {
    when (paper) {
        Paper.PAPER -> drawRect(if (dark) Color(0xFF27232D) else Color(0xFFFFFBF2))
        Paper.SAND -> drawRect(Brush.verticalGradient(listOf(if (dark) Color(0xFF4A402F) else Color(0xFFF3E4C4), if (dark) Color(0xFF32291D) else Color(0xFFE2CBA0))))
        Paper.NIGHT -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF11132B), Color(0xFF2A1F4D))))
            for (i in 0 until 46) {
                val x = ((i * 37 + 11) % 100) / 100f * size.width
                val y = ((i * 61 + 7) % 100) / 100f * size.height
                drawCircle(Color.White.copy(alpha = 0.25f + 0.5f * ((i * 13) % 10) / 10f), (0.8f + (i % 3) * 0.7f).dp.toPx(), Offset(x, y))
            }
        }
        Paper.DOTS -> {
            drawRect(if (dark) Color(0xFF27232D) else Color(0xFFFFFBF2))
            val step = 26.dp.toPx()
            var y = step
            while (y < size.height) {
                var x = step
                while (x < size.width) { drawCircle((if (dark) Color.White else Color.Black).copy(alpha = 0.16f), 1.4.dp.toPx(), Offset(x, y)); x += step }
                y += step
            }
        }
        Paper.SUNSET -> drawRect(Brush.verticalGradient(listOf(Color(0xFFFFB38A), Color(0xFFF28BA8), Color(0xFF7C5CC4))))
    }
}

private fun DrawScope.drawStamp(stamp: Stamp, c: Offset, s: Float, color: Color) {
    when (stamp) {
        Stamp.STAR -> drawPath(starPath(c.x, c.y, s * 0.95f), color)
        Stamp.HEART -> {
            val h = Path().apply {
                moveTo(c.x, c.y + s * 0.8f)
                cubicTo(c.x - s * 1.5f, c.y - s * 0.1f, c.x - s * 0.7f, c.y - s * 1.1f, c.x, c.y - s * 0.35f)
                cubicTo(c.x + s * 0.7f, c.y - s * 1.1f, c.x + s * 1.5f, c.y - s * 0.1f, c.x, c.y + s * 0.8f)
                close()
            }
            drawPath(h, color)
        }
        Stamp.LEAF -> {
            val l = Path().apply {
                moveTo(c.x - s * 0.9f, c.y + s * 0.6f)
                quadraticTo(c.x - s * 0.7f, c.y - s * 1f, c.x + s * 0.9f, c.y - s * 0.8f)
                quadraticTo(c.x + s * 0.8f, c.y + s * 0.9f, c.x - s * 0.9f, c.y + s * 0.6f)
                close()
            }
            drawPath(l, color)
            drawLine(Color.White.copy(alpha = 0.5f), Offset(c.x - s * 0.8f, c.y + s * 0.55f), Offset(c.x + s * 0.6f, c.y - s * 0.55f), strokeWidth = s * 0.08f, cap = StrokeCap.Round)
        }
        Stamp.FLOWER -> {
            for (k in 0 until 5) {
                val a = (k * 2 * PI / 5).toFloat() - (PI / 2).toFloat()
                drawCircle(color, s * 0.48f, Offset(c.x + cos(a) * s * 0.62f, c.y + sin(a) * s * 0.62f))
            }
            drawCircle(Color(0xFFFFD166), s * 0.34f, c)
        }
        Stamp.BLOSSOM -> {
            for (k in 0 until 7) {
                rotate(k * 360f / 7f, c) { drawOval(color, Offset(c.x - s * 0.34f, c.y - s * 1.12f), Size(s * 0.68f, s * 0.95f)) }
            }
            drawCircle(Color(0xFFFFD35C), s * 0.56f, c)
            drawCircle(FaceInk, s * 0.07f, Offset(c.x - s * 0.19f, c.y - s * 0.06f))
            drawCircle(FaceInk, s * 0.07f, Offset(c.x + s * 0.19f, c.y - s * 0.06f))
            drawArc(FaceInk, 20f, 140f, false, Offset(c.x - s * 0.17f, c.y - s * 0.02f), Size(s * 0.34f, s * 0.26f), style = Stroke(s * 0.06f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawOne(m: Mark, now: Float, dark: Boolean) {
    val round = Stroke(m.width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (m.pen) {
        Pen.PEN -> drawPath(m.path, m.color, style = round)
        Pen.MARKER -> drawPath(m.path, m.color.copy(alpha = 0.55f), style = Stroke(m.width * 2.2f, cap = StrokeCap.Square, join = StrokeJoin.Round))
        Pen.NEON -> {
            drawPath(m.path, m.color.copy(alpha = 0.14f), style = Stroke(m.width * 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(m.path, m.color.copy(alpha = 0.32f), style = Stroke(m.width * 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(m.path, m.color, style = Stroke(m.width * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(m.path, lerp(m.color, Color.White, 0.8f), style = Stroke(m.width * 0.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Pen.RAINBOW -> {
            val b = m.path.getBounds()
            val brush = Brush.linearGradient(Rainbow, Offset(b.left, b.top), Offset(max(b.right, b.left + 1f), max(b.bottom, b.top + 1f)))
            drawPath(m.path, brush, style = Stroke(m.width * 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Pen.SPARKLE -> m.points.forEachIndexed { i, p ->
            val s = m.width * (0.55f + 0.5f * ((i * 7) % 5) / 4f)
            val c = lerp(m.color, Color.White, ((i * 3) % 4) / 5f)
            if (i % 2 == 0) drawPath(starPath(p.x, p.y, s * 1.5f), c) else drawCircle(c, s * 0.55f, p)
        }
        Pen.SAND -> rakePaths(m.points, m.width * 1.1f).forEach { path ->
            val groove = if (dark) Color.Black.copy(alpha = 0.55f) else m.color.copy(alpha = 0.75f)
            drawPath(path, groove, style = Stroke(m.width * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            withTransform({ translate(0f, m.width * 0.28f) }) {
                drawPath(path, Color.White.copy(alpha = if (dark) 0.25f else 0.55f), style = Stroke(m.width * 0.25f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        Pen.STAMP -> m.points.forEachIndexed { i, p ->
            val age = ((now - m.born - i * 0.02f) / 0.4f).coerceIn(0f, 1f)
            drawStamp(m.stamp, p, m.width * 1.5f * overshoot(age, 2f), m.color)
        }
        Pen.ERASER -> drawPath(m.path, Color.Black, style = Stroke(m.width * 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = BlendMode.Clear)
    }
}

/** Draws a mark once, or as 2, 4, 6 or 8 copies around the center for symmetry. */
private fun DrawScope.drawMark(m: Mark, now: Float, dark: Boolean) {
    val c = Offset(size.width / 2f, size.height / 2f)
    when {
        m.sym <= 1 -> drawOne(m, now, dark)
        m.sym == 2 -> {
            drawOne(m, now, dark)
            withTransform({ scale(-1f, 1f, c) }) { drawOne(m, now, dark) }
        }
        else -> for (k in 0 until m.sym) rotate(360f * k / m.sym, c) { drawOne(m, now, dark) }
    }
}

// ---- Saving and sharing --------------------------------------------------------------------

private fun render(marks: List<Mark>, paper: Paper, dark: Boolean, w: Int, h: Int, density: Density): android.graphics.Bitmap {
    val size = Size(w.toFloat(), h.toFloat())
    val ink = ImageBitmap(w, h)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, GCanvas(ink), size) { marks.forEach { drawMark(it, 1e6f, dark) } }
    val out = ImageBitmap(w, h)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, GCanvas(out), size) { drawPaper(paper, dark); drawImage(ink) }
    return out.asAndroidBitmap()
}

private fun saveToPhotos(context: Context, bmp: android.graphics.Bitmap): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
    return runCatching {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "lately-doodle-${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Lately")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        context.contentResolver.openOutputStream(uri)?.use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        context.contentResolver.update(uri, values, null, null)
        true
    }.getOrDefault(false)
}

private fun share(context: Context, bmp: android.graphics.Bitmap) {
    runCatching {
        val dir = File(context.cacheDir, "doodles").apply { mkdirs() }
        val file = File(dir, "lately-doodle.png")
        file.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "Share your doodle").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

// ---- The pad -------------------------------------------------------------------------------

/**
 * A calm place to doodle. Eight brushes (pen, marker, neon, rainbow, sparkle, sand rake, stamps,
 * eraser), mirror and mandala symmetry, five papers, the ten mood colors, and a note for every
 * stroke, so drawing sounds like playing a quiet instrument. A daily prompt gives you something
 * to draw. Save to Photos or share. Ten marks earn the day's Dew.
 */
@Composable
fun DoodlePad(game: GameEngine) {
    val palette = Lately.palette
    val density = LocalDensity.current
    val context = LocalContext.current
    val clock = rememberFlowClock(running = true)
    val tick = rememberTick()
    val sfx = rememberSfx()
    val particles = remember { Particles() }

    val marks = remember { mutableStateListOf<Mark>() }
    val undone = remember { mutableStateListOf<Mark>() }
    var live by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var pen by remember { mutableStateOf(Pen.PEN) }
    var stamp by remember { mutableStateOf(Stamp.BLOSSOM) }
    var paper by remember { mutableStateOf(Paper.PAPER) }
    var sym by remember { mutableIntStateOf(1) }
    var sizeIndex by remember { mutableIntStateOf(1) }
    var color by remember { mutableStateOf(MoodSwatches[0]) }
    var wheel by remember { mutableStateOf(false) }
    var promptIndex by remember { mutableIntStateOf(java.time.LocalDate.now().toEpochDay().toInt()) }
    var width by remember { mutableFloatStateOf(1f) }
    var height by remember { mutableFloatStateOf(1f) }
    var fx by remember { mutableIntStateOf(0) }
    var animating by remember { mutableStateOf(false) }
    var reward by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }
    var lastNote by remember { mutableFloatStateOf(0f) }
    var lastNotePos by remember { mutableStateOf(Offset.Zero) }

    val brushPx = with(density) { listOf(3.dp, 6.dp, 11.dp, 20.dp)[sizeIndex].toPx() }
    val dark = palette.isDark || paper == Paper.NIGHT
    val prompt = Prompts[Math.floorMod(promptIndex, Prompts.size)]

    // Effects only animate for a moment after a stamp or a burst, so a still page costs nothing.
    LaunchedEffect(fx) { if (fx > 0) { animating = true; delay(1400); animating = false } }
    LaunchedEffect(marks.size >= 10) {
        if (marks.size >= 10 && game.completeActivity("game_zen", 6)) {
            reward = true
            particles.burst(width / 2f, height * 0.3f, clock.value, listOf(Color(0xFFFFE27A), Color.White) + MoodSwatches, count = 40, speed = 720f, size = 11f)
            fx++
            sfx(Sfx.WIN, 1f, 0.9f); delay(450); sfx(Sfx.COIN, 1f, 1f)
            delay(2800)
            reward = false
        }
    }
    LaunchedEffect(toast) { if (toast != null) { delay(2200); toast = null } }

    fun note(p: Offset) {
        val now = clock.value
        if (now - lastNote < 0.11f || hypot(p.x - lastNotePos.x, p.y - lastNotePos.y) < 34f) return
        lastNote = now; lastNotePos = p
        val rate = if (pen == Pen.SAND || pen == Pen.ERASER) 0.9f + 0.25f * (p.x / width) else Scale[(p.x / width * Scale.size).toInt().coerceIn(0, Scale.size - 1)]
        sfx(if (pen == Pen.SAND || pen == Pen.ERASER) Sfx.RAKE else Sfx.NOTE, rate, if (pen == Pen.SAND || pen == Pen.ERASER) 0.45f else 0.55f)
    }

    fun commit(points: List<Offset>) {
        if (points.isEmpty()) return
        // Stamps are placed along the path at a spacing that fits their size.
        val pts = if (pen == Pen.STAMP) {
            val out = ArrayList<Offset>(); var last: Offset? = null
            points.forEach { p -> if (last == null || hypot(p.x - last!!.x, p.y - last!!.y) >= brushPx * 2.2f) { out += p; last = p } }
            out
        } else if (pen == Pen.SPARKLE) {
            val out = ArrayList<Offset>(); var last: Offset? = null
            points.forEach { p -> if (last == null || hypot(p.x - last!!.x, p.y - last!!.y) >= brushPx * 1.3f) { out += p; last = p } }
            out
        } else points
        marks += Mark(pen, color, brushPx, sym, pts, stamp, clock.value)
        undone.clear()
        if (pen == Pen.STAMP || pen == Pen.SPARKLE) {
            particles.burst(pts.first().x, pts.first().y, clock.value, listOf(color, Color.White, lerp(color, Color.White, 0.5f)), count = 8, speed = 260f, size = 6f)
            fx++
            sfx(Sfx.PLANT, 0.9f + 0.4f * (pts.first().x / width), 0.9f)
        }
        tick()
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // The daily prompt: a nudge to draw something that helps.
        Row(
            Modifier.fillMaxWidth().background(palette.surface, RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(prompt, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            ChoicePill("Another", false, { promptIndex++; sfx(Sfx.FLIP, 1f, 0.7f) })
        }

        Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(24.dp))) {
            Canvas(Modifier.fillMaxSize()) { drawPaper(paper, dark) }
            Canvas(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f); height = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(pen, sym, color, brushPx, stamp) {
                        detectTapGestures { p -> commit(listOf(p)); note(p) }
                    }
                    .pointerInput(pen, sym, color, brushPx, stamp) {
                        detectDragGestures(
                            onDragStart = { live = listOf(it); note(it) },
                            onDragEnd = { commit(live); live = emptyList() },
                            onDragCancel = { live = emptyList() }
                        ) { change, _ ->
                            val last = live.lastOrNull()
                            if (last == null || hypot(change.position.x - last.x, change.position.y - last.y) >= 3f) {
                                live = live + change.position
                                note(change.position)
                            }
                        }
                    }
            ) {
                val now = if (animating) clock.value else 1e6f
                marks.forEach { drawMark(it, now, dark) }
                if (live.isNotEmpty()) drawMark(Mark(pen, color, brushPx, sym, live, stamp, now), now, dark)
                drawParticles(particles, if (animating) clock.value else 1e6f, gravity = 700f)
            }
            if (marks.isEmpty() && live.isEmpty()) Text(
                "Draw anywhere",
                style = MaterialTheme.typography.titleMedium,
                color = (if (dark) Color.White else Color.Black).copy(alpha = 0.35f),
                modifier = Modifier.align(Alignment.Center)
            )
            if (sym > 1) Box(Modifier.align(Alignment.TopStart).padding(10.dp).background(Color.Black.copy(alpha = 0.35f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(if (sym == 2) "Mirror" else "$sym-way", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            Box(Modifier.align(Alignment.TopEnd).padding(10.dp).background(Color.Black.copy(alpha = 0.35f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("${min(marks.size, 10)} / 10", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            if (reward) Box(Modifier.align(Alignment.TopCenter).padding(top = 40.dp).background(palette.surface.copy(alpha = 0.95f), RoundedCornerShape(24.dp)).padding(18.dp)) {
                RewardPop(6, "Lovely doodling.")
            }
            toast?.let { msg ->
                Box(Modifier.align(Alignment.BottomCenter).padding(12.dp).background(palette.surface.copy(alpha = 0.95f), CircleShape).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(msg, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Tools. Each row scrolls sideways, so everything fits on a small phone.
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pen.entries.forEach { ChoicePill(it.label, pen == it, { pen = it; sfx(Sfx.POP, 1.1f, 0.6f) }) }
        }
        if (pen == Pen.STAMP) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stamp.entries.forEach { ChoicePill(it.label, stamp == it, { stamp = it; sfx(Sfx.POP, 1.2f, 0.6f) }) }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            (listOf(Color.White, Color(0xFF2A2230)) + MoodSwatches).forEach { c ->
                ColorDot(c, color == c, "Color", { color = c; sfx(Sfx.POP, 1.3f, 0.6f) })
            }
            ColorDot(Color(0xFF8A8494), false, "Any color on the wheel", { wheel = true })
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("Thin", "Medium", "Thick", "Huge").forEachIndexed { i, l -> ChoicePill(l, sizeIndex == i, { sizeIndex = i }) }
            listOf(1 to "No symmetry", 2 to "Mirror", 4 to "4-way", 6 to "6-way", 8 to "Mandala").forEach { (n, l) ->
                ChoicePill(l, sym == n, { sym = n; sfx(Sfx.POP, 0.9f, 0.6f) }, color = palette.ink, onColor = palette.bg)
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Paper.entries.forEach { p ->
                ChoicePill(p.label, paper == p, { paper = p; sfx(Sfx.FLIP, 1f, 0.6f) }, color = palette.ink, onColor = palette.bg)
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoicePill("Undo", false, { if (marks.isNotEmpty()) { undone += marks.removeAt(marks.lastIndex); sfx(Sfx.FLIP, 0.8f, 0.7f) } })
            ChoicePill("Redo", false, { if (undone.isNotEmpty()) { marks += undone.removeAt(undone.lastIndex); sfx(Sfx.FLIP, 1.2f, 0.7f) } })
            ChoicePill("Clear", false, { if (marks.isNotEmpty()) { undone.clear(); marks.clear(); sfx(Sfx.MISS, 1f, 0.5f) } })
            ChoicePill("Save", false, {
                if (marks.isEmpty()) toast = "Draw something first"
                else {
                    val bmp = render(marks.toList(), paper, dark, width.toInt(), height.toInt(), density)
                    if (saveToPhotos(context, bmp)) { toast = "Saved to Photos"; sfx(Sfx.MATCH, 1f, 0.9f) } else share(context, bmp)
                }
            }, color = palette.accent, onColor = palette.onAccent)
            ChoicePill("Share", false, {
                if (marks.isEmpty()) toast = "Draw something first"
                else share(context, render(marks.toList(), paper, dark, width.toInt(), height.toInt(), density))
            }, color = palette.accent, onColor = palette.onAccent)
        }
    }
    if (wheel) WheelDialog(start = "#FF8FBF", taken = emptyList(), title = "Pick a color", onDismiss = { wheel = false }, onUse = { color = parseHexColor(it); wheel = false })
}

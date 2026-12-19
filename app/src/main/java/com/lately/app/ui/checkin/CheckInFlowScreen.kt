package com.lately.app.ui.checkin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.Insights
import com.lately.app.domain.model.PetalData
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.FieldShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ScoreLabels = listOf("Hardly any", "A little", "Some", "A lot", "All in")

@Composable
fun CheckInFlowScreen(
    viewModel: CheckInViewModel,
    onClose: () -> Unit
) {
    val palette = Lately.palette
    val state by viewModel.state.collectAsState()
    val motion = rememberMotionEnabled()

    BackHandler { if (!viewModel.back()) onClose() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // An empty tap handler stops touches from reaching the tab bar underneath.
            .pointerInput(Unit) { detectTapGestures { } }
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Top bar: close + progress
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlyphButton("close", "Close check-in", onClose, size = 44.dp)
            if (!state.isDone && state.areas.isNotEmpty()) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(state.noteStep + 1) { index ->
                        val color by animateColorAsState(
                            if (index <= state.step) palette.accent else palette.line,
                            tween(Motion.Standard), label = "progress"
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .height(6.dp)
                                .background(color, androidx.compose.foundation.shape.RoundedCornerShape(50))
                        )
                    }
                }
            }
        }

        if (state.loaded && state.areas.isEmpty()) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nothing to check in on yet.", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Add a part of life in You first.",
                    style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
                )
            }
            return@Column
        }

        // Live flower: fills in as you score. Grows and sparkles when saved.
        val flowerSize by animateDpAsState(
            targetValue = if (state.isDone) 280.dp else 150.dp,
            animationSpec = if (motion) Motion.soft() else tween(0),
            label = "flowerSize"
        )
        val currentArea = state.areas.getOrNull(state.step)
        val petals = state.areas.map { PetalData(it, state.scores[it.id] ?: 0) }
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(if (state.isDone) 300.dp else 160.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.loaded) {
                Box(Modifier.size(flowerSize), contentAlignment = Alignment.Center) {
                    LatelyFlower(
                        petals = petals,
                        faceAverage = Insights.overall(state.scores.values),
                        modifier = Modifier.size(flowerSize),
                        bloomKey = state.isDone,
                        selectedAreaId = currentArea?.id
                    )
                    if (state.isDone) SparkleBurst(Modifier.size(flowerSize * 1.25f))
                }
            }
        }

        Box(Modifier.weight(1f)) {
            if (state.loaded) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        val forward = targetState > initialState
                        val dx = if (forward) 1 else -1
                        (fadeIn(tween(Motion.Nav)) + slideInHorizontally(tween(Motion.Nav, easing = FastOutSlowInEasing)) { it / 8 * dx }) togetherWith
                            (fadeOut(tween(Motion.Quick)) + slideOutHorizontally(tween(Motion.Nav, easing = FastOutSlowInEasing)) { -it / 8 * dx })
                    },
                    label = "checkInStep"
                ) { step ->
                    when {
                        step < state.noteStep -> {
                            val area = state.areas[step]
                            AreaStep(
                                area = area,
                                score = state.scores[area.id],
                                canGoBack = step > 0,
                                onScore = { viewModel.setScore(area.id, it) },
                                onNext = viewModel::next,
                                onSkip = viewModel::next,
                                onBack = { viewModel.back() }
                            )
                        }
                        step == state.noteStep -> NoteStep(
                            note = state.note,
                            saving = state.saving,
                            canGoBack = step > 0,
                            onNote = viewModel::setNote,
                            onSave = viewModel::save,
                            onBack = { viewModel.back() }
                        )
                        else -> DoneStep(onDone = onClose)
                    }
                }
            }
        }
    }
}

@Composable
private fun AreaStep(
    area: LifeAreaEntity,
    score: Int?,
    canGoBack: Boolean,
    onScore: (Int) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val palette = Lately.palette
    val color = parseHexColor(area.hexColor)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        GlyphBlob(area.iconKey, color, 72.dp, seed = area.name.length + 2, alive = true)
        Spacer(Modifier.height(16.dp))
        Text(area.name, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "How much time and energy did it get lately?",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (level in 1..5) {
                ScoreBlob(level, selected = score == level, color = color, modifier = Modifier.weight(1f)) {
                    onScore(level)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = score?.let { ScoreLabels[it - 1] } ?: "Pick what feels true",
            style = MaterialTheme.typography.titleMedium,
            color = if (score != null) palette.ink else palette.inkSoft
        )
        Spacer(Modifier.weight(1.4f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (canGoBack) GlyphButton("back", "Previous area", onBack, size = 56.dp)
            LatelyButton("Skip", onSkip, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
            LatelyButton("Next", onNext, enabled = score != null, modifier = Modifier.weight(1.4f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ScoreBlob(
    level: Int,
    selected: Boolean,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val fill by animateColorAsState(if (selected) color else palette.surface, tween(Motion.Quick), label = "scoreFill")
    val scale by animateFloatAsState(if (selected) 1.12f else 1f, Motion.tactile(), label = "scoreScale")
    val text by animateColorAsState(if (selected) com.lately.app.ui.theme.FaceInk else palette.ink, tween(Motion.Quick), label = "scoreText")
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .semantics { this.selected = selected; contentDescription = "$level of 5, ${ScoreLabels[level - 1]}" }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .background(fill, BlobShape(seed = level * 3))
            .border(1.5.dp, if (selected) color else palette.line, BlobShape(seed = level * 3)),
        contentAlignment = Alignment.Center
    ) {
        Text("$level", style = MaterialTheme.typography.headlineSmall, color = text)
    }
}

@Composable
private fun NoteStep(
    note: String,
    saving: Boolean,
    canGoBack: Boolean,
    onNote: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val palette = Lately.palette
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(16.dp))
        Text("Anything to remember?", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Optional. Stays on this phone.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )
        Spacer(Modifier.height(20.dp))
        BasicTextField(
            value = note,
            onValueChange = onNote,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
            cursorBrush = SolidColor(palette.accent),
            modifier = Modifier.fillMaxWidth().heightIn(min = 130.dp, max = 220.dp),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, FieldShape)
                        .border(1.dp, palette.line, FieldShape)
                        .padding(18.dp)
                ) {
                    if (note.isEmpty()) {
                        Text("A thought, a win, a rough patch...", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                    }
                    inner()
                }
            }
        )
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (canGoBack) GlyphButton("back", "Previous", onBack, size = 56.dp)
            LatelyButton(
                text = if (saving) "Saving" else "Save check-in",
                onClick = onSave,
                enabled = !saving,
                glyph = "check",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DoneStep(onDone: () -> Unit) {
    val palette = Lately.palette
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Text("Saved.", style = MaterialTheme.typography.displayLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Thanks for checking in with yourself.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        LatelyButton("Done", onDone, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

/** A handful of four-point stars drift outward and fade. Plays once. */
@Composable
private fun SparkleBurst(modifier: Modifier = Modifier) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (motion) progress.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
    }
    if (!motion) return
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val r = size.minDimension / 2f
        for (i in 0 until 6) {
            val angle = (PI / 3 * i + PI / 12).toDouble()
            val dist = r * (0.72f + 0.3f * p)
            val c = Offset(center.x + dist * cos(angle).toFloat(), center.y + dist * sin(angle).toFloat())
            val star = r * 0.075f * (1f - 0.4f * p) * (if (i % 2 == 0) 1f else 0.7f)
            val path = Path().apply {
                moveTo(c.x, c.y - star)
                quadraticBezierTo(c.x, c.y, c.x + star, c.y)
                quadraticBezierTo(c.x, c.y, c.x, c.y + star)
                quadraticBezierTo(c.x, c.y, c.x - star, c.y)
                quadraticBezierTo(c.x, c.y, c.x, c.y - star)
                close()
            }
            drawPath(path, palette.accent.copy(alpha = (1f - p).coerceIn(0f, 1f)))
        }
    }
}

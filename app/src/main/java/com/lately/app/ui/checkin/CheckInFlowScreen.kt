package com.lately.app.ui.checkin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import com.lately.app.ui.theme.rememberTick
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Insights
import com.lately.app.domain.Mood
import com.lately.app.domain.Milestones
import com.lately.app.domain.MoodContext
import com.lately.app.domain.Strength
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.MoodBlob
import com.lately.app.ui.components.SegmentedPills
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.AreaTone
import com.lately.app.ui.theme.LocalFlowerLook
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.FieldShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.tone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ScoreLabels = listOf("Hardly any", "A little", "Some", "A lot", "All in")

@Composable
fun CheckInFlowScreen(
    viewModel: CheckInViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit
) {
    val palette = Lately.palette
    val state by viewModel.state.collectAsState()
    val motion = rememberMotionEnabled()

    BackHandler { if (!viewModel.back()) onClose() }
    LaunchedEffect(state.isDone) { if (state.isDone) onSaved() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // An empty tap handler stops touches from reaching the page underneath.
            .pointerInput(Unit) { detectTapGestures { } }
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            GlyphButton("close", "Close check-in", onClose)
            if (!state.isDone) {
                val steps = state.noteStep + 1
                val progress by animateFloatAsState(
                    (state.step + 1f) / steps, if (motion) Motion.soft() else snap(), label = "progress"
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(12.dp)
                        .background(palette.surfaceHigh, RoundedCornerShape(50))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                            .fillMaxHeight()
                            .background(palette.accent, RoundedCornerShape(50))
                    )
                }
            }
        }

        Box(Modifier.weight(1f)) {
            if (state.loaded) {
                AnimatedContent(
                    targetState = state.step,
                    transitionSpec = {
                        val dx = if (targetState > initialState) 1 else -1
                        (fadeIn(Motion.enter()) + slideInHorizontally(Motion.glide()) { it / 6 * dx }) togetherWith
                            (fadeOut(Motion.exit()) + slideOutHorizontally(Motion.glide()) { -it / 6 * dx })
                    },
                    label = "checkInStep"
                ) { step ->
                    when {
                        step == 0 -> MoodStep(
                            state = state,
                            onMood = viewModel::pickMood,
                            onStrength = viewModel::setStrength,
                            onContext = viewModel::toggleContext,
                            onContinue = viewModel::next,
                            onSaveNow = viewModel::save
                        )

                        step < state.noteStep -> {
                            val area = state.areas[step - 1]
                            AreaStep(
                                area = area,
                                index = step - 1,
                                total = state.areas.size,
                                score = state.scores[area.id],
                                onScore = { viewModel.setScore(area.id, it) },
                                onNext = viewModel::next,
                                onSkip = viewModel::next,
                                onBack = { viewModel.back() }
                            )
                        }

                        step == state.noteStep -> NoteStep(
                            areas = state.areas,
                            scores = state.scores,
                            mood = state.mood,
                            note = state.note,
                            saving = state.saving,
                            onNote = viewModel::setNote,
                            onSave = viewModel::save,
                            onBack = { viewModel.back() }
                        )

                        else -> DoneStep(
                            petals = state.areas.map { PetalData(it, state.scores[it.id] ?: 0) },
                            expression = state.mood?.expression ?: FaceExpression.fromAverage(Insights.overall(state.scores.values)),
                            total = if (state.isNewDay) state.total else 0,
                            onDone = onClose
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoodStep(
    state: CheckInState,
    onMood: (Mood) -> Unit,
    onStrength: (Int) -> Unit,
    onContext: (MoodContext) -> Unit,
    onContinue: () -> Unit,
    onSaveNow: () -> Unit
) {
    val palette = Lately.palette
    val tick = rememberTick()
    val flow = com.lately.app.ui.theme.rememberFlowClock()
    // Holding a mood pops it up like a sticker.
    var popped by remember { mutableStateOf<Mood?>(null) }
    LaunchedEffect(popped) {
        if (popped != null) {
            delay(700)
            popped = null
        }
    }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            // Blossom wears whatever you pick.
            LatelyFlower(
                petals = state.areas.map { PetalData(it, state.scores[it.id] ?: 0) },
                expression = state.mood?.expression ?: FaceExpression.Neutral,
                modifier = Modifier.size(132.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "How are you arriving today?",
                style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Pick what feels closest. It does not have to be perfect.",
                style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Mood.entries.forEach { mood ->
                    val selected = state.mood == mood
                    val pop by animateFloatAsState(if (popped == mood) 1.4f else 1f, Motion.jelly(), label = "stickerPop")
                    Column(
                        Modifier
                            .width(74.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.7f))
                            .semantics { this.selected = selected; contentDescription = mood.label }
                            .bouncy(
                                role = Role.RadioButton, pressScale = 0.92f,
                                onLongClick = { tick(); popped = mood; if (!selected) onMood(mood) }
                            ) { onMood(mood) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.graphicsLayer { scaleX = pop; scaleY = pop }) { MoodBlob(mood, 62.dp, selected, flow) }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            mood.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) palette.ink else palette.inkSoft,
                            maxLines = 1
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = state.mood != null,
                enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
                exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
            ) {
                Column(Modifier.fillMaxWidth().padding(top = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("How strong?", style = MaterialTheme.typography.titleMedium)
                    SegmentedPills(
                        options = Strength.entries.map { it.label },
                        selected = Strength.fromLevel(state.strength).ordinal,
                        onSelect = { onStrength(Strength.entries[it].level) }
                    )
                    Text("What is it about? (optional)", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MoodContext.entries.forEach { c ->
                            ChoicePill(c.label, selected = c in state.contexts, onClick = { onContext(c) })
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.mood != null) {
                LatelyButton("Save now", onSaveNow, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
            }
            LatelyButton(
                if (state.mood == null) "Skip" else "Add more",
                onContinue,
                style = if (state.mood == null) ButtonStyle.Soft else ButtonStyle.Primary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AreaStep(
    area: LifeAreaEntity,
    index: Int,
    total: Int,
    score: Int?,
    onScore: (Int) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    val palette = Lately.palette
    val tone = areaTone(area.hexColor)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlyphBlob(area.iconKey, tone.fill, 44.dp, seed = area.name.length + 2, alive = true)
            Text("${index + 1} of $total", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
        }
        Spacer(Modifier.height(10.dp))
        Text(area.name, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(
            "How much of you did it get lately?",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center
        )

        Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            PetalFillPicker(
                score = score,
                tone = tone,
                label = "How much time ${area.name} got",
                valueText = score?.let { ScoreLabels[it - 1] } ?: "Not set",
                onScore = onScore,
                modifier = Modifier.fillMaxHeight().width(170.dp)
            )
        }

        AnimatedContent(
            targetState = score,
            transitionSpec = { (fadeIn(Motion.enter()) + scaleIn(Motion.soft(), initialScale = 0.9f)) togetherWith fadeOut(Motion.exit()) },
            label = "scoreLabel"
        ) { s ->
            Text(
                text = s?.let { ScoreLabels[it - 1] } ?: "Drag the petal to fill it",
                style = if (s != null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.bodyLarge,
                color = if (s != null) palette.ink else palette.inkSoft
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (level in 1..5) {
                StepPill(level, selected = score == level, tone = tone, modifier = Modifier.weight(1f)) { onScore(level) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlyphButton("back", "Previous", onBack)
            LatelyButton("Skip", onSkip, style = ButtonStyle.Soft, modifier = Modifier.weight(1f))
            LatelyButton("Next", onNext, enabled = score != null, modifier = Modifier.weight(1.4f))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StepPill(
    level: Int,
    selected: Boolean,
    tone: AreaTone,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val fill by animateColorAsState(if (selected) tone.fill else palette.surface, Motion.color(), label = "stepFill")
    val text by animateColorAsState(if (selected) FaceInk else palette.ink, Motion.color(), label = "stepText")
    Box(
        modifier = modifier
            .height(52.dp)
            .semantics { this.selected = selected; contentDescription = "$level of 5, ${ScoreLabels[level - 1]}" }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .background(fill, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("$level", style = MaterialTheme.typography.headlineSmall, color = text)
    }
}

@Composable
private fun NoteStep(
    areas: List<LifeAreaEntity>,
    scores: Map<String, Int>,
    mood: Mood?,
    note: String,
    saving: Boolean,
    onNote: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val palette = Lately.palette
    val prefs = com.lately.app.data.LocalAppPrefs.current
    var shuffle by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    val question = com.lately.app.domain.CheckInQuestions.pick(prefs, java.time.LocalDate.now(), mood, shuffle)
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LatelyFlower(
                petals = areas.map { PetalData(it, scores[it.id] ?: 0) },
                expression = mood?.expression ?: FaceExpression.fromAverage(Insights.overall(scores.values)),
                modifier = Modifier.size(140.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        AnimatedContent(
            targetState = question.text,
            transitionSpec = { (fadeIn(Motion.enter()) + scaleIn(Motion.soft(), initialScale = 0.95f)) togetherWith fadeOut(Motion.exit()) },
            label = "question"
        ) { q -> Text(q, style = MaterialTheme.typography.headlineMedium) }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Optional. Stays on this phone.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, modifier = Modifier.weight(1f))
            Text(
                "Ask me another",
                style = MaterialTheme.typography.labelLarge, color = palette.accent,
                modifier = Modifier.bouncy(pressScale = 0.94f) { shuffle++ }.padding(vertical = 10.dp, horizontal = 4.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        BasicTextField(
            value = note,
            onValueChange = onNote,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
            cursorBrush = SolidColor(palette.accent),
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 200.dp),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(palette.surface, FieldShape)
                        .padding(18.dp)
                ) {
                    if (note.isEmpty()) {
                        Text(question.hint, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                    }
                    inner()
                }
            }
        )
        Text(
            "${note.length} / ${CheckInViewModel.MAX_NOTE}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkSoft,
            modifier = Modifier.align(Alignment.End).padding(top = 6.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlyphButton("back", "Previous", onBack)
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
private fun DoneStep(
    petals: List<PetalData>,
    expression: FaceExpression,
    total: Int,
    onDone: () -> Unit
) {
    val palette = Lately.palette
    val bloomKey = remember { "done-${System.nanoTime()}" }
    val milestone = remember(total) { Milestones.justReached(total) }
    // The hundredth check-in is a small surprise: Blossom puts on a crown.
    val look = LocalFlowerLook.current.let { if (total == Milestones.CROWN_AT) it.copy(accessory = Accessory.CROWN) else it }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(0.6f))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Confetti(petals.map { palette.tone(it.color) }, Modifier.size(340.dp))
            LatelyFlower(
                petals = petals,
                expression = expression,
                bloomKey = bloomKey,
                celebrateKey = Unit,
                hopOnAppear = true,
                look = look,
                modifier = Modifier.size(260.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        val headline = remember { listOf("Nailed it!", "Saved!", "Look at you!", "Done and dusted!", "Blossom approves!").random() }
        val thanks = remember { listOf("Thanks for checking in with yourself.", "That was a small act of care.", "Your future self says thanks.", "One more day, noticed.").random() }
        Text(headline, style = MaterialTheme.typography.displayLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            milestone ?: thanks,
            style = MaterialTheme.typography.bodyLarge, color = if (milestone != null) palette.ink else palette.inkSoft, textAlign = TextAlign.Center
        )
        Spacer(Modifier.weight(1f))
        LatelyButton("Done", onDone, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * Petal-colored confetti: flat bits burst out on arcs, slow down (slow out), tumble and
 * fall under gravity, then fade. Plays once.
 */
@Composable
fun Confetti(tones: List<AreaTone>, modifier: Modifier = Modifier) {
    val motion = rememberMotionEnabled()
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (motion) progress.animateTo(1f, Motion.enter(1700, delay = 380))
    }
    if (!motion || tones.isEmpty()) return
    val pieces = remember(tones.size) {
        List(22) { i ->
            val angle = (2 * PI * i / 22 + (i % 3) * 0.2).toFloat()
            Triple(angle, 0.55f + (i * 37 % 45) / 100f, i)
        }
    }
    Canvas(modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val r = size.minDimension / 2f
        pieces.forEach { (angle, speed, i) ->
            val tone = tones[i % tones.size]
            val dist = r * speed * p
            val x = center.x + cos(angle) * dist
            val y = center.y + sin(angle) * dist + r * 0.5f * p * p // gravity
            val alpha = (1f - p).coerceIn(0f, 1f)
            val s = r * 0.05f * (1f - 0.3f * p)
            val spin = p * 6f + i
            val piece = Path().apply {
                moveTo(x + cos(spin) * s, y + sin(spin) * s)
                quadraticBezierTo(x, y, x - cos(spin) * s, y - sin(spin) * s)
                quadraticBezierTo(x + sin(spin) * s * 0.6f, y - cos(spin) * s * 0.6f, x + cos(spin) * s, y + sin(spin) * s)
            }
            if (i % 2 == 0) {
                drawPath(piece, tone.fill.copy(alpha = alpha))
            } else {
                drawCircle(tone.light.copy(alpha = alpha), s * 0.6f, Offset(x, y))
            }
        }
    }
}

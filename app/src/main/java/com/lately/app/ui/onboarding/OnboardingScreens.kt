package com.lately.app.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.Mood
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.components.AddAreaForm
import com.lately.app.ui.components.AreaChip
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.reveal
import com.lately.app.ui.profile.LookEditor
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LatelyTheme
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.withLook
import com.lately.app.ui.theme.areaTone

private const val STEP_INTRO = 0
private const val STEP_NAME = 1
private const val STEP_AREAS = 2
private const val STEP_LOOK = 3
private const val STEP_REMINDER = 4
private const val STEP_PRIVACY = 5
private const val STEPS = 6

private val DefaultPicks = listOf("work", "health", "relationships", "learning", "rest")

private val IdsSaver = listSaver<List<String>, String>(save = { it }, restore = { it })

private val CustomAreasSaver = listSaver<List<AreaDraft>, List<String>>(
    save = { list -> list.map { listOf(it.id, it.name, it.iconKey, it.hexColor) } },
    restore = { saved -> saved.map { AreaDraft(it[0], it[1], it[2], it[3]) } }
)

private val LookSaver = listSaver<FlowerLook, String>(
    save = { listOf(it.kind.name, it.shape.name, it.face.name, it.accessory.name, it.color.name, it.fill.name) },
    restore = { FlowerLook.parse(it[0], it[1], it[2], it[3], it[4], it[5]) }
)

/**
 * Welcome, name, areas, look, reminder, and a short privacy note. Everything chosen here can be
 * changed later in You. The theme and Blossom's look apply live while choosing.
 */
@Composable
fun OnboardingFlow(
    initialTheme: String,
    onComplete: (UserEntity, List<AreaDraft>) -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(STEP_INTRO) }
    var name by rememberSaveable { mutableStateOf("") }
    var nameAttempted by rememberSaveable { mutableStateOf(false) }
    var pickedIds by rememberSaveable(stateSaver = IdsSaver) { mutableStateOf(DefaultPicks) }
    var customAreas by rememberSaveable(stateSaver = CustomAreasSaver) { mutableStateOf(emptyList<AreaDraft>()) }
    var theme by rememberSaveable { mutableStateOf(initialTheme) }
    var look by rememberSaveable(stateSaver = LookSaver) { mutableStateOf(FlowerLook.Default) }
    var accent by rememberSaveable { mutableStateOf("AUTO") }
    var reminder by rememberSaveable { mutableStateOf("NONE") }

    BackHandler(enabled = step > STEP_INTRO) { step -= 1 }

    // The chosen theme and look apply to this flow right away, so choices are never abstract.
    LatelyTheme(themeMode = theme, accent = accent, look = look) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (step > STEP_INTRO) {
                    GlyphButton("back", "Back", { step -= 1 })
                    StepDots(step)
                }
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val dx = if (targetState > initialState) 1 else -1
                    (fadeIn(Motion.enter()) + slideInHorizontally(Motion.glide()) { it / 6 * dx }) togetherWith
                        (fadeOut(Motion.exit()) + slideOutHorizontally(Motion.glide()) { -it / 6 * dx })
                },
                label = "onboardingStep"
            ) { current ->
                when (current) {
                    STEP_INTRO -> IntroStep(onStart = { step = STEP_NAME })

                    STEP_NAME -> NameStep(
                        name = name,
                        error = if (name.isNotEmpty() || nameAttempted) NameValidator.validate(name) else null,
                        onName = { name = it },
                        onContinue = {
                            nameAttempted = true
                            if (NameValidator.validate(name) == null) step = STEP_AREAS
                        }
                    )

                    STEP_AREAS -> {
                        val all = AreaPresets.suggestions + customAreas
                        val chosen = all.filter { it.id in pickedIds || customAreas.any { c -> c.id == it.id } }
                        AreasStep(
                            suggestions = AreaPresets.suggestions,
                            customAreas = customAreas,
                            pickedIds = pickedIds,
                            chosen = chosen,
                            onToggleSuggestion = { id ->
                                pickedIds = if (id in pickedIds) pickedIds - id else pickedIds + id
                            },
                            onAddCustom = { customAreas = customAreas + it },
                            onRemoveCustom = { id -> customAreas = customAreas.filterNot { it.id == id } },
                            onContinue = { step = STEP_LOOK }
                        )
                    }

                    STEP_LOOK -> LookStep(
                        theme = theme, accent = accent, look = look,
                        onTheme = { theme = it }, onAccent = { accent = it }, onLook = { look = it },
                        onContinue = { step = STEP_REMINDER }
                    )

                    STEP_REMINDER -> ReminderStep(
                        selected = reminder,
                        onSelect = { reminder = it },
                        onContinue = { step = STEP_PRIVACY }
                    )

                    else -> PrivacyStep(
                        onFinish = {
                            val all = AreaPresets.suggestions + customAreas
                            val chosen = all.filter { it.id in pickedIds || customAreas.any { c -> c.id == it.id } }
                            onComplete(
                                UserEntity(
                                    name = NameValidator.normalize(name),
                                    isOnboarded = true,
                                    reminderPeriod = reminder,
                                    themeMode = theme,
                                    accent = accent
                                ).withLook(look),
                                chosen
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StepDots(step: Int) {
    val palette = Lately.palette
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        for (i in 1 until STEPS) {
            val active = i == step
            val width by animateDpAsState(if (active) 24.dp else 8.dp, Motion.soft(), label = "dotWidth")
            val color by animateColorAsState(
                if (i <= step) palette.accent else palette.surfaceHigh, Motion.color(), label = "dotColor"
            )
            Box(Modifier.size(width = width, height = 8.dp).background(color, RoundedCornerShape(50)))
        }
    }
}

@Composable
private fun IntroStep(onStart: () -> Unit) {
    val palette = Lately.palette
    val demo = remember {
        val scores = listOf(3, 5, 2, 4, 1, 3, 4, 2)
        AreaPresets.suggestions.mapIndexed { i, d ->
            PetalData(LifeAreaEntity(d.id, d.name, d.iconKey, d.hexColor, i), scores[i])
        }
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        // A seed drops, bounces once, then Blossom blooms from it.
        val drop = remember { androidx.compose.animation.core.Animatable(0f) }
        var planted by remember { androidx.compose.runtime.mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(Unit) {
            drop.animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 220f))
            planted = true
        }
        Box(Modifier.fillMaxWidth(0.8f).aspectRatio(1f), contentAlignment = Alignment.Center) {
            if (!planted) {
                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                    val y = size.height * (0.08f + 0.42f * drop.value)
                    drawOval(
                        palette.accent,
                        androidx.compose.ui.geometry.Offset(size.width / 2f - 14.dp.toPx(), y - 20.dp.toPx()),
                        androidx.compose.ui.geometry.Size(28.dp.toPx(), 40.dp.toPx())
                    )
                }
            } else {
                LatelyFlower(
                    petals = demo,
                    expression = Mood.HAPPY.expression,
                    bloomKey = "intro",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Lately", style = MaterialTheme.typography.displayLarge, modifier = Modifier.reveal(1))
        Spacer(Modifier.height(8.dp))
        Text(
            "A little space for your big feelings. Check in, see where your time goes, and keep what matters.",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.reveal(2)
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Made by Abubakkar Khan, Areeb Khan and Abdul Wasay",
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 14.dp).reveal(3)
        )
        LatelyButton("Get started", onStart, modifier = Modifier.fillMaxWidth().reveal(3))
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun NameStep(
    name: String,
    error: String?,
    onName: (String) -> Unit,
    onContinue: () -> Unit
) {
    val palette = Lately.palette
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(24.dp))
        Text("What should we call you?", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(8.dp))
        Text("Just a name. No account, no email.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
        Spacer(Modifier.height(28.dp))
        LatelyTextField(
            value = name,
            onValueChange = onName,
            placeholder = "Your name",
            error = error,
            onImeAction = onContinue
        )
        Spacer(Modifier.weight(1f))
        LatelyButton("Continue", onContinue, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AreasStep(
    suggestions: List<AreaDraft>,
    customAreas: List<AreaDraft>,
    pickedIds: List<String>,
    chosen: List<AreaDraft>,
    onToggleSuggestion: (String) -> Unit,
    onAddCustom: (AreaDraft) -> Unit,
    onRemoveCustom: (String) -> Unit,
    onContinue: () -> Unit
) {
    val palette = Lately.palette
    var showForm by rememberSaveable { mutableStateOf(false) }
    val preview = chosen.mapIndexed { i, d ->
        PetalData(LifeAreaEntity(d.id, d.name, d.iconKey, d.hexColor, i), 3)
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Text("What gets your time?", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Pick a few, or add your own. You can change this anytime.",
                style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
            )
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LatelyFlower(
                    petals = preview,
                    expression = Mood.CALM.expression,
                    modifier = Modifier.size(150.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                suggestions.forEach { d ->
                    val tone = areaTone(d.hexColor)
                    AreaChip(d.name, d.iconKey, tone.fill, d.id in pickedIds, { onToggleSuggestion(d.id) })
                }
                customAreas.forEach { d ->
                    val tone = areaTone(d.hexColor)
                    AreaChip(d.name, d.iconKey, tone.fill, true, { onRemoveCustom(d.id) })
                }
                if (chosen.size < AreaPresets.MAX_AREAS) {
                    AreaChip("Add your own", "plus", palette.accent, showForm, { showForm = !showForm }, onColor = palette.onAccent)
                }
            }
            AnimatedVisibility(
                visible = showForm && chosen.size < AreaPresets.MAX_AREAS,
                enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
                exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    AddAreaForm(
                        usedColors = chosen.map { it.hexColor },
                        existingNames = chosen.map { it.name },
                        onAdd = onAddCustom
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(12.dp))
        LatelyButton(
            text = if (chosen.isEmpty()) "Pick at least one" else "Continue",
            onClick = onContinue,
            enabled = chosen.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun LookStep(
    theme: String,
    accent: String,
    look: FlowerLook,
    onTheme: (String) -> Unit,
    onAccent: (String) -> Unit,
    onLook: (FlowerLook) -> Unit,
    onContinue: () -> Unit
) {
    val palette = Lately.palette
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Text("Make it yours", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Pick a theme and dress up Blossom. It all stays free to change.",
                style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
            )
            Spacer(Modifier.height(16.dp))
            LookEditor(themeMode = theme, accent = accent, look = look, onTheme = onTheme, onAccent = onAccent, onLook = onLook)
        }
        Spacer(Modifier.height(12.dp))
        LatelyButton("Continue", onContinue, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderStep(
    selected: String,
    onSelect: (String) -> Unit,
    onContinue: () -> Unit
) {
    val palette = Lately.palette
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(24.dp))
        Text("A gentle nudge?", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "One reminder a day, if you want it. You can set an exact time later in You.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )
        Spacer(Modifier.height(24.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("No thanks" to "NONE", "Morning" to "MORNING", "Afternoon" to "AFTERNOON", "Evening" to "EVENING").forEach { (label, value) ->
                ChoicePill(label, selected == value, {
                    onSelect(value)
                    if (value != "NONE" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                })
            }
        }
        Spacer(Modifier.weight(1f))
        LatelyButton("Continue", onContinue, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PrivacyStep(onFinish: () -> Unit) {
    val palette = Lately.palette
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(24.dp))
            Text("Yours alone", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Lately is private by default.",
                style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
            )
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrivacyPoint("shield", "Stays on this phone", "No account, no cloud, no tracking. What you write is never sent anywhere.")
                PrivacyPoint("download", "Take it with you", "Export your data or delete it, any time, from You.")
                PrivacyPoint("info", "Not a medical tool", "Lately notices patterns in what you share. It never diagnoses or judges.")
            }
        }
        Spacer(Modifier.height(12.dp))
        LatelyButton("Plant my flower", onFinish, glyph = "check", modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PrivacyPoint(glyph: String, title: String, body: String) {
    val palette = Lately.palette
    LatelyCard {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
            GlyphIcon(glyph, palette.accent, size = 26.dp)
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
        }
    }
}

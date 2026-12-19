package com.lately.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.NameValidator
import com.lately.app.domain.model.AreaDraft
import com.lately.app.domain.model.PetalData
import com.lately.app.domain.model.parseHexColor
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.ui.components.AddAreaForm
import com.lately.app.ui.components.AreaChip
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion

private const val STEP_INTRO = 0
private const val STEP_NAME = 1
private const val STEP_AREAS = 2

private val DefaultPicks = listOf("work", "health", "relationships", "learning", "rest")

private val IdsSaver = listSaver<List<String>, String>(save = { it }, restore = { it })

private val CustomAreasSaver = listSaver<List<AreaDraft>, List<String>>(
    save = { list -> list.map { listOf(it.id, it.name, it.iconKey, it.hexColor) } },
    restore = { saved -> saved.map { AreaDraft(it[0], it[1], it[2], it[3]) } }
)

@Composable
fun OnboardingFlow(
    onComplete: (name: String, areas: List<AreaDraft>) -> Unit
) {
    val palette = Lately.palette
    var step by rememberSaveable { mutableIntStateOf(STEP_INTRO) }
    var name by rememberSaveable { mutableStateOf("") }
    var nameAttempted by rememberSaveable { mutableStateOf(false) }
    var pickedIds by rememberSaveable(stateSaver = IdsSaver) { mutableStateOf(DefaultPicks) }
    var customAreas by rememberSaveable(stateSaver = CustomAreasSaver) { mutableStateOf(emptyList<AreaDraft>()) }

    BackHandler(enabled = step > STEP_INTRO) { step -= 1 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (step > STEP_INTRO) {
            GlyphButton("back", "Back", { step -= 1 }, size = 44.dp)
        } else {
            Spacer(Modifier.height(44.dp))
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                val dx = if (targetState > initialState) 1 else -1
                (fadeIn(tween(Motion.Nav)) + slideInHorizontally(tween(Motion.Nav, easing = FastOutSlowInEasing)) { it / 8 * dx }) togetherWith
                    (fadeOut(tween(Motion.Quick)) + slideOutHorizontally(tween(Motion.Nav, easing = FastOutSlowInEasing)) { -it / 8 * dx })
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

                else -> {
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
                        onFinish = { onComplete(NameValidator.normalize(name), chosen) }
                    )
                }
            }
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
        LatelyFlower(
            petals = demo,
            faceAverage = 3.4f,
            modifier = Modifier.fillMaxWidth(0.8f)
        )
        Spacer(Modifier.height(24.dp))
        Text("Lately", style = MaterialTheme.typography.displayLarge, modifier = Modifier.reveal(1))
        Spacer(Modifier.height(8.dp))
        Text(
            "Score the parts of life that matter to you. Watch your flower grow. Everything stays on this phone.",
            style = MaterialTheme.typography.bodyLarge,
            color = palette.inkSoft,
            textAlign = TextAlign.Center,
            modifier = Modifier.reveal(2)
        )
        Spacer(Modifier.weight(1f))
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
        Text(
            "Just a name. No account, no email.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )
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
    onFinish: () -> Unit
) {
    val palette = Lately.palette
    var showForm by rememberSaveable { mutableStateOf(false) }
    val preview = chosen.mapIndexed { i, d ->
        PetalData(LifeAreaEntity(d.id, d.name, d.iconKey, d.hexColor, i), 3)
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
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
                    faceAverage = 3f,
                    modifier = Modifier.size(150.dp),
                    bloomKey = chosen.size
                )
            }
            Spacer(Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                suggestions.forEach { d ->
                    AreaChip(d.name, d.iconKey, parseHexColor(d.hexColor), d.id in pickedIds, { onToggleSuggestion(d.id) })
                }
                customAreas.forEach { d ->
                    AreaChip(d.name, d.iconKey, parseHexColor(d.hexColor), true, { onRemoveCustom(d.id) })
                }
                if (chosen.size < AreaPresets.MAX_AREAS) {
                    AreaChip("Add your own", "plus", palette.accent, showForm, { showForm = !showForm })
                }
            }
            AnimatedVisibility(
                visible = showForm && chosen.size < AreaPresets.MAX_AREAS,
                enter = expandVertically(tween(Motion.Standard)) + fadeIn(tween(Motion.Standard)),
                exit = shrinkVertically(tween(Motion.Quick)) + fadeOut(tween(Motion.Quick))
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
            text = if (chosen.isEmpty()) "Pick at least one" else "Plant my flower",
            onClick = onFinish,
            enabled = chosen.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }
}

package com.lately.app.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.NameValidator
import com.lately.app.ui.components.AddAreaForm
import com.lately.app.ui.components.AreaChip
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.SectionLabel
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.LatelyPalette
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import com.lately.app.ui.theme.paletteFor

private enum class Confirm { ClearCheckIns, StartOver }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    user: UserEntity
) {
    val palette = Lately.palette
    val context = LocalContext.current
    val areas by viewModel.areas.collectAsState()

    var nameDraft by rememberSaveable(user.name) { mutableStateOf(user.name) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddForm by rememberSaveable { mutableStateOf(false) }
    var confirm by rememberSaveable { mutableStateOf<Confirm?>(null) }
    var areaToRemove by rememberSaveable { mutableStateOf<String?>(null) }

    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun chooseReminder(period: String) {
        viewModel.setReminder(context, period)
        if (period != "NONE" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun saveName() {
        val problem = NameValidator.validate(nameDraft)
        if (problem != null) {
            nameError = problem
        } else {
            viewModel.updateName(nameDraft)
            nameError = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Text("You", style = MaterialTheme.typography.displayMedium, modifier = Modifier.reveal(0))
        Spacer(Modifier.height(20.dp))

        // Profile
        LatelyCard(Modifier.reveal(1)) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        Modifier.size(56.dp).background(palette.accent, BlobShape(seed = 4, wobble = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            user.name.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.onAccent
                        )
                    }
                    Column {
                        Text(user.name, style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                        Text("Stored only on this phone", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                    }
                }
                LatelyTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it; nameError = null },
                    placeholder = "Your name",
                    error = nameError,
                    onImeAction = ::saveName
                )
                AnimatedVisibility(
                    visible = NameValidator.normalize(nameDraft) != user.name,
                    enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
                    exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
                ) {
                    LatelyButton("Save name", ::saveName, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        SectionLabel("Look", Modifier.padding(bottom = 12.dp))
        Row(Modifier.fillMaxWidth().reveal(2), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ThemeTile("Black", "DARK", user.themeMode, Modifier.weight(1f)) { viewModel.setTheme("DARK") }
            ThemeTile("Dusk", "DUSK", user.themeMode, Modifier.weight(1f)) { viewModel.setTheme("DUSK") }
            ThemeTile("Light", "LIGHT", user.themeMode, Modifier.weight(1f)) { viewModel.setTheme("LIGHT") }
        }

        Spacer(Modifier.height(28.dp))
        SectionLabel("Daily nudge", Modifier.padding(bottom = 12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple("Off", "close", "NONE"),
                Triple("Morning", "sun", "MORNING"),
                Triple("Afternoon", "spark", "AFTERNOON"),
                Triple("Evening", "moon", "EVENING")
            ).forEach { (label, glyph, value) ->
                AreaChip(label, glyph, palette.accent, palette.accentShade, user.reminderPeriod == value, { chooseReminder(value) }, onColor = palette.onAccent)
            }
        }

        Spacer(Modifier.height(28.dp))
        SectionLabel("Your areas", Modifier.padding(bottom = 12.dp))
        Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            areas.forEach { area ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface, CardShape)
                        .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val tone = areaTone(area.hexColor)
                    GlyphBlob(area.iconKey, tone.fill, 42.dp, seed = area.name.length + 1, shade = tone.shade)
                    Text(area.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, modifier = Modifier.weight(1f))
                    GlyphButton("trash", "Remove ${area.name}", { areaToRemove = area.id }, size = 40.dp)
                }
            }
            if (areas.size < AreaPresets.MAX_AREAS) {
                LatelyButton(
                    text = if (showAddForm) "Close" else "Add an area",
                    onClick = { showAddForm = !showAddForm },
                    style = ButtonStyle.Soft,
                    glyph = if (showAddForm) "close" else "plus",
                    modifier = Modifier.fillMaxWidth()
                )
                AnimatedVisibility(
                    visible = showAddForm,
                    enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
                    exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
                ) {
                    Column(Modifier.padding(top = 6.dp)) {
                        AddAreaForm(
                            usedColors = areas.map { it.hexColor },
                            existingNames = areas.map { it.name },
                            onAdd = { viewModel.addArea(it); showAddForm = false }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        SectionLabel("Your data", Modifier.padding(bottom = 12.dp))
        LatelyCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Nothing leaves this phone. No account, no tracking.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
                LatelyButton("Clear check-ins", { confirm = Confirm.ClearCheckIns }, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
                LatelyButton("Start over", { confirm = Confirm.StartOver }, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(Modifier.height(140.dp))
    }

    // Confirmations for anything that deletes data.
    val removing = areas.firstOrNull { it.id == areaToRemove }
    if (removing != null) {
        ConfirmDialog(
            title = "Remove ${removing.name}?",
            body = "Its petal and its past scores will be deleted.",
            confirmLabel = "Remove",
            onConfirm = { viewModel.removeArea(removing.id); areaToRemove = null },
            onDismiss = { areaToRemove = null }
        )
    }
    when (confirm) {
        Confirm.ClearCheckIns -> ConfirmDialog(
            title = "Clear all check-ins?",
            body = "Your areas stay. Every score and note is deleted.",
            confirmLabel = "Clear",
            onConfirm = { viewModel.clearCheckIns(); confirm = null },
            onDismiss = { confirm = null }
        )

        Confirm.StartOver -> ConfirmDialog(
            title = "Start over?",
            body = "This deletes your profile, areas and check-ins, and takes you back to the beginning.",
            confirmLabel = "Delete everything",
            onConfirm = { confirm = null; viewModel.startOver(context) },
            onDismiss = { confirm = null }
        )

        null -> Unit
    }
}

@Composable
private fun ThemeTile(
    label: String,
    mode: String,
    selectedMode: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val preview: LatelyPalette = paletteFor(mode)
    val selected = mode == selectedMode
    Column(
        modifier = modifier
            .semantics { this.selected = selected; contentDescription = "$label theme" }
            .bouncy(role = Role.RadioButton, onClick = onClick)
            .background(preview.bg, CardShape)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) palette.accent else palette.line, CardShape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            Box(Modifier.size(26.dp).background(preview.accent, BlobShape(seed = 2)))
            Box(Modifier.size(26.dp).background(preview.surfaceHigh, BlobShape(seed = 5)))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = preview.ink)
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = Lately.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.ink,
        textContentColor = palette.inkSoft,
        shape = CardShape,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(body, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = palette.ink)
            }
        }
    )
}

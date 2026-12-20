package com.lately.app.ui.profile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lately.app.data.model.UserEntity
import com.lately.app.domain.AreaPresets
import com.lately.app.domain.NameValidator
import com.lately.app.reminder.ReminderScheduler
import com.lately.app.ui.components.AddAreaForm
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.GlyphBlob
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelySwitch
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.PageTopBar
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.components.reveal
import com.lately.app.ui.navigation.LocalTabActive
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.flowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class YouPage(val title: String) {
    Hub("You"),
    Look("Look and Blossom"),
    Reminders("Reminders"),
    Areas("Your areas"),
    Privacy("Privacy and data"),
    Access("Accessibility"),
    About("About")
}

private enum class Confirm { ClearCheckIns, ClearJournal, StartOver }

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    user: UserEntity
) {
    var page by rememberSaveable { mutableStateOf(YouPage.Hub) }
    // Hidden tabs stay composed, so only the visible one may answer the Back button.
    BackHandler(enabled = LocalTabActive.current && page != YouPage.Hub) { page = YouPage.Hub }

    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val forward = targetState != YouPage.Hub
            val dx = if (forward) 1 else -1
            (fadeIn(Motion.enter()) + slideInHorizontally(Motion.glide()) { it / 8 * dx }) togetherWith
                (fadeOut(Motion.exit()) + slideOutHorizontally(Motion.glide()) { -it / 8 * dx })
        },
        label = "youPage"
    ) { current ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            if (current == YouPage.Hub) {
                Spacer(Modifier.height(20.dp))
                Hub(viewModel, user) { page = it }
            } else {
                PageTopBar(current.title, onBack = { page = YouPage.Hub })
                Spacer(Modifier.height(8.dp))
                when (current) {
                    YouPage.Look -> LookPage(viewModel, user)
                    YouPage.Reminders -> RemindersPage(viewModel, user)
                    YouPage.Areas -> AreasPage(viewModel)
                    YouPage.Privacy -> PrivacyPage(viewModel)
                    YouPage.Access -> AccessibilityPage(viewModel, user)
                    YouPage.About -> AboutPage()
                    YouPage.Hub -> Unit
                }
            }
            Spacer(Modifier.height(140.dp))
        }
    }
}

@Composable
private fun Hub(
    viewModel: ProfileViewModel,
    user: UserEntity,
    open: (YouPage) -> Unit
) {
    val palette = Lately.palette
    var nameDraft by rememberSaveable(user.name) { mutableStateOf(user.name) }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }

    fun saveName() {
        val problem = NameValidator.validate(nameDraft)
        if (problem != null) {
            nameError = problem
        } else {
            viewModel.updateName(nameDraft)
            nameError = null
        }
    }

    Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
        Text("You", style = MaterialTheme.typography.displayMedium, modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(20.dp))

    LatelyCard(Modifier.reveal(1)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    Modifier.size(56.dp).background(palette.accent, BlobShape(seed = 4, wobble = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(user.name.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = palette.onAccent)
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

    Spacer(Modifier.height(20.dp))
    Column(Modifier.reveal(2), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SettingRow("Look and Blossom", subtitle = "Theme, petals, face and extras", glyph = "palette", onClick = { open(YouPage.Look) })
        SettingRow("Reminders", subtitle = reminderSummary(user), glyph = "bell", onClick = { open(YouPage.Reminders) })
        SettingRow("Your areas", subtitle = "Add or remove parts of life", glyph = "leaf", onClick = { open(YouPage.Areas) })
        SettingRow("Privacy and data", subtitle = "Export, clear, start over", glyph = "shield", onClick = { open(YouPage.Privacy) })
        SettingRow("Accessibility", subtitle = "Text size, motion, haptics", glyph = "eye", onClick = { open(YouPage.Access) })
        SettingRow("About", subtitle = "Version and credits", glyph = "info", onClick = { open(YouPage.About) })
    }
}

private fun reminderSummary(user: UserEntity): String {
    val time = ReminderScheduler.timeFor(user.reminderPeriod, user.reminderTime) ?: return "Off"
    return "Daily at " + time.format(DateTimeFormatter.ofPattern("h:mm a"))
}

// ---- Look ---------------------------------------------------------------

@Composable
private fun LookPage(viewModel: ProfileViewModel, user: UserEntity) {
    // This page is the only editor, so it keeps its own state: a tap shows its result at once,
    // and the saved copy echoing back can never flicker over a quicker second tap.
    var look by remember { mutableStateOf(user.flowerLook()) }
    var theme by remember { mutableStateOf(user.themeMode) }
    var accent by remember { mutableStateOf(user.accent) }
    val prefs = com.lately.app.data.LocalAppPrefs.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    if (prefs != null) SettingRow(
        title = "Sky behind Blossom",
        subtitle = "Clouds, sun, moon, stars and weather on Today",
        glyph = "sun",
        trailing = {
            LatelySwitch(
                prefs.bool(com.lately.app.data.AppPrefs.SHOW_SKY, true),
                { prefs.set(com.lately.app.data.AppPrefs.SHOW_SKY, it) },
                "Sky behind Blossom"
            )
        }
    )
    LookEditor(
        themeMode = theme,
        accent = accent,
        look = look,
        onTheme = { theme = it; viewModel.setTheme(it) },
        onAccent = { accent = it; viewModel.setAccent(it) },
        onLook = { look = it; viewModel.setLook(it) }
    )
    }
}
// ---- Reminders ----------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RemindersPage(viewModel: ProfileViewModel, user: UserEntity) {
    val palette = Lately.palette
    val context = LocalContext.current
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun choose(period: String, time: String = user.reminderTime) {
        viewModel.setReminder(context, user, period, time)
        if (period != "NONE" && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "One gentle nudge a day. You can skip it any time.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Off" to "NONE", "Morning" to "MORNING", "Afternoon" to "AFTERNOON", "Evening" to "EVENING").forEach { (label, value) ->
                ChoicePill(label, user.reminderPeriod == value, { choose(value) })
            }
            ChoicePill(
                if (user.reminderPeriod == "CUSTOM") reminderSummary(user).removePrefix("Daily at ") else "Pick a time",
                user.reminderPeriod == "CUSTOM",
                { pickingTime = true }
            )
        }
        SettingRow(
            title = "Private notifications",
            subtitle = "The reminder says nothing about what Lately is for",
            glyph = "shield",
            trailing = {
                LatelySwitch(user.privateNotifications, { viewModel.setPrivateNotifications(context, user, it) }, "Private notifications")
            }
        )
    }

    if (pickingTime) {
        TimeDialog(
            initial = ReminderScheduler.timeFor("CUSTOM", user.reminderTime) ?: LocalTime.of(20, 30),
            onDismiss = { pickingTime = false },
            onConfirm = { t ->
                pickingTime = false
                choose("CUSTOM", t.format(DateTimeFormatter.ofPattern("HH:mm")))
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initial: LocalTime, onDismiss: () -> Unit, onConfirm: (LocalTime) -> Unit) {
    val palette = Lately.palette
    val context = LocalContext.current
    val state = rememberTimePickerState(initial.hour, initial.minute, DateFormat.is24HourFormat(context))
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = CardShape,
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text("Set", style = MaterialTheme.typography.labelLarge, color = palette.accent)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", style = MaterialTheme.typography.labelLarge, color = palette.ink) }
        },
        text = {
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = palette.surfaceHigh,
                    clockDialSelectedContentColor = palette.onAccent,
                    clockDialUnselectedContentColor = palette.ink,
                    selectorColor = palette.accent,
                    containerColor = palette.surface,
                    periodSelectorBorderColor = palette.surfaceHigh,
                    periodSelectorSelectedContainerColor = palette.accent,
                    periodSelectorUnselectedContainerColor = palette.surfaceHigh,
                    periodSelectorSelectedContentColor = palette.onAccent,
                    periodSelectorUnselectedContentColor = palette.ink,
                    timeSelectorSelectedContainerColor = palette.accent,
                    timeSelectorUnselectedContainerColor = palette.surfaceHigh,
                    timeSelectorSelectedContentColor = palette.onAccent,
                    timeSelectorUnselectedContentColor = palette.ink
                )
            )
        }
    )
}

// ---- Areas --------------------------------------------------------------

@Composable
private fun AreasPage(viewModel: ProfileViewModel) {
    val palette = Lately.palette
    val areas by viewModel.areas.collectAsState()
    var showAddForm by rememberSaveable { mutableStateOf(false) }
    var areaToRemove by rememberSaveable { mutableStateOf<String?>(null) }

    Column(Modifier.animateContentSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "Each area is one petal on your flower. Removing one deletes its history.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )
        areas.forEach { area ->
            val tone = areaTone(area.hexColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface, CardShape)
                    .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GlyphBlob(area.iconKey, tone.fill, 42.dp, seed = area.name.length + 1)
                Text(area.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, modifier = Modifier.weight(1f))
                GlyphButton("trash", "Remove ${area.name}", { areaToRemove = area.id })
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
}

// ---- Privacy and data ---------------------------------------------------

@Composable
private fun PrivacyPage(viewModel: ProfileViewModel) {
    val context = LocalContext.current
    var confirm by rememberSaveable { mutableStateOf<Confirm?>(null) }
    val exportResult by viewModel.exportResult.collectAsState()
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) viewModel.export(context.contentResolver, uri)
    }
    LaunchedEffect(Unit) { viewModel.clearExportResult() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LatelyCard {
            Text(
                "Everything you write, score and save stays on this phone. There is no account, no sync and no tracking. Backups follow your Android settings.",
                style = MaterialTheme.typography.bodyLarge
            )
        }
        SettingRow(
            "Export my data",
            subtitle = when (exportResult) {
                true -> "Saved."
                false -> "That did not work. Try again."
                null -> "Check-ins and journal entries as a file"
            },
            glyph = "download",
            onClick = { exporter.launch("lately-export-${LocalDate.now()}.json") }
        )
        SettingRow("Clear check-ins", subtitle = "Moods, scores and check-in notes", glyph = "today", onClick = { confirm = Confirm.ClearCheckIns })
        SettingRow("Clear journal", subtitle = "Every entry and draft", glyph = "journal", onClick = { confirm = Confirm.ClearJournal })
        SettingRow("Start over", subtitle = "Delete everything, including your profile", glyph = "trash", onClick = { confirm = Confirm.StartOver })
    }

    when (confirm) {
        Confirm.ClearCheckIns -> ConfirmDialog(
            "Clear all check-ins?", "Your areas stay. Every mood, score and note is deleted.", "Clear",
            onConfirm = { viewModel.clearCheckIns(); confirm = null }, onDismiss = { confirm = null }
        )

        Confirm.ClearJournal -> ConfirmDialog(
            "Clear the journal?", "Every entry and draft is deleted.", "Clear",
            onConfirm = { viewModel.clearJournal(); confirm = null }, onDismiss = { confirm = null }
        )

        Confirm.StartOver -> ConfirmDialog(
            "Start over?", "This deletes your profile, areas, check-ins and journal, and takes you back to the beginning.",
            "Delete everything",
            onConfirm = { confirm = null; viewModel.startOver(context) }, onDismiss = { confirm = null }
        )

        null -> Unit
    }
}

// ---- Accessibility ------------------------------------------------------

private val TextSizes = listOf(1f to "Default", 1.15f to "Large", 1.3f to "Larger", 1.5f to "Largest")

@Composable
private fun AccessibilityPage(viewModel: ProfileViewModel, user: UserEntity) {
    val palette = Lately.palette
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Text size", style = MaterialTheme.typography.titleMedium)
        Text(
            "This adds to your phone's font size. Try it here before you pick.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )
        LatelyCard {
            Text("A little space for your big feelings.", style = MaterialTheme.typography.headlineSmall)
        }
        FlowRow2 {
            TextSizes.forEach { (value, label) ->
                ChoicePill(label, user.textScale == value, { viewModel.setTextScale(value) })
            }
        }
        SettingRow(
            "Reduce motion",
            subtitle = "Calmer, simpler animations. Lately also follows your phone's setting.",
            glyph = "pulse",
            trailing = { LatelySwitch(user.reduceMotion, viewModel::setReduceMotion, "Reduce motion") }
        )
        SettingRow(
            "Haptics",
            subtitle = "Soft taps when you press and fill petals. Off by default.",
            glyph = "pulse",
            trailing = { LatelySwitch(user.haptics, viewModel::setHaptics, "Haptics") }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow2(content: @Composable () -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

// ---- About --------------------------------------------------------------

@Composable
private fun AboutPage() {
    val palette = Lately.palette
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LatelyCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Lately $version", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "A little space for your big feelings. Lately is a private place to notice how you feel and where your time goes.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        LatelyCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Good to know", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Lately describes patterns in what you share. It is not a medical tool and it never judges. If things feel heavy, talking to someone you trust can help.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
            }
        }
        LatelyCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Made by", style = MaterialTheme.typography.titleMedium)
                Text("Abubakkar Khan", style = MaterialTheme.typography.bodyLarge)
                Text("Areeb Khan", style = MaterialTheme.typography.bodyLarge)
                Text("Abdul Wasay", style = MaterialTheme.typography.bodyLarge)
            }
        }
        LatelyCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Credits", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Nunito by Vernon Adams, Cyreal and Jacques Le Bailly, SIL Open Font License 1.1.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
            }
        }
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

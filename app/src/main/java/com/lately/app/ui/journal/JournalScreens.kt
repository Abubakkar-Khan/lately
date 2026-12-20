package com.lately.app.ui.journal

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.domain.promptsFor
import com.lately.app.domain.Mood
import com.lately.app.domain.prettyDate
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.EmptyState
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.MoodBadge
import com.lately.app.ui.components.PageBlossom
import com.lately.app.ui.components.PageTopBar
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion

/** The Journal tab. */
@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    onNew: () -> Unit,
    onOpen: (Long) -> Unit
) {
    val palette = Lately.palette
    val entries by viewModel.entries.collectAsState()
    val list = entries

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Journal", style = MaterialTheme.typography.displayMedium)
                if (!list.isNullOrEmpty()) {
                    val finished = list.count { !it.isDraft }
                    Text(
                        "$finished ${if (finished == 1) "entry" else "entries"}",
                        style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
                    )
                }
            }
            PageBlossom(Mood.CALM.expression, size = 84.dp)
            GlyphButton("pencil", "Write a new entry", onNew, container = palette.accent, tint = palette.onAccent)
        }
        Spacer(Modifier.height(16.dp))

        when {
            list == null -> Unit
            list.isEmpty() -> EmptyState(
                title = "Nothing written yet",
                body = "A few lines is plenty. Your words stay on this phone.",
                actionLabel = "Write something",
                onAction = onNew,
                modifier = Modifier.reveal(1)
            )

            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(list, key = { it.id }) { entry ->
                    EntryCard(entry, onClick = { onOpen(entry.id) })
                }
                item { Spacer(Modifier.height(140.dp)) }
            }
        }
    }
}

@Composable
private fun EntryCard(entry: JournalEntryEntity, onClick: () -> Unit) {
    val palette = Lately.palette
    val mood = Mood.fromKey(entry.mood)
    LatelyCard(onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    prettyDate(entry.dateString),
                    style = MaterialTheme.typography.labelSmall, color = palette.inkSoft,
                    modifier = Modifier.weight(1f)
                )
                if (entry.isDraft) {
                    Text(
                        "Draft",
                        style = MaterialTheme.typography.labelSmall, color = palette.onAccent,
                        modifier = Modifier
                            .background(palette.accent, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                if (mood != null) MoodBadge(mood, 28.dp, selected = true)
            }
            if (entry.prompt != null) {
                Text(entry.prompt, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(
                entry.body,
                style = MaterialTheme.typography.bodyLarge,
                color = if (entry.prompt != null) palette.inkSoft else palette.ink,
                maxLines = 3, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Write or edit an entry. [entryId] 0 starts a new one. */
@Composable
fun JournalComposerScreen(
    viewModel: JournalComposerViewModel,
    isNew: Boolean,
    onClose: () -> Unit
) {
    val palette = Lately.palette
    val state by viewModel.state.collectAsState()
    val focus = remember { FocusRequester() }
    var showPrompts by rememberSaveable { mutableStateOf(false) }

    BackHandler { viewModel.leave(onClose) }
    LaunchedEffect(state.loaded) { if (state.loaded && isNew) focus.requestFocus() }

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        PageTopBar(
            title = if (isNew) "New entry" else "Edit entry",
            onBack = { viewModel.leave(onClose) },
            backGlyph = "close"
        ) {
            LatelyButton(
                "Save", onClick = { viewModel.finish(onClose) },
                enabled = state.body.isNotBlank(),
                modifier = Modifier
            )
        }

        AnimatedVisibility(
            visible = showPrompts || (state.body.isBlank() && state.prompt == null),
            enter = expandVertically(Motion.enter()) + fadeIn(Motion.enter()),
            exit = shrinkVertically(Motion.exit()) + fadeOut(Motion.exit())
        ) {
            Column(Modifier.padding(bottom = 12.dp)) {
                Text("Need a nudge?", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(promptsFor(state.mood)) { p ->
                        val picked = state.prompt == p
                        Box(
                            Modifier
                                .width(190.dp)
                                .semantics { selected = picked; contentDescription = p }
                                .bouncy(role = Role.RadioButton) {
                                    viewModel.setPrompt(if (picked) null else p)
                                    showPrompts = false
                                }
                                .background(if (picked) palette.accent else palette.surface, CardShape)
                                .padding(16.dp)
                        ) {
                            Text(
                                p, style = MaterialTheme.typography.bodyMedium,
                                color = if (picked) palette.onAccent else palette.ink, maxLines = 3
                            )
                        }
                    }
                }
            }
        }

        if (state.prompt != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .background(palette.surface, CardShape)
                    .padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(state.prompt!!, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                GlyphButton("close", "Remove prompt", { viewModel.setPrompt(null) }, container = palette.surface)
            }
        }

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(palette.surface, CardShape)
                .padding(18.dp)
        ) {
            if (state.loaded) {
                BasicTextField(
                    value = state.body,
                    onValueChange = viewModel::setBody,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                    cursorBrush = SolidColor(palette.accent),
                    modifier = Modifier.fillMaxSize().focusRequester(focus).verticalScroll(rememberScrollState()),
                    decorationBox = { inner ->
                        Box {
                            if (state.body.isEmpty()) {
                                Text(
                                    "Write whatever is here. No one is grading it.",
                                    style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
                                )
                            }
                            inner()
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LazyRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Mood.entries) { m ->
                    Box(
                        Modifier
                            .semantics { selected = state.mood == m; contentDescription = m.label }
                            .bouncy(role = Role.RadioButton, pressScale = 0.9f) { viewModel.setMood(m) }
                            .padding(2.dp)
                    ) { MoodBadge(m, 44.dp, selected = state.mood == m) }
                }
            }
            if (state.prompt == null) {
                GlyphButton("spark", "Show writing prompts", { showPrompts = !showPrompts })
            }
        }
        Text(
            text = when {
                state.savedAt > 0 -> "Draft saved. ${state.body.length} characters."
                else -> "Saved automatically as you write."
            },
            style = MaterialTheme.typography.labelSmall, color = palette.inkSoft,
            modifier = Modifier.padding(top = 6.dp, bottom = 10.dp)
        )
    }
}

/** One finished entry, read-only, with Edit and Delete. */
@Composable
fun JournalDetailScreen(
    viewModel: JournalViewModel,
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val palette = Lately.palette
    val entry by viewModel.entry(id).collectAsState(initial = null)
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } }
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        PageTopBar(title = entry?.let { prettyDate(it.dateString, "EEEE, d MMMM") } ?: "Entry", onBack = onBack)
        val e = entry
        if (e != null) {
            val mood = Mood.fromKey(e.mood)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (mood != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MoodBadge(mood, 40.dp, selected = true)
                        Text(mood.label, style = MaterialTheme.typography.titleMedium)
                    }
                }
                if (e.prompt != null) Text(e.prompt, style = MaterialTheme.typography.headlineSmall)
                Text(e.body, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(12.dp))
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LatelyButton("Delete", { confirmDelete = true }, style = ButtonStyle.Soft, glyph = "trash", modifier = Modifier.weight(1f))
                LatelyButton("Edit", onEdit, glyph = "pencil", modifier = Modifier.weight(1f))
            }
        } else {
            Spacer(Modifier.weight(1f))
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = palette.surface,
            titleContentColor = palette.ink,
            textContentColor = palette.inkSoft,
            shape = CardShape,
            title = { Text("Delete this entry?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("It will be gone for good.", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; viewModel.delete(id); onBack() }) {
                    Text("Delete", style = MaterialTheme.typography.labelLarge, color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge, color = palette.ink)
                }
            }
        )
    }
}

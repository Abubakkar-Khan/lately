package com.lately.app.ui.memories

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.MemoryEntity
import com.lately.app.data.photo.PhotoStore
import com.lately.app.domain.prettyDate
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.EmptyState
import com.lately.app.ui.components.GlyphButton
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyTextArea
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.PageTopBar
import com.lately.app.ui.components.PhotoImage
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.components.reveal
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately

/** The Memories tab: a two-column grid of saved moments. */
@Composable
fun MemoriesScreen(
    viewModel: MemoriesViewModel,
    onNew: () -> Unit,
    onOpen: (Long) -> Unit
) {
    val palette = Lately.palette
    val memories by viewModel.memories.collectAsState()
    val list = memories

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Memories", style = MaterialTheme.typography.displayMedium)
                if (!list.isNullOrEmpty()) {
                    Text(
                        "${list.size} saved",
                        style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
                    )
                }
            }
            GlyphButton("plus", "Add a memory", onNew, container = palette.accent, tint = palette.onAccent)
        }
        Spacer(Modifier.height(16.dp))

        when {
            list == null -> Unit
            list.isEmpty() -> EmptyState(
                title = "No memories yet",
                body = "Keep a photo or a few words from a good moment.",
                actionLabel = "Save a memory",
                onAction = onNew,
                modifier = Modifier.reveal(1)
            )

            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(list, key = { it.id }) { memory ->
                    MemoryCard(memory, viewModel.photos) { onOpen(memory.id) }
                }
                item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(140.dp)) }
            }
        }
    }
}

@Composable
private fun MemoryCard(memory: MemoryEntity, photos: PhotoStore, onClick: () -> Unit) {
    val palette = Lately.palette
    Column(
        Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "Memory: ${memory.title}" }
            .bouncy(pressScale = 0.97f, onClick = onClick)
            .background(palette.surface, CardShape)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (memory.photoFile != null) {
            PhotoImage(photos, memory.photoFile, maxPx = 420, shape = CardShape, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
        } else {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).background(palette.surfaceHigh, CardShape).padding(14.dp)
            ) {
                Text(
                    memory.note.ifBlank { memory.title },
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft,
                    maxLines = 6, overflow = TextOverflow.Ellipsis
                )
            }
        }
        Column(Modifier.padding(horizontal = 6.dp).padding(bottom = 6.dp)) {
            if (memory.title.isNotBlank()) {
                Text(memory.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(prettyDate(memory.dateString), style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
        }
    }
}

/** Create or edit a memory. */
@Composable
fun MemoryEditorScreen(
    viewModel: MemoryEditorViewModel,
    isNew: Boolean,
    onClose: () -> Unit
) {
    val palette = Lately.palette
    val state by viewModel.state.collectAsState()
    val resolver = LocalContext.current.contentResolver
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) viewModel.pickPhoto(resolver, uri)
    }
    val pick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    BackHandler { viewModel.discard(onClose) }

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
            title = if (isNew) "New memory" else "Edit memory",
            onBack = { viewModel.discard(onClose) },
            backGlyph = "close"
        ) {
            LatelyButton("Save", { viewModel.save(onClose) }, enabled = state.canSave)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.photoFile != null) {
                Box {
                    PhotoImage(
                        viewModel.photos, state.photoFile, maxPx = 1200, shape = CardShape,
                        modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                        contentDescription = "Your photo"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    LatelyButton("Change", pick, style = ButtonStyle.Soft, glyph = "memories", modifier = Modifier.weight(1f))
                    LatelyButton("Remove", viewModel::removePhoto, style = ButtonStyle.Soft, glyph = "trash", modifier = Modifier.weight(1f))
                }
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .semantics { contentDescription = "Add a photo" }
                        .bouncy(pressScale = 0.98f, onClick = pick)
                        .background(palette.surface, CardShape),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlyphIcon("memories", palette.inkSoft, size = 40.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (state.working) "Adding..." else "Add a photo",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Optional. Stays on this phone.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
            }
            if (state.photoFailed) {
                Text("That photo could not be read. Try another.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
            }
            LatelyTextField(
                value = state.title, onValueChange = viewModel::setTitle,
                placeholder = "A few words for the title", onImeAction = {}
            )
            LatelyTextArea(
                value = state.note, onValueChange = viewModel::setNote,
                placeholder = "What do you want to remember about it?"
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

/** One memory in full, with Edit and Delete. */
@Composable
fun MemoryDetailScreen(
    viewModel: MemoriesViewModel,
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val palette = Lately.palette
    val memory by viewModel.memory(id).collectAsState(initial = null)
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
        PageTopBar(title = memory?.let { prettyDate(it.dateString, "d MMMM yyyy") } ?: "Memory", onBack = onBack)
        val m = memory
        if (m != null) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (m.photoFile != null) {
                    PhotoImage(
                        viewModel.photos, m.photoFile, maxPx = 1400, shape = CardShape,
                        modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f),
                        contentDescription = m.title.ifBlank { "Memory photo" }
                    )
                }
                if (m.title.isNotBlank()) Text(m.title, style = MaterialTheme.typography.headlineMedium)
                if (m.note.isNotBlank()) Text(m.note, style = MaterialTheme.typography.bodyLarge)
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
            title = { Text("Delete this memory?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("The photo and words will be gone for good.", style = MaterialTheme.typography.bodyLarge) },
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

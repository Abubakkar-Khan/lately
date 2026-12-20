package com.lately.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.SheetShape

/** The "+" sheet: the three things you can start from anywhere. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCreateSheet(
    onDismiss: () -> Unit,
    onCheckIn: () -> Unit,
    onJournal: () -> Unit,
    onMemory: () -> Unit
) {
    val palette = Lately.palette
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = SheetShape,
        containerColor = palette.bg,
        contentColor = palette.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Start something", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 6.dp))
            SettingRow("Check in", subtitle = "How you feel and where your time went", glyph = "today", onClick = onCheckIn)
            SettingRow("Write", subtitle = "A journal entry, with or without a prompt", glyph = "journal", onClick = onJournal)
            SettingRow("Save a memory", subtitle = "A photo or a few words to keep", glyph = "memories", onClick = onMemory)
        }
    }
}

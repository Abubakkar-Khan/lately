package com.lately.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.ui.components.BigButton
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelGreen
import com.lately.app.ui.theme.PastelYellow
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val user by viewModel.user.collectAsState()
    val allAreas by viewModel.allAreas.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAreasSheet by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showDataSheet by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            snackbarHostState.showSnackbar(statusMessage!!)
            viewModel.clearStatusMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // User Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PastelYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "😊", fontSize = 34.sp)
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = user?.name ?: "Abdullah",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Your life, lately.",
                        fontSize = 15.sp,
                        color = MutedText
                    )
                }
            }

            // Setting Rows (Clean, spaced, no excessive cards)
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProfileRowItem(
                    emoji = "❤️",
                    title = "My life areas",
                    subtitle = "${allAreas.count { it.isSelected }} active areas",
                    onClick = { showAreasSheet = true }
                )

                ProfileRowItem(
                    emoji = "⏰",
                    title = "Reminders",
                    subtitle = when (user?.reminderPeriod) {
                        "MORNING" -> "Morning (8:30 AM)"
                        "AFTERNOON" -> "Afternoon (1:30 PM)"
                        "EVENING" -> "Evening (8:30 PM)"
                        else -> "No reminders"
                    },
                    onClick = { showRemindersSheet = true }
                )

                ProfileRowItem(
                    emoji = "💾",
                    title = "My data",
                    subtitle = "Sample data & storage",
                    onClick = { showDataSheet = true }
                )

                ProfileRowItem(
                    emoji = "🎨",
                    title = "Appearance",
                    subtitle = "Warm Cream (signature theme)",
                    onClick = {}
                )

                ProfileRowItem(
                    emoji = "✨",
                    title = "Help & About",
                    subtitle = "The Lately philosophy",
                    onClick = { showHelpDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        )

        // Life Areas Management Sheet
        if (showAreasSheet) {
            AreasManagementSheet(
                allAreas = allAreas,
                onToggleArea = { viewModel.toggleArea(it.id, it.isSelected) },
                onDismiss = { showAreasSheet = false }
            )
        }

        // Reminders Sheet
        if (showRemindersSheet) {
            RemindersSheet(
                currentPeriod = user?.reminderPeriod ?: "NONE",
                onSelectPeriod = {
                    viewModel.setReminderPeriod(context, it)
                    showRemindersSheet = false
                },
                onDismiss = { showRemindersSheet = false }
            )
        }

        // Data Sheet (Sample Week & Reset)
        if (showDataSheet) {
            DataManagementSheet(
                onLoadSample = {
                    viewModel.loadSampleWeek()
                    showDataSheet = false
                },
                onClearAll = {
                    viewModel.clearAllData()
                    showDataSheet = false
                },
                onDismiss = { showDataSheet = false }
            )
        }

        // About Dialog
        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { showHelpDialog = false },
                containerColor = WarmCream,
                title = {
                    Text(
                        text = "About Lately 🌤️",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },
                text = {
                    Text(
                        text = "Lately is designed to help you pause and answer one simple question:\n\n" +
                                "“How has life been lately?”\n\n" +
                                "No stressful goals, no guilt, no complicated spreadsheets. Just a friendly daily companion.",
                        fontSize = 15.sp,
                        color = DarkText,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    BigButton(
                        text = "Got it",
                        onClick = { showHelpDialog = false },
                        height = 48.dp
                    )
                }
            )
        }
    }
}

@Composable
private fun ProfileRowItem(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCard)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = MutedText
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ArrowForwardIos,
            contentDescription = null,
            tint = MutedText,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AreasManagementSheet(
    allAreas: List<LifeAreaEntity>,
    onToggleArea: (LifeAreaEntity) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "My Life Areas",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Choose 4–6 areas to keep your flower balanced.",
                fontSize = 15.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                allAreas.forEach { area ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(WarmCard)
                            .clickable { onToggleArea(area) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = area.iconEmoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = area.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (area.isSelected) PastelGreen else Color.Transparent)
                                .border(1.5.dp, if (area.isSelected) DarkText else LightBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (area.isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = DarkText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RemindersSheet(
    currentPeriod: String,
    onSelectPeriod: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "When should I remind you?",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(20.dp))

            val options = listOf(
                Triple("MORNING", "🌅 Morning", "8:30 AM"),
                Triple("AFTERNOON", "☀️ Afternoon", "1:30 PM"),
                Triple("EVENING", "🌙 Evening", "8:30 PM"),
                Triple("NONE", "No reminders", "Off")
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { (key, title, subtitle) ->
                    val isSelected = (currentPeriod == key)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) DarkText else WarmCard)
                            .clickable { onSelectPeriod(key) }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) WarmCream else DarkText
                            )
                            Text(
                                text = subtitle,
                                fontSize = 14.sp,
                                color = if (isSelected) WarmCream.copy(alpha = 0.7f) else MutedText
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = WarmCream
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DataManagementSheet(
    onLoadSample: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "My Data",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Lately stores all your data locally on your device.",
                fontSize = 15.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(24.dp))

            BigButton(
                text = "Load sample week 🌻",
                onClick = onLoadSample
            )

            Spacer(modifier = Modifier.height(14.dp))

            BigButton(
                text = "Reset all check-ins",
                onClick = onClearAll,
                backgroundColor = WarmCard,
                textColor = DarkText
            )
        }
    }
}

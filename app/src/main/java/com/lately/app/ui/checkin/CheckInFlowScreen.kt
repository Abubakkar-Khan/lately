package com.lately.app.ui.checkin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.ui.components.AreaFeelingCardSelector
import com.lately.app.ui.components.BigButton
import com.lately.app.ui.components.OverallMoodSelector
import com.lately.app.ui.components.TextSecondaryButton
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelPink
import com.lately.app.ui.theme.PastelYellow
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@Composable
fun CheckInFlowScreen(
    viewModel: CheckInViewModel,
    onClose: () -> Unit,
    onFinished: () -> Unit
) {
    val currentStep by viewModel.currentStep.collectAsState()
    val areas by viewModel.selectedAreas.collectAsState()
    val overallMood by viewModel.overallMood.collectAsState()
    val areaFeelings by viewModel.areaFeelings.collectAsState()
    val noteText by viewModel.noteText.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            // Header with Close button (unless in complete state)
            if (currentStep !is CheckInStep.Complete) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daily Reflection",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedText
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = DarkText
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    (slideInHorizontally { width -> width } + fadeIn(animationSpec = tween(300)))
                        .togetherWith(slideOutHorizontally { width -> -width } + fadeOut(animationSpec = tween(300)))
                },
                label = "stepTransition",
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    is CheckInStep.OverallMood -> {
                        StepOverallMood(
                            selectedMood = overallMood,
                            onMoodSelected = { viewModel.selectOverallMood(it) }
                        )
                    }
                    is CheckInStep.AreaFeeling -> {
                        val area = areas.getOrNull(step.index)
                        if (area != null) {
                            StepAreaFeeling(
                                area = area,
                                currentIndex = step.index + 1,
                                totalCount = areas.size,
                                selectedFeeling = areaFeelings[area.id],
                                onSelect = { viewModel.selectAreaFeeling(area.id, it) },
                                onSkip = { viewModel.skipCurrentArea() }
                            )
                        }
                    }
                    is CheckInStep.OptionalNote -> {
                        StepOptionalNote(
                            note = noteText,
                            onNoteChange = { viewModel.updateNote(it) },
                            onSave = { viewModel.completeCheckIn() },
                            onSkip = { viewModel.completeCheckIn() }
                        )
                    }
                    is CheckInStep.Complete -> {
                        StepComplete(onFinish = onFinished)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepOverallMood(
    selectedMood: Int?,
    onMoodSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "How are you feeling today?",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            lineHeight = 36.sp
        )

        Spacer(modifier = Modifier.height(48.dp))

        OverallMoodSelector(
            selectedMood = selectedMood,
            onMoodSelected = onMoodSelected
        )
    }
}

@Composable
private fun StepAreaFeeling(
    area: LifeAreaEntity,
    currentIndex: Int,
    totalCount: Int,
    selectedFeeling: Int?,
    onSelect: (Int) -> Unit,
    onSkip: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "$currentIndex of $totalCount",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = area.iconEmoji, fontSize = 36.sp)
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = area.name,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "How has this been today?",
                fontSize = 19.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(32.dp))

            AreaFeelingCardSelector(
                selectedFeeling = selectedFeeling,
                onFeelingSelected = onSelect
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextSecondaryButton(
                text = "Skip →",
                onClick = onSkip
            )
        }
    }
}

@Composable
private fun StepOptionalNote(
    note: String,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onSkip: () -> Unit
) {
    val (isListening, toggleListening) = rememberSpeechState { speechText ->
        val updated = if (note.isBlank()) speechText else "$note $speechText"
        onNoteChange(updated)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Want to add anything?",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "A thought, a win, or something to let go of.",
                fontSize = 17.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                placeholder = {
                    Text(
                        text = "Today was actually a pretty good day...",
                        color = MutedText.copy(alpha = 0.6f),
                        fontSize = 16.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WarmCard,
                    unfocusedContainerColor = WarmCard,
                    focusedBorderColor = DarkText,
                    unfocusedBorderColor = LightBorder,
                    focusedTextColor = DarkText,
                    unfocusedTextColor = DarkText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Voice button ("Talk instead")
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isListening) PastelPink else WarmCard)
                    .clickable { toggleListening() }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = "Voice",
                    tint = DarkText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isListening) "Listening... tap to stop" else "Talk instead 🎤",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            BigButton(
                text = if (note.isBlank()) "Done 🌱" else "Save reflection →",
                onClick = onSave
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextSecondaryButton(
                text = "Skip →",
                onClick = onSkip
            )
        }
    }
}

@Composable
private fun StepComplete(onFinish: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🌱", fontSize = 72.sp)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Thanks for checking in.",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "See you tomorrow.",
                fontSize = 20.sp,
                color = MutedText
            )
        }

        BigButton(
            text = "Back to Today →",
            onClick = onFinish
        )
    }
}

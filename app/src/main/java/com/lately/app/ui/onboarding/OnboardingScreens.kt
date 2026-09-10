package com.lately.app.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.ui.components.BigButton
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelYellow
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@Composable
fun OnboardingFlow(
    onComplete: (name: String, selectedAreaIds: List<String>) -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var userName by remember { mutableStateOf("") }
    val selectedAreaIds = remember {
        mutableStateListOf(
            "relationships", "health", "learning", "work", "growth", "rest"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        when (step) {
            1 -> SplashScreen(onGetStarted = { step = 2 })
            2 -> HelloScreen(
                name = userName,
                onNameChange = { userName = it },
                onContinue = {
                    if (userName.isBlank()) userName = "Abdullah"
                    step = 3
                }
            )
            3 -> WhatMattersScreen(
                selectedIds = selectedAreaIds,
                onToggleArea = { id ->
                    if (selectedAreaIds.contains(id)) {
                        if (selectedAreaIds.size > 2) selectedAreaIds.remove(id)
                    } else {
                        selectedAreaIds.add(id)
                    }
                },
                onContinue = {
                    onComplete(userName.ifBlank { "Abdullah" }, selectedAreaIds.toList())
                }
            )
        }
    }
}

@Composable
fun SplashScreen(onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Lately",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "🌤️",
                fontSize = 72.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Your life, lately.",
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = MutedText
            )
        }

        BigButton(
            text = "Get Started →",
            onClick = onGetStarted
        )
    }
}

@Composable
fun HelloScreen(
    name: String,
    onNameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(60.dp))
            Text(
                text = "Hi there! 👋",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "What should we call you?",
                fontSize = 20.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = { Text("Abdullah", fontSize = 20.sp, color = MutedText.copy(alpha = 0.6f)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WarmCard,
                    unfocusedContainerColor = WarmCard,
                    focusedBorderColor = DarkText,
                    unfocusedBorderColor = LightBorder,
                    focusedTextColor = DarkText,
                    unfocusedTextColor = DarkText
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onContinue() })
            )
        }

        BigButton(
            text = "Continue →",
            onClick = onContinue
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WhatMattersScreen(
    selectedIds: List<String>,
    onToggleArea: (String) -> Unit,
    onContinue: () -> Unit
) {
    val allAreas = LatelyDatabase.DEFAULT_AREAS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = "What matters in your life?",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                lineHeight = 38.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Choose 4–6 things to begin.",
                fontSize = 17.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(32.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                allAreas.forEach { area ->
                    val isSelected = selectedIds.contains(area.id)
                    AreaPillButton(
                        area = area,
                        isSelected = isSelected,
                        onClick = { onToggleArea(area.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        BigButton(
            text = "Continue →",
            onClick = onContinue
        )
    }
}

@Composable
private fun AreaPillButton(
    area: LifeAreaEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) DarkText else WarmCard)
            .border(
                width = if (isSelected) 0.dp else 1.5.dp,
                color = LightBorder,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = area.iconEmoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = area.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) WarmCream else DarkText
        )
    }
}

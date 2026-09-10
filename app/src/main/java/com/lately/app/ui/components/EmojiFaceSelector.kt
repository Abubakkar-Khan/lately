package com.lately.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelYellow
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

data class MoodOption(
    val score: Int,
    val emoji: String,
    val label: String
)

val OVERALL_MOODS = listOf(
    MoodOption(1, "😞", "Not great"),
    MoodOption(2, "😕", "Rough"),
    MoodOption(3, "😐", "Okay"),
    MoodOption(4, "🙂", "Good"),
    MoodOption(5, "😄", "Great")
)

val AREA_FEELINGS = listOf(
    MoodOption(1, "😞", "Not great"),
    MoodOption(2, "😐", "Okay"),
    MoodOption(3, "🙂", "Good"),
    MoodOption(4, "😄", "Great")
)

@Composable
fun OverallMoodSelector(
    selectedMood: Int?,
    onMoodSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OVERALL_MOODS.forEach { option ->
            val isSelected = (selectedMood == option.score)
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.22f else 1.0f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                label = "faceScale"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onMoodSelected(option.score) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(if (isSelected) PastelYellow else WarmCard)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) DarkText else LightBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = option.emoji, fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = option.label,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) DarkText else MutedText
                )
            }
        }
    }
}

@Composable
fun AreaFeelingCardSelector(
    selectedFeeling: Int?,
    onFeelingSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AREA_FEELINGS.forEach { option ->
            val isSelected = (selectedFeeling == option.score)
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.02f else 1.0f,
                label = "cardScale"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) DarkText else WarmCard)
                    .border(
                        width = if (isSelected) 0.dp else 1.5.dp,
                        color = LightBorder,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onFeelingSelected(option.score) }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(text = option.emoji, fontSize = 30.sp)
                Spacer(modifier = Modifier.size(18.dp))
                Text(
                    text = option.label,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) WarmCream else DarkText
                )
            }
        }
    }
}

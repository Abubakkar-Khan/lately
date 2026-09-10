package com.lately.app.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.lately.app.ui.components.BigButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.lately.CategoryDetailBottomSheet
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelYellow
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onStartCheckIn: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val flowerState by viewModel.flowerState.collectAsState()
    val streakDays by viewModel.streakDays.collectAsState()
    val selectedCategoryData by viewModel.selectedCategoryData.collectAsState()

    val userName = user?.name ?: "Abdullah"
    val greeting = viewModel.getGreeting(userName)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Greeting & Headline
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = greeting,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = MutedText
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "How are things lately?",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText,
                    lineHeight = 38.sp
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Signature Visual: The Lately Flower
            LatelyFlower(
                flowerState = flowerState,
                size = 300.dp,
                onPetalClick = { areaId ->
                    viewModel.selectCategory(areaId)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Center Human Message
            Text(
                text = "${flowerState.centerMoodEmoji} ${flowerState.humanHeadline}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = flowerState.humanSubtext,
                fontSize = 16.sp,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Primary Action Button
            if (!flowerState.isCheckedInToday) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "How was today?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MutedText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    BigButton(
                        text = "😊 Check in →",
                        onClick = onStartCheckIn
                    )
                }
            } else {
                BigButton(
                    text = "Update today's check-in →",
                    onClick = onStartCheckIn,
                    backgroundColor = DarkText.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Gentle streak note
            if (streakDays > 0) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(WarmCard)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🔥", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "You've checked in $streakDays day${if (streakDays > 1) "s" else ""} this week.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // Clearance for bottom nav
        }

        // Category Detail Modal / Bottom Sheet
        if (selectedCategoryData != null) {
            CategoryDetailBottomSheet(
                data = selectedCategoryData!!,
                onDismiss = { viewModel.dismissCategoryDetail() },
                onToggleGoal = { viewModel.toggleGoal(it) }
            )
        }
    }
}

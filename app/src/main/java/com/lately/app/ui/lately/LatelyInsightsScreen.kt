package com.lately.app.ui.lately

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
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@Composable
fun LatelyInsightsScreen(
    viewModel: LatelyViewModel
) {
    val selectedRange by viewModel.selectedTimeRange.collectAsState()
    val flowerState by viewModel.flowerState.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val selectedCategoryData by viewModel.selectedCategoryData.collectAsState()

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

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your life, lately.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                // Simple Time Options Pill
                TimeRangeToggle(
                    selectedRange = selectedRange,
                    onSelectRange = { viewModel.setTimeRange(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // The Lately Flower (historical reflection)
            LatelyFlower(
                flowerState = flowerState,
                size = 280.dp,
                onPetalClick = { areaId ->
                    viewModel.selectCategory(areaId)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Human Insights Cards (Section 12)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Going Well
                if (insights.goingWellArea != null) {
                    InsightCard(
                        tagEmoji = "🌟",
                        tagLabel = "Going well",
                        area = insights.goingWellArea!!,
                        caption = insights.goingWellText ?: "You've felt good about this lately.",
                        onClick = { viewModel.selectCategory(insights.goingWellArea!!.id) }
                    )
                }

                // 2. Could use some love
                if (insights.couldUseLoveArea != null) {
                    InsightCard(
                        tagEmoji = "🌱",
                        tagLabel = "Could use some love",
                        area = insights.couldUseLoveArea!!,
                        caption = insights.couldUseLoveText ?: "You've been feeling a little tired lately.",
                        onClick = { viewModel.selectCategory(insights.couldUseLoveArea!!.id) }
                    )
                }

                // 3. A small win
                if (insights.smallWinArea != null) {
                    InsightCard(
                        tagEmoji = "✨",
                        tagLabel = "A small win",
                        area = insights.smallWinArea!!,
                        caption = insights.smallWinText ?: "This has improved since last week.",
                        onClick = { viewModel.selectCategory(insights.smallWinArea!!.id) }
                    )
                }

                // Empty state if brand new
                if (insights.goingWellArea == null && insights.couldUseLoveArea == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(WarmCard)
                            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Check in for a few days to see patterns and insights unfold.",
                            fontSize = 15.sp,
                            color = MutedText
                        )
                    }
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

@Composable
private fun TimeRangeToggle(
    selectedRange: TimeRangeOption,
    onSelectRange: (TimeRangeOption) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCard)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val weekActive = (selectedRange == TimeRangeOption.THIS_WEEK)
        val monthActive = (selectedRange == TimeRangeOption.THIS_MONTH)

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (weekActive) DarkText else WarmCard)
                .clickable { onSelectRange(TimeRangeOption.THIS_WEEK) }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "This week",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (weekActive) WarmCream else DarkText
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (monthActive) DarkText else WarmCard)
                .clickable { onSelectRange(TimeRangeOption.THIS_MONTH) }
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "This month",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (monthActive) WarmCream else DarkText
            )
        }
    }
}

@Composable
private fun InsightCard(
    tagEmoji: String,
    tagLabel: String,
    area: LifeAreaEntity,
    caption: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WarmCard)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = tagEmoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tagLabel,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MutedText
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = area.iconEmoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = area.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = caption,
            fontSize = 15.sp,
            color = MutedText
        )
    }
}

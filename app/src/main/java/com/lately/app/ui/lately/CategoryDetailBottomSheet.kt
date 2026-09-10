package com.lately.app.ui.lately

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.data.model.GoalEntity
import com.lately.app.domain.model.CategoryWeeklyData
import com.lately.app.ui.components.WeeklyBarChart
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.PastelGreen
import com.lately.app.ui.theme.WarmCard
import com.lately.app.ui.theme.WarmCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailBottomSheet(
    data: CategoryWeeklyData,
    onDismiss: () -> Unit,
    onToggleGoal: (GoalEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val areaColor = try {
        Color(0xFF000000 or data.area.hexColor.removePrefix("#").toLong(16).toInt().toLong())
    } catch (e: Exception) {
        DarkText
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = data.area.iconEmoji, fontSize = 34.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = data.area.name,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(
                            text = "How it's been lately.",
                            fontSize = 15.sp,
                            color = MutedText
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Clean Weekly Bar Chart
            WeeklyBarChart(
                days = data.weeklyDays,
                barColor = areaColor
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Simple Summary Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(WarmCard)
                    .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = data.summaryText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.peakDayText,
                    fontSize = 15.sp,
                    color = MutedText
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Small Goal / Mindful Intention (PRD Section 14)
            Text(
                text = "Something to keep in mind",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkText
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (data.activeGoal != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(WarmCard)
                        .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
                        .clickable { onToggleGoal(data.activeGoal) }
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = data.activeGoal.what,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkText
                        )
                        Text(
                            text = data.activeGoal.howOften,
                            fontSize = 14.sp,
                            color = MutedText
                        )
                    }

                    // Check circle
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (data.activeGoal.isDone) PastelGreen else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (data.activeGoal.isDone) DarkText else LightBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (data.activeGoal.isDone) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Done",
                                tint = DarkText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(WarmCard)
                        .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Take a moment to appreciate this area today.",
                        fontSize = 15.sp,
                        color = MutedText
                    )
                }
            }
        }
    }
}

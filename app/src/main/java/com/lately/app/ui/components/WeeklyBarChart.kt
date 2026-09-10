package com.lately.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lately.app.domain.model.DayScore
import com.lately.app.ui.theme.DarkText
import com.lately.app.ui.theme.LightBorder
import com.lately.app.ui.theme.MutedText
import com.lately.app.ui.theme.SubtleGray

@Composable
fun WeeklyBarChart(
    days: List<DayScore>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { day ->
            val fraction = when (day.score) {
                1 -> 0.28f
                2 -> 0.50f
                3 -> 0.75f
                4 -> 1.00f
                else -> 0.08f // Soft minimal line if no data
            }

            val animatedHeight by animateFloatAsState(
                targetValue = fraction,
                animationSpec = tween(durationMillis = 600),
                label = "barHeight"
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.fillMaxHeight()
            ) {
                // The Bar Track & Fill
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Background track
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(SubtleGray.copy(alpha = 0.6f))
                    )
                    // Filled bar
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(animatedHeight)
                            .width(18.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (day.score != null) barColor else LightBorder)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Day Label (Mon, Tue...)
                Text(
                    text = day.dayAbbreviation.take(3),
                    fontSize = 13.sp,
                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (day.isToday) DarkText else MutedText
                )

                // Today indicator dot
                if (day.isToday) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(DarkText)
                    )
                } else {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

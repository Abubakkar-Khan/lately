package com.lately.app.ui.navigation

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun LatelyBottomBar(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onCheckInClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(34.dp))
                .background(WarmCard)
                .border(1.dp, LightBorder, RoundedCornerShape(34.dp))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Today
            NavTabItem(
                emoji = MainTab.Today.emoji,
                title = MainTab.Today.title,
                isSelected = (currentTab == MainTab.Today),
                onClick = { onTabSelected(MainTab.Today) }
            )

            // 2. Prominent Center Check-In Action
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(DarkText)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCheckInClicked
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "➕", fontSize = 14.sp)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Check in",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = WarmCream
                    )
                }
            }

            // 3. Lately (Insights)
            NavTabItem(
                emoji = MainTab.Lately.emoji,
                title = MainTab.Lately.title,
                isSelected = (currentTab == MainTab.Lately),
                onClick = { onTabSelected(MainTab.Lately) }
            )

            // 4. Me
            NavTabItem(
                emoji = MainTab.Me.emoji,
                title = MainTab.Me.title,
                isSelected = (currentTab == MainTab.Me),
                onClick = { onTabSelected(MainTab.Me) }
            )
        }
    }
}

@Composable
private fun NavTabItem(
    emoji: String,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) DarkText else MutedText
        )
    }
}

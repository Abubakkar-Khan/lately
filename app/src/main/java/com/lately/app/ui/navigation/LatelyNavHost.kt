package com.lately.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.ui.checkin.CheckInFlowScreen
import com.lately.app.ui.checkin.CheckInViewModel
import com.lately.app.ui.lately.LatelyInsightsScreen
import com.lately.app.ui.lately.LatelyViewModel
import com.lately.app.ui.onboarding.OnboardingFlow
import com.lately.app.ui.profile.ProfileScreen
import com.lately.app.ui.profile.ProfileViewModel
import com.lately.app.ui.today.TodayScreen
import com.lately.app.ui.today.TodayViewModel
import kotlinx.coroutines.launch

@Composable
fun LatelyNavHost(
    repository: LatelyRepository
) {
    val coroutineScope = rememberCoroutineScope()
    val user by repository.getUserFlow().collectAsState(initial = null)

    // Check onboarding status
    val isOnboarded = user?.isOnboarded == true

    var currentTab by remember { mutableStateOf<MainTab>(MainTab.Today) }
    var isCheckingIn by remember { mutableStateOf(false) }

    if (!isOnboarded) {
        OnboardingFlow(
            onComplete = { name, selectedIds ->
                coroutineScope.launch {
                    repository.completeOnboarding(name, selectedIds)
                }
            }
        )
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            // Main Tab Content
            when (currentTab) {
                is MainTab.Today -> {
                    val todayViewModel = remember(repository) { TodayViewModel(repository) }
                    TodayScreen(
                        viewModel = todayViewModel,
                        onStartCheckIn = { isCheckingIn = true }
                    )
                }
                is MainTab.Lately -> {
                    val latelyViewModel = remember(repository) { LatelyViewModel(repository) }
                    LatelyInsightsScreen(viewModel = latelyViewModel)
                }
                is MainTab.Me -> {
                    val profileViewModel = remember(repository) { ProfileViewModel(repository) }
                    ProfileScreen(viewModel = profileViewModel)
                }
                is MainTab.CheckIn -> {
                    // Handled via isCheckingIn
                }
            }

            // Bottom Navigation Bar
            LatelyBottomBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    if (tab is MainTab.CheckIn) {
                        isCheckingIn = true
                    } else {
                        currentTab = tab
                    }
                },
                onCheckInClicked = { isCheckingIn = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Full-screen Check-In Modal Flow
            AnimatedVisibility(
                visible = isCheckingIn,
                enter = slideInVertically { height -> height } + fadeIn(),
                exit = slideOutVertically { height -> height } + fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                val checkInViewModel = remember(repository) { CheckInViewModel(repository) }
                CheckInFlowScreen(
                    viewModel = checkInViewModel,
                    onClose = { isCheckingIn = false },
                    onFinished = {
                        isCheckingIn = false
                        currentTab = MainTab.Today
                    }
                )
            }
        }
    }
}

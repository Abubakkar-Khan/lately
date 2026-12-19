package com.lately.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lately.app.data.model.UserEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.Session
import com.lately.app.ui.checkin.CheckInFlowScreen
import com.lately.app.ui.checkin.CheckInViewModel
import com.lately.app.ui.lately.LatelyInsightsScreen
import com.lately.app.ui.lately.LatelyViewModel
import com.lately.app.ui.onboarding.OnboardingFlow
import com.lately.app.ui.profile.ProfileScreen
import com.lately.app.ui.profile.ProfileViewModel
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.today.TodayScreen
import com.lately.app.ui.today.TodayViewModel
import kotlinx.coroutines.launch

@Composable
fun LatelyNavHost(
    repository: LatelyRepository,
    session: Session
) {
    val scope = rememberCoroutineScope()
    val palette = Lately.palette
    val kind = when (session) {
        Session.Loading -> 0
        Session.SignedOut -> 1
        is Session.Ready -> 2
    }

    Crossfade(
        targetState = kind,
        animationSpec = Motion.enter(Motion.Standard),
        modifier = Modifier.fillMaxSize().background(palette.bg),
        label = "session"
    ) { current ->
        when (current) {
            0 -> Box(Modifier.fillMaxSize())
            1 -> OnboardingFlow(
                onComplete = { name, areas -> scope.launch { repository.createProfile(name, areas) } }
            )

            else -> (session as? Session.Ready)?.let { MainApp(repository, it.user) }
        }
    }
}

@Composable
private inline fun <reified VM : ViewModel> repoViewModel(
    key: String? = null,
    crossinline create: () -> VM
): VM = viewModel(key = key, factory = viewModelFactory { initializer { create() } })

@Composable
private fun MainApp(
    repository: LatelyRepository,
    user: UserEntity
) {
    val palette = Lately.palette
    var currentTab by rememberSaveable { mutableStateOf(MainTab.Today) }
    var checkingIn by rememberSaveable { mutableStateOf(false) }
    var checkInRun by rememberSaveable { mutableIntStateOf(0) }
    var saves by rememberSaveable { mutableIntStateOf(0) }
    var savedThisRun by rememberSaveable { mutableStateOf(false) }
    val shift = with(LocalDensity.current) { 14.dp.roundToPx() }

    BackHandler(enabled = !checkingIn && currentTab != MainTab.Today) { currentTab = MainTab.Today }

    Box(Modifier.fillMaxSize().background(palette.bg)) {
        AnimatedContent(
            targetState = currentTab,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                (fadeIn(Motion.enter(Motion.Enter, delay = 60)) + slideInVertically(Motion.enter(Motion.Enter, delay = 60)) { shift }) togetherWith
                    fadeOut(Motion.exit(140))
            },
            label = "tabs"
        ) { tab ->
            when (tab) {
                MainTab.Today -> {
                    val vm = repoViewModel { TodayViewModel(repository) }
                    TodayScreen(vm, user.name, celebrateKey = saves, onStartCheckIn = { checkInRun++; checkingIn = true })
                }

                MainTab.Lately -> {
                    val vm = repoViewModel { LatelyViewModel(repository) }
                    LatelyInsightsScreen(vm)
                }

                MainTab.You -> {
                    val vm = repoViewModel { ProfileViewModel(repository) }
                    ProfileScreen(vm, user)
                }
            }
        }

        LatelyBottomBar(
            currentTab = currentTab,
            onTabSelected = { currentTab = it },
            onCheckIn = { checkInRun++; checkingIn = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        AnimatedVisibility(
            visible = checkingIn,
            enter = fadeIn(Motion.enter(Motion.Enter)) + slideInVertically(Motion.enter(Motion.Enter)) { it / 6 },
            exit = fadeOut(Motion.exit(240)) + slideOutVertically(Motion.exit(260)) { it / 8 },
            modifier = Modifier.fillMaxSize()
        ) {
            val vm = repoViewModel(key = "checkin-$checkInRun") { CheckInViewModel(repository) }
            CheckInFlowScreen(
                vm,
                onClose = {
                    checkingIn = false
                    // The Today flower hops as the check-in slides away.
                    if (savedThisRun) { savedThisRun = false; saves++ }
                },
                onSaved = { savedThisRun = true }
            )
        }
    }
}

package com.lately.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lately.app.data.model.UserEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.Session
import com.lately.app.reminder.ReminderScheduler
import com.lately.app.ui.checkin.CheckInFlowScreen
import com.lately.app.ui.checkin.CheckInViewModel
import com.lately.app.ui.journal.JournalComposerScreen
import com.lately.app.ui.journal.JournalComposerViewModel
import com.lately.app.ui.journal.JournalDetailScreen
import com.lately.app.ui.journal.JournalScreen
import com.lately.app.ui.journal.JournalViewModel
import com.lately.app.ui.lately.LatelyInsightsScreen
import com.lately.app.ui.lately.LatelyViewModel
import com.lately.app.ui.lately.MoodCalendarScreen
import com.lately.app.ui.lately.MoodCalendarViewModel
import com.lately.app.ui.onboarding.OnboardingFlow
import com.lately.app.ui.profile.ProfileScreen
import com.lately.app.ui.profile.ProfileViewModel
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.today.TodayScreen
import com.lately.app.ui.today.TodayViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun LatelyNavHost(
    repository: LatelyRepository,
    session: Session,
    initialTheme: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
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
                initialTheme = initialTheme,
                onComplete = { user, areas ->
                    scope.launch {
                        repository.createProfile(user, areas)
                        ReminderScheduler.schedule(context.applicationContext, user.reminderPeriod, "", false)
                    }
                }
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
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { MainTab.entries.size }
    // Neighbouring pages are prepared first, the rest a moment later, so launch stays quick.
    var keepAlive by remember { mutableIntStateOf(1) }
    LaunchedEffect(Unit) {
        delay(900)
        keepAlive = 2
        delay(700)
        keepAlive = MainTab.entries.size
    }
    // Pages that open over the tabs, newest last. Each carries a "#n" so repeats stay separate.
    var stack by rememberSaveable { mutableStateOf(listOf<String>()) }
    var counter by rememberSaveable { mutableIntStateOf(0) }
    var showCreate by rememberSaveable { mutableStateOf(false) }
    var saves by rememberSaveable { mutableIntStateOf(0) }
    var savedThisRun by rememberSaveable { mutableStateOf(false) }

    fun push(route: Route) {
        counter++
        stack = stack + "${route.encode()}#$counter"
    }

    fun pop() {
        stack = stack.dropLast(1)
    }

    fun goTo(tab: MainTab) {
        scope.launch { pagerState.animateScrollToPage(tab.ordinal, animationSpec = Motion.soft()) }
    }

    BackHandler(enabled = stack.isEmpty() && pagerState.currentPage != MainTab.Today.ordinal) { goTo(MainTab.Today) }

    val journalVm = repoViewModel { JournalViewModel(repository) }

    Box(Modifier.fillMaxSize().background(palette.bg)) {
        if (com.lately.app.ui.theme.LocalUiStyle.current == com.lately.app.ui.theme.UiStyle.GLASS) {
            com.lately.app.ui.components.GlassBackdrop()
        }
        // All four pages stay composed, so swiping is smooth and each keeps its place.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = keepAlive,
            key = { it }
        ) { index ->
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        // Pages shrink a little as they slide away. No alpha: a full-page fade needs an offscreen layer.
                        val distance = ((pagerState.currentPage - index) + pagerState.currentPageOffsetFraction)
                            .absoluteValue.coerceIn(0f, 1f)
                        val s = 1f - 0.05f * distance
                        scaleX = s
                        scaleY = s
                    }
            ) {
                CompositionLocalProvider(LocalTabActive provides (pagerState.currentPage == index)) {
                    when (MainTab.entries[index]) {
                        MainTab.Today -> {
                            val vm = repoViewModel { TodayViewModel(repository) }
                            TodayScreen(
                                vm, user, celebrateKey = saves,
                                onStartCheckIn = { push(Route.CheckIn) },
                                onOpenLately = { goTo(MainTab.Lately) }
                            )
                        }

                        MainTab.Lately -> {
                            val vm = repoViewModel { LatelyViewModel(repository) }
                            LatelyInsightsScreen(vm, onOpenMoodCalendar = { push(Route.MoodCalendar) })
                        }

                        MainTab.Journal -> JournalScreen(
                            journalVm,
                            onNew = { push(Route.JournalEdit(0)) },
                            onOpen = { push(Route.JournalView(it)) }
                        )

                        MainTab.You -> {
                            val vm = repoViewModel { ProfileViewModel(repository) }
                            ProfileScreen(vm, user)
                        }
                    }
                }
            }
        }

        LatelyBottomBar(
            pagerState = pagerState,
            onTabSelected = ::goTo,
            onCreate = { showCreate = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        AnimatedContent(
            targetState = stack.lastOrNull(),
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (targetState != null) {
                    (fadeIn(Motion.enter(Motion.Enter)) + slideInVertically(Motion.enter(Motion.Enter)) { it / 8 } +
                        androidx.compose.animation.scaleIn(Motion.soft(), initialScale = 0.94f)) togetherWith
                        fadeOut(Motion.exit(160))
                } else {
                    fadeIn(snap()) togetherWith (fadeOut(Motion.exit(240)) + slideOutVertically(Motion.exit(260)) { it / 10 })
                }.apply { targetContentZIndex = if (targetState != null) 1f else -1f }
            },
            label = "overlay"
        ) { encoded ->
            if (encoded != null) {
                when (val route = Route.decode(encoded)) {
                    Route.CheckIn -> {
                        val vm = repoViewModel(key = encoded) { CheckInViewModel(repository) }
                        CheckInFlowScreen(
                            vm,
                            onClose = {
                                pop()
                                // The Today flower hops as the check-in slides away.
                                if (savedThisRun) {
                                    savedThisRun = false
                                    saves++
                                    goTo(MainTab.Today)
                                }
                            },
                            onSaved = { savedThisRun = true }
                        )
                    }

                    Route.MoodCalendar -> {
                        val vm = repoViewModel { MoodCalendarViewModel(repository) }
                        MoodCalendarScreen(vm, onBack = ::pop)
                    }

                    is Route.JournalEdit -> {
                        val vm = repoViewModel(key = encoded) { JournalComposerViewModel(repository, route.id) }
                        JournalComposerScreen(vm, isNew = route.id == 0L, onClose = ::pop)
                    }

                    is Route.JournalView -> JournalDetailScreen(
                        journalVm, route.id, onBack = ::pop, onEdit = { push(Route.JournalEdit(route.id)) }
                    )

                    null -> Unit
                }
            }
        }
    }

    if (showCreate) {
        QuickCreateSheet(
            onDismiss = { showCreate = false },
            onCheckIn = { showCreate = false; push(Route.CheckIn) },
            onJournal = { showCreate = false; push(Route.JournalEdit(0)) }
        )
    }
}
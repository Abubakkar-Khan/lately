package com.lately.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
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
import com.lately.app.ui.memories.MemoriesScreen
import com.lately.app.ui.memories.MemoriesViewModel
import com.lately.app.ui.memories.MemoryDetailScreen
import com.lately.app.ui.memories.MemoryEditorScreen
import com.lately.app.ui.memories.MemoryEditorViewModel
import com.lately.app.ui.onboarding.OnboardingFlow
import com.lately.app.ui.profile.ProfileScreen
import com.lately.app.ui.profile.ProfileViewModel
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.today.TodayScreen
import com.lately.app.ui.today.TodayViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    var tab by rememberSaveable { mutableStateOf(MainTab.Today) }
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

    // Tabs are composed once and then kept, so switching is only a fade, and each keeps its scroll
    // position and its animations. The rest are warmed up one at a time right after launch.
    var visited by remember { mutableStateOf(setOf(MainTab.Today)) }
    LaunchedEffect(Unit) {
        delay(800)
        MainTab.entries.forEach {
            if (it !in visited) {
                visited = visited + it
                delay(300)
            }
        }
    }
    LaunchedEffect(tab) { if (tab !in visited) visited = visited + tab }

    BackHandler(enabled = stack.isEmpty() && tab != MainTab.Today) { tab = MainTab.Today }

    val journalVm = repoViewModel { JournalViewModel(repository) }
    val memoriesVm = repoViewModel { MemoriesViewModel(repository) }

    Box(Modifier.fillMaxSize().background(palette.bg)) {
        MainTab.entries.forEach { t ->
            if (t in visited) {
                TabHost(visible = t == tab) {
                    when (t) {
                        MainTab.Today -> {
                            val vm = repoViewModel { TodayViewModel(repository) }
                            TodayScreen(
                                vm, user, celebrateKey = saves,
                                onStartCheckIn = { push(Route.CheckIn) },
                                onOpenLately = { push(Route.Lately) }
                            )
                        }

                        MainTab.Journal -> JournalScreen(
                            journalVm,
                            onNew = { push(Route.JournalEdit(0)) },
                            onOpen = { push(Route.JournalView(it)) }
                        )

                        MainTab.Memories -> MemoriesScreen(
                            memoriesVm,
                            onNew = { push(Route.MemoryEdit(0)) },
                            onOpen = { push(Route.MemoryView(it)) }
                        )

                        MainTab.You -> {
                            val vm = repoViewModel { ProfileViewModel(repository) }
                            ProfileScreen(vm, user, onOpenLately = { push(Route.Lately) })
                        }
                    }
                }
            }
        }

        LatelyBottomBar(
            currentTab = tab,
            onTabSelected = { tab = it },
            onCreate = { showCreate = true },
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        AnimatedContent(
            targetState = stack.lastOrNull(),
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (targetState != null) {
                    (fadeIn(Motion.enter(Motion.Enter)) + slideInVertically(Motion.enter(Motion.Enter)) { it / 8 }) togetherWith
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
                                    tab = MainTab.Today
                                }
                            },
                            onSaved = { savedThisRun = true }
                        )
                    }

                    Route.Lately -> {
                        val vm = repoViewModel { LatelyViewModel(repository) }
                        LatelyInsightsScreen(vm, onBack = ::pop)
                    }

                    is Route.JournalEdit -> {
                        val vm = repoViewModel(key = encoded) { JournalComposerViewModel(repository, route.id) }
                        JournalComposerScreen(vm, isNew = route.id == 0L, onClose = ::pop)
                    }

                    is Route.JournalView -> JournalDetailScreen(
                        journalVm, route.id, onBack = ::pop, onEdit = { push(Route.JournalEdit(route.id)) }
                    )

                    is Route.MemoryEdit -> {
                        val vm = repoViewModel(key = encoded) { MemoryEditorViewModel(repository, route.id) }
                        MemoryEditorScreen(vm, isNew = route.id == 0L, onClose = ::pop)
                    }

                    is Route.MemoryView -> MemoryDetailScreen(
                        memoriesVm, route.id, onBack = ::pop, onEdit = { push(Route.MemoryEdit(route.id)) }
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
            onJournal = { showCreate = false; push(Route.JournalEdit(0)) },
            onMemory = { showCreate = false; push(Route.MemoryEdit(0)) }
        )
    }
}

/**
 * Keeps a tab composed while it is hidden. A hidden tab is not placed, so it costs nothing to
 * draw and cannot be touched; fading in and out is the only work a tab switch does.
 */
@Composable
private fun TabHost(visible: Boolean, content: @Composable () -> Unit) {
    val motion = rememberMotionEnabled()
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (!motion) snap() else if (visible) Motion.enter(Motion.Enter, delay = 40) else Motion.exit(140),
        label = "tabAlpha"
    )
    val shift = with(LocalDensity.current) { 14.dp.toPx() }
    Box(
        Modifier
            .fillMaxSize()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    if (visible || alpha > 0.01f) placeable.place(0, 0)
                }
            }
            .graphicsLayer {
                this.alpha = alpha
                translationY = (1f - alpha) * shift
            }
            .then(
                if (visible) Modifier else Modifier
                    .pointerInput(Unit) {
                        // While a tab fades out it must not catch taps meant for the next one.
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                        }
                    }
                    .clearAndSetSemantics { }
            )
    ) {
        CompositionLocalProvider(LocalTabActive provides visible, content = content)
    }
}

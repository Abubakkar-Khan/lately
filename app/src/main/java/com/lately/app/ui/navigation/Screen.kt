package com.lately.app.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    object CheckInFlow : Screen("check_in_flow")
}

sealed class MainTab(val route: String, val title: String, val emoji: String) {
    object Today : MainTab("today", "Today", "🏠")
    object CheckIn : MainTab("checkin_trigger", "Check In", "➕")
    object Lately : MainTab("lately", "Lately", "📊")
    object Me : MainTab("me", "Me", "👤")
}

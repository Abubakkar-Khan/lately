package com.lately.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.lately.app.domain.model.Session
import com.lately.app.ui.navigation.LatelyNavHost
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.LatelyTheme
import com.lately.app.ui.theme.flowerLook

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as LatelyApplication).repository
        // The last theme is cached so Light users don't see a dark frame while the profile loads.
        val prefs = getSharedPreferences("lately", MODE_PRIVATE)
        setContent {
            val session by repository.sessionFlow().collectAsState(initial = Session.Loading)
            val user = (session as? Session.Ready)?.user
            val cachedTheme = prefs.getString("theme", "DARK") ?: "DARK"
            val themeMode = user?.themeMode ?: cachedTheme
            LaunchedEffect(user?.themeMode) { user?.themeMode?.let { prefs.edit().putString("theme", it).apply() } }

            val appPrefs = (application as LatelyApplication).prefs
            com.lately.app.ui.theme.Motion.intensity = appPrefs.float(com.lately.app.ui.theme.Motion.INTENSITY_KEY, 1f)
            LatelyTheme(
                themeMode = themeMode,
                accent = user?.accent ?: "AUTO",
                textScale = user?.textScale ?: 1f,
                reduceMotion = user?.reduceMotion ?: false,
                haptics = user?.haptics ?: false,
                look = user?.flowerLook() ?: FlowerLook.Default,
                uiStyle = com.lately.app.ui.theme.UiStyle.from(appPrefs.string(com.lately.app.ui.theme.UiStyle.KEY, "FLAT")),
                gradients = appPrefs.bool(com.lately.app.ui.theme.UiStyle.GRADIENT_KEY, false),
                font = com.lately.app.ui.theme.AppFont.from(appPrefs.string(com.lately.app.ui.theme.AppFont.KEY, "NUNITO"))
            ) {
                CompositionLocalProvider(
                    com.lately.app.data.LocalAppPrefs provides (application as LatelyApplication).prefs,
                    com.lately.app.data.LocalGame provides (application as LatelyApplication).game
                ) {
                    LatelyNavHost(repository = repository, session = session, initialTheme = cachedTheme)
                }
            }
        }
    }
}

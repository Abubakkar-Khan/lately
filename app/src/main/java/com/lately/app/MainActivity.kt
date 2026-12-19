package com.lately.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.lately.app.domain.model.Session
import com.lately.app.ui.navigation.LatelyNavHost
import com.lately.app.ui.theme.LatelyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as LatelyApplication).repository
        // The last theme is cached so Light users don't see a dark frame while the profile loads.
        val prefs = getSharedPreferences("lately", MODE_PRIVATE)
        setContent {
            val session by repository.sessionFlow().collectAsState(initial = Session.Loading)
            val themeMode = (session as? Session.Ready)?.user?.themeMode ?: prefs.getString("theme", "DARK")!!
            LaunchedEffect(themeMode) { prefs.edit().putString("theme", themeMode).apply() }
            LatelyTheme(themeMode = themeMode) {
                LatelyNavHost(repository = repository, session = session)
            }
        }
    }
}

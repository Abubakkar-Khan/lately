package com.lately.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.lately.app.ui.navigation.LatelyNavHost
import com.lately.app.ui.theme.LatelyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LatelyApplication
        val repository = app.repository

        setContent {
            LatelyTheme {
                LatelyNavHost(repository = repository)
            }
        }
    }
}

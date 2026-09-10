package com.lately.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = DarkText,
    onPrimary = WarmCream,
    primaryContainer = SubtleGray,
    onPrimaryContainer = DarkText,
    secondary = PastelYellow,
    onSecondary = DarkText,
    background = WarmCream,
    onBackground = DarkText,
    surface = WarmSurface,
    onSurface = DarkText,
    surfaceVariant = WarmCard,
    onSurfaceVariant = MutedText,
    outline = LightBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = LightText,
    onPrimary = DarkText,
    primaryContainer = DarkCard,
    onPrimaryContainer = LightText,
    secondary = PastelYellow,
    onSecondary = DarkText,
    background = DarkBackground,
    onBackground = LightText,
    surface = DarkSurface,
    onSurface = LightText,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder
)

@Composable
fun LatelyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

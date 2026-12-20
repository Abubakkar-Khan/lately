package com.lately.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

val LocalPalette = staticCompositionLocalOf { BlackPalette }
val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalHapticsEnabled = staticCompositionLocalOf { false }

/** Access to the current palette: `Lately.palette.ink`. */
object Lately {
    val palette: LatelyPalette
        @Composable @ReadOnlyComposable get() = LocalPalette.current
}

@Composable
fun LatelyTheme(
    themeMode: String = "DARK",
    accent: String = "AUTO",
    textScale: Float = 1f,
    reduceMotion: Boolean = false,
    haptics: Boolean = false,
    look: FlowerLook = FlowerLook.Default,
    uiStyle: UiStyle = UiStyle.FLAT,
    gradients: Boolean = false,
    font: AppFont = AppFont.NUNITO,
    content: @Composable () -> Unit
) {
    val resolved = if (themeMode == "AUTO") (if (isSystemInDarkTheme()) "DARK" else "LIGHT") else themeMode
    val basePalette = paletteFor(resolved)
    val palette = if (accent.startsWith("#")) {
        val c = com.lately.app.domain.model.parseHexColor(accent)
        basePalette.copy(accent = c, onAccent = if (c.luminance() > 0.4f) androidx.compose.ui.graphics.Color(0xFF15170B) else androidx.compose.ui.graphics.Color.White)
    } else basePalette.withAccent(accentFor(accent))

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent, onPrimary = palette.onAccent,
            background = palette.bg, onBackground = palette.ink,
            surface = palette.surface, onSurface = palette.ink,
            surfaceVariant = palette.surfaceHigh, onSurfaceVariant = palette.inkSoft,
            outline = palette.line
        )
    } else {
        lightColorScheme(
            primary = palette.accent, onPrimary = palette.onAccent,
            background = palette.bg, onBackground = palette.ink,
            surface = palette.surface, onSurface = palette.ink,
            surfaceVariant = palette.surfaceHigh, onSurfaceVariant = palette.inkSoft,
            outline = palette.line
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = palette.bg.toArgb()
                window.navigationBarColor = palette.bg.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !palette.isDark
                controller.isAppearanceLightNavigationBars = !palette.isDark
            }
        }
    }

    // The in-app text size multiplies the system font scale, so both settings are respected.
    val base = LocalDensity.current
    val density = Density(base.density, base.fontScale * textScale)

    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalReduceMotion provides reduceMotion,
        LocalHapticsEnabled provides haptics,
        LocalFlowerLook provides look,
        LocalUiStyle provides uiStyle,
        LocalGradients provides gradients,
        LocalDensity provides density
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = remember(font) { typographyFor(font) }) {
            Surface(color = palette.bg, contentColor = palette.ink, content = content)
        }
    }
}

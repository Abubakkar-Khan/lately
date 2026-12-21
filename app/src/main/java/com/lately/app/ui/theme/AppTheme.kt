package com.lately.app.ui.theme

import androidx.compose.runtime.Composable
import com.lately.app.data.AppPrefs
import com.lately.app.data.model.UserEntity

/**
 * The app's theme built from the saved profile and settings. Used by the main screen and by the
 * full-screen reminder, so both always look the same. [cachedTheme] covers the moment before the
 * profile has loaded.
 */
@Composable
fun AppTheme(user: UserEntity?, prefs: AppPrefs, cachedTheme: String, content: @Composable () -> Unit) {
    Motion.intensity = prefs.float(Motion.INTENSITY_KEY, 1f)
    LatelyTheme(
        themeMode = user?.themeMode ?: cachedTheme,
        accent = user?.accent ?: "AUTO",
        textScale = user?.textScale ?: 1f,
        reduceMotion = user?.reduceMotion ?: false,
        haptics = user?.haptics ?: false,
        look = user?.flowerLook() ?: FlowerLook.Default,
        uiStyle = UiStyle.from(prefs.string(UiStyle.KEY, "FLAT")),
        font = AppFont.from(prefs.string(AppFont.KEY, "NUNITO")),
        content = content
    )
}
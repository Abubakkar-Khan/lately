package com.lately.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Small, cosmetic app settings (sky on/off, fonts, styles, custom palettes...).
 * Backed by SharedPreferences and observable from Compose: reading a value inside a composable
 * recomposes it when the value changes. Check-ins and anything with history live in Room instead.
 */
class AppPrefs(context: Context) {
    private val sp: SharedPreferences = context.applicationContext.getSharedPreferences("lately_prefs", Context.MODE_PRIVATE)
    private val values = mutableStateMapOf<String, String>().apply {
        sp.all.forEach { (k, v) -> if (v != null) put(k, v.toString()) }
    }

    fun string(key: String, default: String): String = values[key] ?: default
    fun bool(key: String, default: Boolean): Boolean = values[key]?.toBooleanStrictOrNull() ?: default
    fun int(key: String, default: Int): Int = values[key]?.toIntOrNull() ?: default
    fun float(key: String, default: Float): Float = values[key]?.toFloatOrNull() ?: default

    fun set(key: String, value: Any) {
        val text = value.toString()
        values[key] = text
        sp.edit().putString(key, text).apply()
    }

    /** Every stored setting, for backups. */
    fun snapshot(): Map<String, String> = values.toMap()

    fun restore(map: Map<String, String>) {
        map.forEach { (k, v) -> set(k, v) }
    }

    fun clear() {
        values.clear()
        sp.edit().clear().apply()
    }

    companion object Keys {
        const val SHOW_SKY = "showSky"
    }
}

val LocalAppPrefs = staticCompositionLocalOf<AppPrefs?> { null }

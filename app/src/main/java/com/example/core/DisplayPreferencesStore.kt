package com.example.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val id: String, val label: String) {
    DARK("DARK", "Gelap (Baku)"),
    LIGHT("LIGHT", "Terang"),
    SYSTEM("SYSTEM", "Ikut Sistem");

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DARK
    }
}

enum class AppFontScale(val id: String, val label: String, val multiplier: Float) {
    NORMAL("NORMAL", "Normal", 1.0f),
    LARGE("LARGE", "Besar", 1.12f),
    EXTRA("EXTRA", "Ekstra Besar", 1.24f);

    companion object {
        fun fromId(id: String?): AppFontScale =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NORMAL
    }
}

data class DisplaySettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val fontScale: AppFontScale = AppFontScale.NORMAL
)

/**
 * Preferensi tampilan lintas perangkat (Mode Gelap/Terang/Sistem & Skala Font Bacaan).
 * Default: Gelap (Biru Tinta Akademik) agar tampilan seragam di semua ponsel, tablet & web.
 */
object DisplayPreferencesStore {
    const val PREFS_NAME = "siadmin_display_prefs"
    const val KEY_THEME_MODE = "theme_mode"
    const val KEY_FONT_SCALE = "font_scale"

    private val _state = MutableStateFlow(DisplaySettings())
    val state: StateFlow<DisplaySettings> = _state.asStateFlow()

    fun init(context: Context): DisplaySettings {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val settings = DisplaySettings(
            themeMode = AppThemeMode.fromId(sp.getString(KEY_THEME_MODE, AppThemeMode.DARK.id)),
            fontScale = AppFontScale.fromId(sp.getString(KEY_FONT_SCALE, AppFontScale.NORMAL.id))
        )
        _state.value = settings
        return settings
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_MODE, mode.id)
            .apply()
        _state.value = _state.value.copy(themeMode = mode)
    }

    fun setFontScale(context: Context, scale: AppFontScale) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FONT_SCALE, scale.id)
            .apply()
        _state.value = _state.value.copy(fontScale = scale)
    }
}

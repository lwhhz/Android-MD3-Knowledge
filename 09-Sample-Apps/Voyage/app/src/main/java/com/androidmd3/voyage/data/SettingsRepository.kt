package com.androidmd3.voyage.data

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode(val label: String) {
    System("跟随系统"),
    Light("浅色"),
    Dark("深色"),
}

data class VoyageSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val expressiveMotion: Boolean = true,
    val simulateFailure: Boolean = false,
)

/** 外观偏好与演示开关。SharedPreferences 持久化。 */
class SettingsRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<VoyageSettings> = _settings.asStateFlow()

    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }

    fun setDynamicColor(enabled: Boolean) = update { it.copy(dynamicColor = enabled) }

    fun setExpressiveMotion(enabled: Boolean) = update { it.copy(expressiveMotion = enabled) }

    fun setSimulateFailure(enabled: Boolean) = update { it.copy(simulateFailure = enabled) }

    fun resetAppearance() = update {
        it.copy(themeMode = ThemeMode.System, dynamicColor = true, expressiveMotion = true)
    }

    private fun update(transform: (VoyageSettings) -> VoyageSettings) {
        val next = transform(_settings.value)
        _settings.update { next }
        prefs.edit {
            putString(KEY_THEME, next.themeMode.name)
            putBoolean(KEY_DYNAMIC, next.dynamicColor)
            putBoolean(KEY_MOTION, next.expressiveMotion)
            putBoolean(KEY_FAILURE, next.simulateFailure)
        }
    }

    private fun load(): VoyageSettings = VoyageSettings(
        themeMode = runCatching {
            ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.System.name)!!)
        }.getOrDefault(ThemeMode.System),
        dynamicColor = prefs.getBoolean(KEY_DYNAMIC, true),
        expressiveMotion = prefs.getBoolean(KEY_MOTION, true),
        simulateFailure = prefs.getBoolean(KEY_FAILURE, false),
    )

    private companion object {
        const val PREFS = "voyage_settings"
        const val KEY_THEME = "theme_mode"
        const val KEY_DYNAMIC = "dynamic_color"
        const val KEY_MOTION = "expressive_motion"
        const val KEY_FAILURE = "simulate_failure"
    }
}

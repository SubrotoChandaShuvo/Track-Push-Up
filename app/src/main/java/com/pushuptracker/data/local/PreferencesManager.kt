package com.pushuptracker.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _customQuickIncrement = MutableStateFlow(loadCustomIncrement())
    val customQuickIncrement: StateFlow<Int> = _customQuickIncrement.asStateFlow()

    // Defaults to Night (Dark Gym) mode for the bold athletic vibe
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean(KEY_IS_DARK_MODE, true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private fun loadCustomIncrement(): Int {
        return prefs.getInt(KEY_CUSTOM_QUICK_INCREMENT, DEFAULT_CUSTOM_INCREMENT)
            .coerceIn(1, 1000)
    }

    fun setCustomQuickIncrement(value: Int) {
        val sanitized = value.coerceIn(1, 1000)
        prefs.edit().putInt(KEY_CUSTOM_QUICK_INCREMENT, sanitized).apply()
        _customQuickIncrement.value = sanitized
    }

    fun setDarkMode(dark: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK_MODE, dark).apply()
        _isDarkMode.value = dark
    }

    fun toggleDarkMode() {
        setDarkMode(!_isDarkMode.value)
    }

    companion object {
        private const val PREFS_NAME = "push_up_tracker_prefs"
        private const val KEY_CUSTOM_QUICK_INCREMENT = "custom_quick_increment"
        private const val KEY_IS_DARK_MODE = "is_dark_mode"
        const val DEFAULT_CUSTOM_INCREMENT = 15
    }
}

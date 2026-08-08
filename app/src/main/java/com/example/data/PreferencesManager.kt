package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode {
    SYSTEM, DARK, LIGHT
}

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val soundEnabled: Boolean = true,
    val toneFrequencyHz: Int = 800,
    val vibrationEnabled: Boolean = true,
    val dotSpeedMs: Long = 100L,
    val flashSpeedMs: Long = 150L,
    val onboardingCompleted: Boolean = false
)

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("morse_studio_prefs", Context.MODE_PRIVATE)

    private val _userPreferences = MutableStateFlow(loadPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private fun loadPreferences(): UserPreferences {
        val themeStr = prefs.getString("theme_mode", AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
        val themeMode = try { AppThemeMode.valueOf(themeStr) } catch (e: Exception) { AppThemeMode.SYSTEM }
        val sound = prefs.getBoolean("sound_enabled", true)
        val freq = prefs.getInt("tone_freq", 800)
        val vib = prefs.getBoolean("vibration_enabled", true)
        val speed = prefs.getLong("dot_speed", 100L)
        val flashSpeed = prefs.getLong("flash_speed", 150L)
        val onboarding = prefs.getBoolean("onboarding_completed", false)

        return UserPreferences(
            themeMode = themeMode,
            soundEnabled = sound,
            toneFrequencyHz = freq,
            vibrationEnabled = vib,
            dotSpeedMs = speed,
            flashSpeedMs = flashSpeed,
            onboardingCompleted = onboarding
        )
    }

    fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit().putBoolean("onboarding_completed", completed).apply()
        _userPreferences.value = _userPreferences.value.copy(onboardingCompleted = completed)
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _userPreferences.value = _userPreferences.value.copy(themeMode = mode)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sound_enabled", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(soundEnabled = enabled)
    }

    fun setToneFrequency(frequencyHz: Int) {
        prefs.edit().putInt("tone_freq", frequencyHz).apply()
        _userPreferences.value = _userPreferences.value.copy(toneFrequencyHz = frequencyHz)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("vibration_enabled", enabled).apply()
        _userPreferences.value = _userPreferences.value.copy(vibrationEnabled = enabled)
    }

    fun setDotSpeedMs(speedMs: Long) {
        prefs.edit().putLong("dot_speed", speedMs).apply()
        _userPreferences.value = _userPreferences.value.copy(dotSpeedMs = speedMs)
    }

    fun setFlashSpeedMs(speedMs: Long) {
        prefs.edit().putLong("flash_speed", speedMs).apply()
        _userPreferences.value = _userPreferences.value.copy(flashSpeedMs = speedMs)
    }
}

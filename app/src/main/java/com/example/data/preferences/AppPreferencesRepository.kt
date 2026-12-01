package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.NovaThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_ai_prefs")

data class AppPreferences(
    val themeMode: NovaThemeMode = NovaThemeMode.DARK,
    val dynamicColorEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferencesFlow: Flow<AppPreferences> = context.novaDataStore.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: NovaThemeMode.DARK.name
        val themeMode = NovaThemeMode.entries.find { it.name == modeName } ?: NovaThemeMode.DARK
        AppPreferences(
            themeMode = themeMode,
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false
        )
    }

    suspend fun setThemeMode(mode: NovaThemeMode) {
        context.novaDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.novaDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.novaDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }
}

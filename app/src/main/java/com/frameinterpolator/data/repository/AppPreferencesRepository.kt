package com.frameinterpolator.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ThemeMode
import com.frameinterpolator.presentation.theme.AppColorScheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "frameforge_preferences")

class AppPreferencesRepository(
    private val context: Context
) {
    val preferences: Flow<AppPreferences> = context.appPreferencesDataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { prefs ->
            AppPreferences(
                defaultQuality = prefs[DEFAULT_QUALITY_KEY]
                    ?.let(ProcessingConfig.QualityPreset::valueOf)
                    ?: AppPreferences().defaultQuality,
                notifyOnCompletion = prefs[NOTIFY_ON_COMPLETION_KEY] ?: true,
                rememberLastSelections = prefs[REMEMBER_LAST_SELECTIONS_KEY] ?: true,
                enableDetailedDiagnostics = prefs[DETAILED_DIAGNOSTICS_KEY] ?: true,
                themeMode = prefs[THEME_MODE_KEY]
                    ?.let(ThemeMode::valueOf)
                    ?: AppPreferences().themeMode,
                colorScheme = prefs[COLOR_SCHEME_KEY]
                    ?.let(AppColorScheme::valueOf)
                    ?: AppPreferences().colorScheme,
                dynamicColors = prefs[DYNAMIC_COLORS_KEY] ?: false,
                keepScreenOn = prefs[KEEP_SCREEN_ON_KEY] ?: true,
                stripMetadata = prefs[STRIP_METADATA_KEY] ?: false,
                autoShareOnComplete = prefs[AUTO_SHARE_KEY] ?: false,
                vibrateOnCompletion = prefs[VIBRATE_KEY] ?: true,
                hasSeenOnboarding = prefs[HAS_SEEN_ONBOARDING_KEY] ?: false
            )
        }

    suspend fun updateAutoShareOnComplete(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[AUTO_SHARE_KEY] = enabled
        }
    }

    suspend fun updateVibrateOnCompletion(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[VIBRATE_KEY] = enabled
        }
    }

    suspend fun updateDynamicColors(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[DYNAMIC_COLORS_KEY] = enabled
        }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[KEEP_SCREEN_ON_KEY] = enabled
        }
    }

    suspend fun updateStripMetadata(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[STRIP_METADATA_KEY] = enabled
        }
    }

    suspend fun updateDefaultQuality(quality: ProcessingConfig.QualityPreset) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[DEFAULT_QUALITY_KEY] = quality.name
        }
    }

    suspend fun updateNotifyOnCompletion(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[NOTIFY_ON_COMPLETION_KEY] = enabled
        }
    }

    suspend fun updateRememberLastSelections(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[REMEMBER_LAST_SELECTIONS_KEY] = enabled
        }
    }

    suspend fun updateDetailedDiagnostics(enabled: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[DETAILED_DIAGNOSTICS_KEY] = enabled
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[THEME_MODE_KEY] = themeMode.name
        }
    }

    suspend fun updateColorScheme(colorScheme: AppColorScheme) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[COLOR_SCHEME_KEY] = colorScheme.name
        }
    }

    suspend fun clearPreferences() {
        context.appPreferencesDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    suspend fun updateHasSeenOnboarding(seen: Boolean) {
        context.appPreferencesDataStore.edit { prefs ->
            prefs[HAS_SEEN_ONBOARDING_KEY] = seen
        }
    }

    private companion object {
        val DEFAULT_QUALITY_KEY = stringPreferencesKey("default_quality")
        val NOTIFY_ON_COMPLETION_KEY = booleanPreferencesKey("notify_on_completion")
        val REMEMBER_LAST_SELECTIONS_KEY = booleanPreferencesKey("remember_last_selections")
        val DETAILED_DIAGNOSTICS_KEY = booleanPreferencesKey("enable_detailed_diagnostics")
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")
        val DYNAMIC_COLORS_KEY = booleanPreferencesKey("dynamic_colors")
        val KEEP_SCREEN_ON_KEY = booleanPreferencesKey("keep_screen_on")
        val STRIP_METADATA_KEY = booleanPreferencesKey("strip_metadata")
        val AUTO_SHARE_KEY = booleanPreferencesKey("auto_share_on_complete")
        val VIBRATE_KEY = booleanPreferencesKey("vibrate_on_completion")
        val HAS_SEEN_ONBOARDING_KEY = booleanPreferencesKey("has_seen_onboarding")
    }
}

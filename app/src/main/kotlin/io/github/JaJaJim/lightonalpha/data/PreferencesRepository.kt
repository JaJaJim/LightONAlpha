package io.github.JaJaJim.lightonalpha.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "light_on_alpha_prefs")

class PreferencesRepository(private val context: Context) {

    companion object {
        val KEY_PRIMARY_MODE = stringPreferencesKey("primary_mode")
        val KEY_SECONDARY_MODE = stringPreferencesKey("secondary_mode")
        val KEY_OFF_MODE = stringPreferencesKey("off_mode")
        val KEY_SPEED_THRESHOLD = doublePreferencesKey("speed_threshold")
        val KEY_G_BRAKE_SENSITIVITY = doublePreferencesKey("g_brake_sensitivity")
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_SPEED_ADAPTIVE_ENABLED = booleanPreferencesKey("speed_adaptive_enabled")
        val KEY_BRAKE_LIGHT_ENABLED = booleanPreferencesKey("brake_light_enabled")
    }

    val primaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_MODE] ?: "PRIMARY_ON"
    }

    val secondaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECONDARY_MODE] ?: "SECONDARY_ON"
    }

    val speedThreshold: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_SPEED_THRESHOLD] ?: 25.0
    }

    val gBrakeSensitivity: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_G_BRAKE_SENSITIVITY] ?: 0.3
    }

    val displayName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DISPLAY_NAME] ?: "XCADEY Light"
    }

    val speedAdaptiveEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SPEED_ADAPTIVE_ENABLED] ?: true
    }

    val brakeLightEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_BRAKE_LIGHT_ENABLED] ?: true
    }

    suspend fun setPrimaryMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_PRIMARY_MODE] = mode }
    }

    suspend fun setSecondaryMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_SECONDARY_MODE] = mode }
    }

    suspend fun setSpeedThreshold(threshold: Double) {
        context.dataStore.edit { prefs -> prefs[KEY_SPEED_THRESHOLD] = threshold }
    }

    suspend fun setGBrakeSensitivity(sensitivity: Double) {
        context.dataStore.edit { prefs -> prefs[KEY_G_BRAKE_SENSITIVITY] = sensitivity }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { prefs -> prefs[KEY_DISPLAY_NAME] = name }
    }

    suspend fun setSpeedAdaptiveEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_SPEED_ADAPTIVE_ENABLED] = enabled }
    }

    suspend fun setBrakeLightEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_BRAKE_LIGHT_ENABLED] = enabled }
    }
}

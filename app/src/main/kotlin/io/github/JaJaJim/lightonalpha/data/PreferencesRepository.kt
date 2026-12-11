package io.github.JaJaJim.lightonalpha.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "light_on_alpha_prefs")

class PreferencesRepository(private val context: Context) {

    companion object {
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_MAC_ADDRESS = stringPreferencesKey("mac_address")
        val KEY_PRIMARY_MODE = stringPreferencesKey("primary_mode")
        val KEY_PRIMARY_BRIGHTNESS = intPreferencesKey("primary_brightness")
        val KEY_AUTO_SLEEP_MINUTES = intPreferencesKey("auto_sleep_minutes")
    }

    val displayName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DISPLAY_NAME] ?: "iGPSPORT Light"
    }

    val macAddress: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_MAC_ADDRESS] ?: ""
    }

    val primaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_MODE] ?: "HIGH"
    }

    val primaryBrightness: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_BRIGHTNESS] ?: 100
    }

    val autoSleepMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_SLEEP_MINUTES] ?: 2
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { prefs -> prefs[KEY_DISPLAY_NAME] = name }
    }

    suspend fun setMacAddress(mac: String) {
        context.dataStore.edit { prefs -> prefs[KEY_MAC_ADDRESS] = mac }
    }

    suspend fun setPrimaryMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_PRIMARY_MODE] = mode }
    }

    suspend fun setPrimaryBrightness(brightness: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_PRIMARY_BRIGHTNESS] = brightness }
    }

    suspend fun setAutoSleepMinutes(minutes: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_AUTO_SLEEP_MINUTES] = minutes }
    }
}

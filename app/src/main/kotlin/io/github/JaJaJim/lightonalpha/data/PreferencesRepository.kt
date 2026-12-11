package io.github.JaJaJim.lightonalpha.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "light_on_alpha_prefs")

class PreferencesRepository(private val context: Context) {

    companion object {
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_MAC_ADDRESS = stringPreferencesKey("mac_address")
        val KEY_BLE_BRAND = stringPreferencesKey("ble_brand")
        val KEY_PRIMARY_MODE = stringPreferencesKey("primary_mode")
        val KEY_SECONDARY_MODE = stringPreferencesKey("secondary_mode")
        val KEY_PRIMARY_BRIGHTNESS = intPreferencesKey("primary_brightness")
        val KEY_SECONDARY_BRIGHTNESS = intPreferencesKey("secondary_brightness")
        val KEY_AUTO_SLEEP_MINUTES = intPreferencesKey("auto_sleep_minutes")
        val KEY_SPEED_THRESHOLD = doublePreferencesKey("speed_threshold")
        val KEY_G_BRAKE_SENSITIVITY = doublePreferencesKey("g_brake_sensitivity")
        val KEY_SPEED_ADAPTIVE_ENABLED = booleanPreferencesKey("speed_adaptive_enabled")
        val KEY_BRAKE_LIGHT_ENABLED = booleanPreferencesKey("brake_light_enabled")
        val KEY_LIGHT_PROFILES_JSON = stringPreferencesKey("light_profiles_json")
    }

    private val json = Json { ignoreUnknownKeys = true }

    val displayName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DISPLAY_NAME] ?: "XCADEY Light"
    }

    val macAddress: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_MAC_ADDRESS] ?: ""
    }

    val bleBrand: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BLE_BRAND] ?: "iGPSPORT"
    }

    val primaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_MODE] ?: "HIGH"
    }

    val secondaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECONDARY_MODE] ?: "DAY_FLASH"
    }

    val primaryBrightness: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_BRIGHTNESS] ?: 100
    }

    val secondaryBrightness: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECONDARY_BRIGHTNESS] ?: 60
    }

    val autoSleepMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_SLEEP_MINUTES] ?: 2
    }

    val speedThreshold: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_SPEED_THRESHOLD] ?: 25.0
    }

    val gBrakeSensitivity: Flow<Double> = context.dataStore.data.map { prefs ->
        prefs[KEY_G_BRAKE_SENSITIVITY] ?: 0.3
    }

    val speedAdaptiveEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SPEED_ADAPTIVE_ENABLED] ?: true
    }

    val brakeLightEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_BRAKE_LIGHT_ENABLED] ?: true
    }

    val lightProfiles: Flow<List<LightProfile>> = context.dataStore.data.map { prefs ->
        val jsonStr = prefs[KEY_LIGHT_PROFILES_JSON]
        if (jsonStr.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                json.decodeFromString(jsonStr)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { prefs -> prefs[KEY_DISPLAY_NAME] = name }
    }

    suspend fun setMacAddress(mac: String) {
        context.dataStore.edit { prefs -> prefs[KEY_MAC_ADDRESS] = mac }
    }

    suspend fun setBleBrand(brand: String) {
        context.dataStore.edit { prefs -> prefs[KEY_BLE_BRAND] = brand }
    }

    suspend fun setPrimaryMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_PRIMARY_MODE] = mode }
    }

    suspend fun setSecondaryMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_SECONDARY_MODE] = mode }
    }

    suspend fun setPrimaryBrightness(brightness: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_PRIMARY_BRIGHTNESS] = brightness }
    }

    suspend fun setSecondaryBrightness(brightness: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_SECONDARY_BRIGHTNESS] = brightness }
    }

    suspend fun setAutoSleepMinutes(minutes: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_AUTO_SLEEP_MINUTES] = minutes }
    }

    suspend fun setSpeedThreshold(threshold: Double) {
        context.dataStore.edit { prefs -> prefs[KEY_SPEED_THRESHOLD] = threshold }
    }

    suspend fun setGBrakeSensitivity(sensitivity: Double) {
        context.dataStore.edit { prefs -> prefs[KEY_G_BRAKE_SENSITIVITY] = sensitivity }
    }

    suspend fun setSpeedAdaptiveEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_SPEED_ADAPTIVE_ENABLED] = enabled }
    }

    suspend fun setBrakeLightEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_BRAKE_LIGHT_ENABLED] = enabled }
    }

    suspend fun saveProfiles(profiles: List<LightProfile>) {
        val jsonStr = json.encodeToString(profiles)
        context.dataStore.edit { prefs -> prefs[KEY_LIGHT_PROFILES_JSON] = jsonStr }
    }
}

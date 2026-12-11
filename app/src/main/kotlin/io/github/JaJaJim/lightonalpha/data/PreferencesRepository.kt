package io.github.JaJaJim.lightonalpha.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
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

        // ANT+ & BLE Light Configuration Keys
        val KEY_ANT_ENABLED = booleanPreferencesKey("ant_enabled")
        val KEY_ANT_DEVICE_ID = intPreferencesKey("ant_device_id")

        val KEY_BLE_ENABLED = booleanPreferencesKey("ble_enabled")
        val KEY_BLE_BRAND = stringPreferencesKey("ble_brand")
        val KEY_BLE_MAC_ADDRESS = stringPreferencesKey("ble_mac_address")
    }

    val primaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_PRIMARY_MODE] ?: "HIGH"
    }

    val secondaryMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SECONDARY_MODE] ?: "DAY_FLASH"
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

    // ANT+ getters
    val antEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ANT_ENABLED] ?: true
    }

    val antDeviceId: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_ANT_DEVICE_ID] ?: 0
    }

    // BLE getters
    val bleEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_BLE_ENABLED] ?: true
    }

    val bleBrand: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BLE_BRAND] ?: "iGPSPORT"
    }

    val bleMacAddress: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BLE_MAC_ADDRESS] ?: ""
    }

    // Setters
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

    suspend fun setAntEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_ANT_ENABLED] = enabled }
    }

    suspend fun setAntDeviceId(deviceId: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_ANT_DEVICE_ID] = deviceId }
    }

    suspend fun setBleEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_BLE_ENABLED] = enabled }
    }

    suspend fun setBleBrand(brand: String) {
        context.dataStore.edit { prefs -> prefs[KEY_BLE_BRAND] = brand }
    }

    suspend fun setBleMacAddress(macAddress: String) {
        context.dataStore.edit { prefs -> prefs[KEY_BLE_MAC_ADDRESS] = macAddress }
    }
}

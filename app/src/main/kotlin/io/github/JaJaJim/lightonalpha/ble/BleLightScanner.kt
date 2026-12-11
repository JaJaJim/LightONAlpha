package io.github.JaJaJim.lightonalpha.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

data class DiscoveredBleLight(
    val name: String,
    val macAddress: String,
    val rssi: Int,
    val brand: String = "iGPSPORT"
)

class BleLightScanner(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        BluetoothAdapter.getDefaultAdapter()
    }

    private val _discoveredLights = kotlinx.coroutines.flow.MutableStateFlow<List<DiscoveredBleLight>>(emptyList())
    val discoveredLights: kotlinx.coroutines.flow.StateFlow<List<DiscoveredBleLight>> = _discoveredLights.asStateFlow()

    private val _isScanning = kotlinx.coroutines.flow.MutableStateFlow(false)
    val isScanning: kotlinx.coroutines.flow.StateFlow<Boolean> = _isScanning.asStateFlow()

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            val address = device.address ?: return
            val scanRecord = result.scanRecord
            val rawName = device.name ?: scanRecord?.deviceName ?: ""
            val rssi = result.rssi

            val serviceUuids = scanRecord?.serviceUuids?.map { it.uuid.toString().uppercase() } ?: emptyList()

            // Detect brand matching iGPSPORT (VS-series, SR30, TL30, IGPS) or service UUIDs (0000FF00...)
            val isIgpsport = rawName.contains("iGPSPORT", ignoreCase = true) ||
                    rawName.contains("IGPS", ignoreCase = true) ||
                    rawName.startsWith("VS", ignoreCase = true) ||
                    rawName.startsWith("SR", ignoreCase = true) ||
                    rawName.startsWith("TL", ignoreCase = true) ||
                    serviceUuids.any { it.contains("FF00") || it.contains("FFF0") }

            val isMagicshine = rawName.contains("Magicshine", ignoreCase = true) ||
                    rawName.contains("SEEMEE", ignoreCase = true) ||
                    rawName.contains("ALLTY", ignoreCase = true) ||
                    rawName.contains("RN", ignoreCase = true) ||
                    rawName.contains("MJ", ignoreCase = true) ||
                    serviceUuids.any { it.contains("00000001") }

            val brand = when {
                isIgpsport -> "iGPSPORT"
                isMagicshine -> "Magicshine"
                rawName.isNotBlank() -> "BLE Light"
                else -> return // Skip unnamed signal noise
            }

            val displayName = if (rawName.isBlank()) "BLE Device ($address)" else rawName
            val discovered = DiscoveredBleLight(name = displayName, macAddress = address, rssi = rssi, brand = brand)

            val currentList = _discoveredLights.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.macAddress == address }
            if (existingIndex >= 0) {
                currentList[existingIndex] = discovered
            } else {
                currentList.add(discovered)
            }
            _discoveredLights.value = currentList
            Timber.d("BleLightScanner: Discovered BLE device: $displayName ($address) RSSI=$rssi Brand=$brand")
        }

        override fun onScanFailed(errorCode: Int) {
            Timber.e("BleLightScanner: Scan failed with error code $errorCode")
            _isScanning.value = false
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        val scanner = bluetoothAdapter?.bluetoothLeScanner
        if (scanner == null) {
            Timber.w("BleLightScanner: BluetoothLeScanner not available")
            return
        }

        _discoveredLights.value = emptyList()
        _isScanning.value = true

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        scanner.startScan(emptyList<ScanFilter>(), settings, scanCallback)
        Timber.i("BleLightScanner: Started scanning for all nearby BLE devices...")
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!_isScanning.value) return
        val scanner = bluetoothAdapter?.bluetoothLeScanner
        scanner?.stopScan(scanCallback)
        _isScanning.value = false
        Timber.i("BleLightScanner: Stopped scanning")
    }
}

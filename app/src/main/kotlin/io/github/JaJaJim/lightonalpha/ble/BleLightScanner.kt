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
    val brand: String
)

class BleLightScanner(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        BluetoothAdapter.getDefaultAdapter()
    }

    private val _discoveredLights = MutableStateFlow<List<DiscoveredBleLight>>(emptyList())
    val discoveredLights: StateFlow<List<DiscoveredBleLight>> = _discoveredLights.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            val name = device.name ?: result.scanRecord?.deviceName ?: return
            val address = device.address ?: return
            val rssi = result.rssi

            val brand = when {
                name.contains("iGPSPORT", ignoreCase = true) || name.startsWith("VS", ignoreCase = true) -> "iGPSPORT"
                name.contains("Magicshine", ignoreCase = true) || name.contains("SEEMEE", ignoreCase = true) ||
                        name.contains("ALLTY", ignoreCase = true) || name.contains("RN", ignoreCase = true) ||
                        name.contains("MJ", ignoreCase = true) -> "Magicshine"
                else -> return // Only include recognized smart bike lights
            }

            val discovered = DiscoveredBleLight(name = name, macAddress = address, rssi = rssi, brand = brand)
            val currentList = _discoveredLights.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.macAddress == address }
            if (existingIndex >= 0) {
                currentList[existingIndex] = discovered
            } else {
                currentList.add(discovered)
            }
            _discoveredLights.value = currentList
            Timber.d("BleLightScanner: Found BLE Light: $name ($address) RSSI=$rssi Brand=$brand")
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
        Timber.i("BleLightScanner: Started scanning for BLE bike lights...")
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

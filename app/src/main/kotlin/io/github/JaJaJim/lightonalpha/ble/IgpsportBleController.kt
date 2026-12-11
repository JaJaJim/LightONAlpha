package io.github.JaJaJim.lightonalpha.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import timber.log.Timber

class IgpsportBleController(private val context: Context) {

    private var bluetoothGatt: BluetoothGatt? = null
    private var writeCharacteristic: BluetoothGattCharacteristic? = null
    private var isConnected: Boolean = false

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                isConnected = true
                Timber.i("IgpsportBleController: Connected to iGPSPORT light, discovering services...")
                gatt?.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                isConnected = false
                Timber.i("IgpsportBleController: Disconnected from iGPSPORT light")
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && gatt != null) {
                val service = gatt.getService(IgpsportProtocol.SERVICE_UUID)
                writeCharacteristic = service?.getCharacteristic(IgpsportProtocol.WRITE_CHARACTERISTIC_UUID)
                Timber.i("IgpsportBleController: iGPSPORT GATT services discovered successfully")
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            val data = characteristic?.value ?: return
            val batteryPct = IgpsportProtocol.parseBatteryResponse(data)
            if (batteryPct != null) {
                Timber.d("IgpsportBleController: Battery response -> $batteryPct%")
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectDevice(macAddress: String) {
        if (macAddress.isBlank()) {
            Timber.w("IgpsportBleController: MAC address is blank")
            return
        }

        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return
        val device = adapter.getRemoteDevice(macAddress.uppercase()) ?: return

        Timber.i("IgpsportBleController: Connecting to iGPSPORT light at $macAddress...")
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }

    @SuppressLint("MissingPermission")
    fun sendPower(on: Boolean) {
        val payload = IgpsportProtocol.buildPowerCommand(on)
        writePayload(payload)
    }

    @SuppressLint("MissingPermission")
    fun sendMode(mode: String) {
        val payload = IgpsportProtocol.buildModeCommand(mode)
        writePayload(payload)
    }

    @SuppressLint("MissingPermission")
    fun sendBrightness(brightnessPct: Int) {
        val payload = IgpsportProtocol.buildBrightnessCommand(brightnessPct)
        writePayload(payload)
    }

    @SuppressLint("MissingPermission")
    private fun writePayload(payload: ByteArray) {
        val gatt = bluetoothGatt ?: return
        val char = writeCharacteristic ?: return
        char.value = payload
        gatt.writeCharacteristic(char)
        Timber.d("IgpsportBleController: Sent BLE payload -> ${payload.joinToString { "%02X".format(it) }}")
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        isConnected = false
        Timber.i("IgpsportBleController: Disconnected and closed GATT")
    }
}

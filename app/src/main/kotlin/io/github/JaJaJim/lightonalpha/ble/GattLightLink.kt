package io.github.JaJaJim.lightonalpha.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import io.github.JaJaJim.lightonalpha.protocol.FrameAssembler
import io.github.JaJaJim.lightonalpha.protocol.IgpsProtocol
import timber.log.Timber

class GattLightLink(
    private val context: Context,
    private val onBatteryReceived: (Int) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit
) {
    private var bluetoothGatt: BluetoothGatt? = null
    private var writeChar: BluetoothGattCharacteristic? = null
    private val frameAssembler = FrameAssembler()

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                onConnectionChanged(true)
                Timber.i("GattLightLink: Connected to smart light. Discovering services...")
                gatt?.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                onConnectionChanged(false)
                Timber.i("GattLightLink: Disconnected from smart light")
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS && gatt != null) {
                val service = gatt.getService(IgpsProtocol.SERVICE_UUID)
                writeChar = service?.getCharacteristic(IgpsProtocol.WRITE_CHARACTERISTIC_UUID)
                val notifyChar = service?.getCharacteristic(IgpsProtocol.NOTIFY_CHARACTERISTIC_UUID)

                if (notifyChar != null) {
                    gatt.setCharacteristicNotification(notifyChar, true)
                }
                Timber.i("GattLightLink: Services discovered successfully")
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?
        ) {
            val bytes = characteristic?.value ?: return
            val frames = frameAssembler.append(bytes)
            for (frame in frames) {
                val battery = IgpsProtocol.parseBatteryResponse(frame)
                if (battery != null) {
                    onBatteryReceived(battery)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connect(macAddress: String) {
        if (macAddress.isBlank()) return
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return
        val device = adapter.getRemoteDevice(macAddress.uppercase()) ?: return

        disconnect()
        Timber.i("GattLightLink: Connecting to MAC $macAddress...")
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }

    @SuppressLint("MissingPermission")
    fun writePayload(payload: ByteArray) {
        val gatt = bluetoothGatt ?: return
        val char = writeChar ?: return
        char.value = payload
        gatt.writeCharacteristic(char)
        Timber.d("GattLightLink: Wrote BLE payload -> ${payload.joinToString { "%02X".format(it) }}")
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        frameAssembler.clear()
        onConnectionChanged(false)
        Timber.i("GattLightLink: Connection closed")
    }
}

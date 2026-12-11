package io.github.JaJaJim.lightonalpha.ble

import android.content.Context
import timber.log.Timber

class IgpsportBleController(private val context: Context) {

    fun connectDevice(address: String) {
        Timber.i("IgpsportBleController: Connecting to iGPSPORT light at $address")
    }

    fun setMode(modeCommand: ByteArray) {
        Timber.d("IgpsportBleController: Sending command payload: ${modeCommand.joinToString { "%02X".format(it) }}")
    }

    fun disconnect() {
        Timber.i("IgpsportBleController: Disconnected")
    }
}

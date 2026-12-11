package io.github.JaJaJim.lightonalpha.ble

import android.content.Context
import timber.log.Timber

class MagicshineBleController(private val context: Context) {

    fun connectDevice(address: String) {
        Timber.i("MagicshineBleController: Connecting to Magicshine light at $address")
    }

    fun setMode(modeCommand: ByteArray) {
        Timber.d("MagicshineBleController: Sending command payload: ${modeCommand.joinToString { "%02X".format(it) }}")
    }

    fun disconnect() {
        Timber.i("MagicshineBleController: Disconnected")
    }
}

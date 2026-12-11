package io.github.JaJaJim.lightonalpha.ble

import java.util.UUID

object MagicshineProtocol {

    val SERVICE_UUID: UUID = UUID.fromString("00000001-0000-1000-8000-00805F9B34FB")
    val WRITE_CHARACTERISTIC_UUID: UUID = UUID.fromString("00000002-0000-1000-8000-00805F9B34FB")

    fun buildPowerCommand(on: Boolean): ByteArray {
        return if (on) byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0x01, 0x01) else byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0x01, 0x00)
    }

    fun buildModeCommand(mode: String): ByteArray {
        val valByte: Byte = when (mode.uppercase()) {
            "HIGH" -> 0x01
            "MEDIUM" -> 0x02
            "LOW" -> 0x03
            "DAY_FLASH" -> 0x04
            "PULSE" -> 0x05
            else -> 0x01
        }
        return byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0x02, valByte)
    }

    fun buildBrightnessCommand(brightnessPct: Int): ByteArray {
        val pctByte = brightnessPct.coerceIn(10, 100).toByte()
        return byteArrayOf(0x55.toByte(), 0xAA.toByte(), 0x03, pctByte)
    }
}

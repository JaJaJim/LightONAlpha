package io.github.JaJaJim.lightonalpha.ble

import java.util.UUID

object IgpsportProtocol {

    val SERVICE_UUID: UUID = UUID.fromString("0000FF00-0000-1000-8000-00805F9B34FB")
    val WRITE_CHARACTERISTIC_UUID: UUID = UUID.fromString("0000FF01-0000-1000-8000-00805F9B34FB")
    val NOTIFY_CHARACTERISTIC_UUID: UUID = UUID.fromString("0000FF02-0000-1000-8000-00805F9B34FB")

    private const val HEADER_1 = 0xA5.toByte()
    private const val HEADER_2 = 0x5A.toByte()

    const val CMD_POWER = 0x01.toByte()
    const val CMD_MODE = 0x02.toByte()
    const val CMD_BRIGHTNESS = 0x03.toByte()
    const val CMD_BATTERY = 0x05.toByte()

    fun buildPowerCommand(on: Boolean): ByteArray {
        val payload = byteArrayOf(CMD_POWER, if (on) 0x01.toByte() else 0x00.toByte())
        return wrapFrame(payload)
    }

    fun buildModeCommand(mode: String): ByteArray {
        val modeVal: Byte = when (mode.uppercase()) {
            "HIGH" -> 0x01.toByte()
            "MEDIUM" -> 0x02.toByte()
            "LOW" -> 0x03.toByte()
            "DAY_FLASH" -> 0x04.toByte()
            "NIGHT_FLASH" -> 0x05.toByte()
            "PULSE" -> 0x06.toByte()
            else -> 0x01.toByte()
        }
        val payload = byteArrayOf(CMD_MODE, modeVal)
        return wrapFrame(payload)
    }

    fun buildBrightnessCommand(brightnessPct: Int): ByteArray {
        val clampedPct = brightnessPct.coerceIn(10, 100).toByte()
        val payload = byteArrayOf(CMD_BRIGHTNESS, clampedPct)
        return wrapFrame(payload)
    }

    fun buildBatteryQueryCommand(): ByteArray {
        val payload = byteArrayOf(CMD_BATTERY, 0x00.toByte())
        return wrapFrame(payload)
    }

    private fun wrapFrame(payload: ByteArray): ByteArray {
        val len = (payload.size + 3).toByte()
        val frame = ByteArray(2 + 1 + payload.size + 1)
        frame[0] = HEADER_1
        frame[1] = HEADER_2
        frame[2] = len
        System.arraycopy(payload, 0, frame, 3, payload.size)

        var checksum = 0
        for (i in 2 until frame.size - 1) {
            checksum += (frame[i].toInt() and 0xFF)
        }
        frame[frame.size - 1] = (checksum and 0xFF).toByte()
        return frame
    }

    fun parseBatteryResponse(data: ByteArray): Int? {
        if (data.size >= 5 && data[0] == HEADER_1 && data[1] == HEADER_2 && data[3] == CMD_BATTERY) {
            return data[4].toInt() and 0xFF
        }
        return null
    }
}

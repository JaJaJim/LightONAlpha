package io.github.JaJaJim.lightonalpha.protocol

object Crc8 {
    fun compute(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size - offset): Byte {
        var crc = 0x00
        for (i in offset until (offset + length)) {
            val b = bytes[i].toInt() and 0xFF
            crc = crc xor b
            for (j in 0 until 8) {
                crc = if ((crc and 0x80) != 0) {
                    ((crc shl 1) xor 0x07) and 0xFF
                } else {
                    (crc shl 1) and 0xFF
                }
            }
        }
        return crc.toByte()
    }
}

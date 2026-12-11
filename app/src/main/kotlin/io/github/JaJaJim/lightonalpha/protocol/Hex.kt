package io.github.JaJaJim.lightonalpha.protocol

object Hex {
    fun toHexString(bytes: ByteArray): String =
        bytes.joinToString(separator = " ") { "%02X".format(it) }

    fun parseHexString(hex: String): ByteArray {
        val clean = hex.replace(" ", "").replace(":", "").uppercase()
        if (clean.length % 2 != 0) return byteArrayOf()
        return ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }
}

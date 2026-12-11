package io.github.JaJaJim.lightonalpha.protocol

class FrameAssembler {
    private val buffer = mutableListOf<Byte>()

    fun append(data: ByteArray): List<ByteArray> {
        buffer.addAll(data.toList())
        val frames = mutableListOf<ByteArray>()

        while (buffer.size >= 4) {
            val headIndex = buffer.indices.firstOrNull { i ->
                i + 1 < buffer.size && buffer[i] == 0xA5.toByte() && buffer[i + 1] == 0x5A.toByte()
            } ?: -1

            if (headIndex < 0) {
                buffer.clear()
                break
            }

            if (headIndex > 0) {
                buffer.subList(0, headIndex).clear()
            }

            if (buffer.size < 3) break
            val len = buffer[2].toInt() and 0xFF
            if (buffer.size < len) break

            val frame = buffer.subList(0, len).toByteArray()
            buffer.subList(0, len).clear()
            frames.add(frame)
        }
        return frames
    }

    fun clear() {
        buffer.clear()
    }
}

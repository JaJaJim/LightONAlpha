package io.github.JaJaJim.lightonalpha.light

class SleepPause(
    val autoSleepMinutes: Int = 2
) {
    private var lastActivityTimestamp: Long = System.currentTimeMillis()

    fun resetActivity() {
        lastActivityTimestamp = System.currentTimeMillis()
    }

    fun isExpired(): Boolean {
        if (autoSleepMinutes <= 0) return false
        val elapsedMs = System.currentTimeMillis() - lastActivityTimestamp
        return elapsedMs >= (autoSleepMinutes * 60 * 1000L)
    }
}

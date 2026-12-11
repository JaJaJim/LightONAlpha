package io.github.JaJaJim.lightonalpha.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class LightControlEngine {

    data class EngineState(
        val isLightOn: Boolean = true,
        val currentMode: String = "PRIMARY",
        val isBraking: Boolean = false,
        val speedKmh: Double = 0.0,
        val batteryPercentage: Int = 100,
        val lightDeviceName: String = "Alpha Light",
        val isConnected: Boolean = true
    )

    private val _state = MutableStateFlow(EngineState())
    val state: StateFlow<EngineState> = _state.asStateFlow()

    private var previousSpeedMps: Double = 0.0
    private var previousTimestampMs: Long = 0L

    fun updateSpeed(speedMps: Double, speedThresholdKmh: Double, brakeSensitivityG: Double) {
        val now = System.currentTimeMillis()
        val speedKmh = speedMps * 3.6
        var isBraking = false

        if (previousTimestampMs > 0L) {
            val dtSeconds = (now - previousTimestampMs) / 1000.0
            if (dtSeconds in 0.1..2.0) {
                val deltaV = previousSpeedMps - speedMps
                val decelerationMps2 = deltaV / dtSeconds
                val decelerationG = decelerationMps2 / 9.81
                if (decelerationG >= brakeSensitivityG) {
                    isBraking = true
                }
            }
        }

        previousSpeedMps = speedMps
        previousTimestampMs = now

        val targetMode = when {
            isBraking -> "G-BRAKE"
            speedKmh >= speedThresholdKmh -> "SECONDARY"
            else -> "PRIMARY"
        }

        _state.value = _state.value.copy(
            speedKmh = speedKmh,
            isBraking = isBraking,
            currentMode = if (_state.value.isLightOn) targetMode else "OFF"
        )
    }

    fun toggleLights() {
        val nextOn = !_state.value.isLightOn
        _state.value = _state.value.copy(
            isLightOn = nextOn,
            currentMode = if (nextOn) "PRIMARY" else "OFF"
        )
        Timber.d("LightONAlpha Engine: Toggled lights -> isLightOn=$nextOn")
    }

    fun setConnected(connected: Boolean) {
        _state.value = _state.value.copy(isConnected = connected)
    }

    fun setBatteryLevel(batteryPct: Int) {
        _state.value = _state.value.copy(batteryPercentage = batteryPct)
    }

    fun destroy() {
        Timber.d("LightONAlpha Engine destroyed")
    }
}

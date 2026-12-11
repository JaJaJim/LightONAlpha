package io.github.JaJaJim.lightonalpha.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class LightControlEngine {

    data class EngineState(
        val isLightOn: Boolean = false,
        val currentMode: String = "HIGH",
        val brightnessPct: Int = 100,
        val batteryPercentage: Int = 100,
        val lightDeviceName: String = "iGPSPORT Light",
        val isConnected: Boolean = false
    )

    private val _state = MutableStateFlow(EngineState())
    val state: StateFlow<EngineState> = _state.asStateFlow()

    fun toggleLights() {
        val nextOn = !_state.value.isLightOn
        _state.value = _state.value.copy(isLightOn = nextOn)
        Timber.d("LightControlEngine: Toggled light state -> isLightOn=$nextOn")
    }

    fun setLightOn(on: Boolean) {
        _state.value = _state.value.copy(isLightOn = on)
    }

    fun setMode(mode: String) {
        _state.value = _state.value.copy(currentMode = mode)
    }

    fun setBrightness(brightnessPct: Int) {
        _state.value = _state.value.copy(brightnessPct = brightnessPct)
    }

    fun setConnected(connected: Boolean) {
        _state.value = _state.value.copy(isConnected = connected)
    }

    fun setBatteryLevel(batteryPct: Int) {
        _state.value = _state.value.copy(batteryPercentage = batteryPct)
    }

    fun setDeviceName(name: String) {
        _state.value = _state.value.copy(lightDeviceName = name)
    }

    fun destroy() {
        Timber.d("LightControlEngine destroyed")
    }
}

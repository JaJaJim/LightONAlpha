package io.github.JaJaJim.lightonalpha.light

import android.content.Context
import io.github.JaJaJim.lightonalpha.ble.GattLightLink
import io.github.JaJaJim.lightonalpha.ble.MagicshineProtocol
import io.github.JaJaJim.lightonalpha.data.LightProfile
import io.github.JaJaJim.lightonalpha.protocol.IgpsProtocol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class LightSession(
    private val context: Context,
    val profile: LightProfile
) {
    data class SessionState(
        val isLightOn: Boolean = false,
        val currentMode: String = "HIGH",
        val brightnessPct: Int = 100,
        val batteryPct: Int = 100,
        val isConnected: Boolean = false
    )

    private val _state = MutableStateFlow(SessionState(currentMode = profile.primaryMode, brightnessPct = profile.primaryBrightnessPct))
    val state: StateFlow<SessionState> = _state.asStateFlow()

    private val gattLink = GattLightLink(
        context = context,
        onBatteryReceived = { battery ->
            _state.value = _state.value.copy(batteryPct = battery)
        },
        onConnectionChanged = { connected ->
            _state.value = _state.value.copy(isConnected = connected)
        }
    )

    fun start() {
        if (profile.macAddress.isNotBlank()) {
            Timber.i("LightSession [${profile.name}]: Connecting to MAC ${profile.macAddress}...")
            gattLink.connect(profile.macAddress)
        }
    }

    fun toggleLight() {
        val nextOn = !_state.value.isLightOn
        setPower(nextOn)
    }

    fun setPower(on: Boolean) {
        _state.value = _state.value.copy(isLightOn = on)
        val payload = if (profile.brand.equals("Magicshine", ignoreCase = true)) {
            MagicshineProtocol.buildPowerCommand(on)
        } else {
            IgpsProtocol.buildPowerCommand(on)
        }
        gattLink.writePayload(payload)
        Timber.i("LightSession [${profile.name}]: Power set to $on")
    }

    fun setMode(mode: String, brightnessPct: Int = profile.primaryBrightnessPct) {
        _state.value = _state.value.copy(currentMode = mode, brightnessPct = brightnessPct)
        val modePayload = if (profile.brand.equals("Magicshine", ignoreCase = true)) {
            MagicshineProtocol.buildModeCommand(mode)
        } else {
            IgpsProtocol.buildModeCommand(mode)
        }
        gattLink.writePayload(modePayload)

        val brightnessPayload = if (profile.brand.equals("Magicshine", ignoreCase = true)) {
            MagicshineProtocol.buildBrightnessCommand(brightnessPct)
        } else {
            IgpsProtocol.buildBrightnessCommand(brightnessPct)
        }
        gattLink.writePayload(brightnessPayload)
    }

    fun stop() {
        gattLink.disconnect()
        Timber.i("LightSession [${profile.name}]: Stopped")
    }
}

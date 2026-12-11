package io.github.JaJaJim.lightonalpha.data

import kotlinx.serialization.Serializable

@Serializable
data class LightProfile(
    val id: String,
    val name: String,
    val macAddress: String,
    val brand: String = "iGPSPORT",
    val position: String = "REAR", // "REAR" or "FRONT"
    val primaryMode: String = "HIGH",
    val primaryBrightnessPct: Int = 100,
    val secondaryMode: String = "DAY_FLASH",
    val secondaryBrightnessPct: Int = 60,
    val offMode: String = "OFF",
    val brakeAction: String = "BURST_100%",
    val brakeDurationSec: Float = 2.0f,
    val threatMode: String = "STROBE",
    val autoSleepMinutes: Int = 2,
    val isEnabled: Boolean = true
)

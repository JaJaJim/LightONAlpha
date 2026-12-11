package io.github.JaJaJim.lightonalpha

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.JaJaJim.lightonalpha.ble.BleLightScanner
import io.github.JaJaJim.lightonalpha.ble.DiscoveredBleLight
import io.github.JaJaJim.lightonalpha.data.PreferencesRepository
import io.github.JaJaJim.lightonalpha.datatypes.LightToggleReceiver
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: PreferencesRepository
    private lateinit var bleScanner: BleLightScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = PreferencesRepository(applicationContext)
        bleScanner = BleLightScanner(applicationContext)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(
                        repository = repository,
                        bleScanner = bleScanner,
                        onToggleLight = {
                            val intent = Intent(this, LightToggleReceiver::class.java).apply {
                                action = LightToggleReceiver.ACTION_TOGGLE_LIGHTS
                            }
                            sendBroadcast(intent)
                        }
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        bleScanner.stopScan()
    }
}

@Composable
fun SettingsScreen(
    repository: PreferencesRepository,
    bleScanner: BleLightScanner,
    onToggleLight: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var isTestLightOn by remember { mutableStateOf(false) }

    val displayName by repository.displayName.collectAsState(initial = "XCADEY Light")
    val speedThreshold by repository.speedThreshold.collectAsState(initial = 25.0)
    val gBrakeSensitivity by repository.gBrakeSensitivity.collectAsState(initial = 0.3)
    val isSpeedAdaptiveEnabled by repository.speedAdaptiveEnabled.collectAsState(initial = true)
    val isBrakeLightEnabled by repository.brakeLightEnabled.collectAsState(initial = true)

    // Detailed customization states
    val lightType by repository.lightType.collectAsState(initial = "REAR")
    val primaryMode by repository.primaryMode.collectAsState(initial = "HIGH")
    val primaryBrightness by repository.primaryBrightness.collectAsState(initial = 100)
    val secondaryMode by repository.secondaryMode.collectAsState(initial = "DAY_FLASH")
    val secondaryBrightness by repository.secondaryBrightness.collectAsState(initial = 60)
    val brakeAction by repository.brakeAction.collectAsState(initial = "BURST_100%")
    val brakeDurationSec by repository.brakeDurationSec.collectAsState(initial = 2.0f)
    val threatWarningMode by repository.threatWarningMode.collectAsState(initial = "STROBE")
    val autoSleepMinutes by repository.autoSleepMinutes.collectAsState(initial = 2)

    // ANT+ & BLE
    val isAntEnabled by repository.antEnabled.collectAsState(initial = true)
    val antDeviceId by repository.antDeviceId.collectAsState(initial = 0)
    val isBleEnabled by repository.bleEnabled.collectAsState(initial = true)
    val bleBrand by repository.bleBrand.collectAsState(initial = "iGPSPORT")
    val bleMacAddress by repository.bleMacAddress.collectAsState(initial = "")

    // BLE Scanner states
    val isScanning by bleScanner.isScanning.collectAsState()
    val discoveredLights by bleScanner.discoveredLights.collectAsState()

    val availableModes = listOf("HIGH", "MEDIUM", "LOW", "DAY_FLASH", "PULSE")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "LightONAlpha Config",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "XCADEY Alpha 800 Smart Light Controller",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // LIVE PLAY / TEST CONTROL CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isTestLightOn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Live Light Control & Test",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (isTestLightOn) "Status: LIGHT ON ▶ ($primaryMode)" else "Status: LIGHT OFF ⏸",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isTestLightOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        isTestLightOn = !isTestLightOn
                        onToggleLight()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTestLightOn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = if (isTestLightOn) "⏸ TURN LIGHT OFF" else "▶ TURN LIGHT ON (TEST)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Device Name Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Light Display Name",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { newName ->
                        scope.launch { repository.setDisplayName(newName) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bluetooth (BLE) Smart Light Config Card & Auto-Scan
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bluetooth (BLE) Auto-Scan & Control",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isBleEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { repository.setBleEnabled(checked) }
                        }
                    )
                }

                if (isBleEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Light Protocol / Brand", style = MaterialTheme.typography.bodySmall)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = bleBrand == "iGPSPORT",
                            onClick = { scope.launch { repository.setBleBrand("iGPSPORT") } },
                            label = { Text("iGPSPORT") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilterChip(
                            selected = bleBrand == "Magicshine",
                            onClick = { scope.launch { repository.setBleBrand("Magicshine") } },
                            label = { Text("Magicshine") }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bleMacAddress,
                        onValueChange = { mac ->
                            scope.launch { repository.setBleMacAddress(mac.uppercase()) }
                        },
                        label = { Text("Paired MAC Address (e.g. AA:BB:CC:DD:EE:FF)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isScanning) {
                            OutlinedButton(onClick = { bleScanner.stopScan() }) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .height(16.dp)
                                        .width(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Stop Scan")
                            }
                        } else {
                            Button(onClick = { bleScanner.startScan() }) {
                                Text("Scan for Nearby BLE Lights")
                            }
                        }
                    }

                    if (discoveredLights.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Discovered Lights (${discoveredLights.size}):",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        discoveredLights.forEach { light ->
                            DiscoveredLightRow(
                                light = light,
                                isSelected = light.macAddress.equals(bleMacAddress, ignoreCase = true),
                                onSelect = {
                                    scope.launch {
                                        repository.setBleMacAddress(light.macAddress)
                                        repository.setBleBrand(light.brand)
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Detailed Light Configuration & Customization Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Smart Light Customization",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Configure position, brightness & brake light patterns",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Light Position
                Text(text = "Light Position", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = lightType == "REAR",
                        onClick = { scope.launch { repository.setLightType("REAR") } },
                        label = { Text("Rear Taillight 🔴") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = lightType == "FRONT",
                        onClick = { scope.launch { repository.setLightType("FRONT") } },
                        label = { Text("Front Headlight ⚪") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary Mode & Brightness
                Text(text = "Primary Mode & Brightness ($primaryBrightness%)", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    availableModes.take(3).forEach { mode ->
                        FilterChip(
                            selected = primaryMode == mode,
                            onClick = { scope.launch { repository.setPrimaryMode(mode) } },
                            label = { Text(mode) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Slider(
                    value = primaryBrightness.toFloat(),
                    onValueChange = { valFloat ->
                        scope.launch { repository.setPrimaryBrightness(valFloat.toInt()) }
                    },
                    valueRange = 10f..100f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Secondary Mode & Brightness
                Text(text = "Secondary Mode & Brightness ($secondaryBrightness%)", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    availableModes.forEach { mode ->
                        FilterChip(
                            selected = secondaryMode == mode,
                            onClick = { scope.launch { repository.setSecondaryMode(mode) } },
                            label = { Text(mode) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Slider(
                    value = secondaryBrightness.toFloat(),
                    onValueChange = { valFloat ->
                        scope.launch { repository.setSecondaryBrightness(valFloat.toInt()) }
                    },
                    valueRange = 10f..100f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // G-Brake Action & Duration
                Text(text = "G-Brake Pattern & Duration (${"%.1f".format(brakeDurationSec)}s)", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = brakeAction == "BURST_100%",
                        onClick = { scope.launch { repository.setBrakeAction("BURST_100%") } },
                        label = { Text("100% Burst") }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = brakeAction == "RAPID_STROBE",
                        onClick = { scope.launch { repository.setBrakeAction("RAPID_STROBE") } },
                        label = { Text("Rapid Strobe") }
                    )
                }
                Slider(
                    value = brakeDurationSec,
                    onValueChange = { valFloat ->
                        scope.launch { repository.setBrakeDurationSec(valFloat) }
                    },
                    valueRange = 1.0f..4.0f
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Threat / Radar Warning Mode
                Text(text = "Radar / Threat Alert Response", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = threatWarningMode == "STROBE",
                        onClick = { scope.launch { repository.setThreatWarningMode("STROBE") } },
                        label = { Text("Strobe") }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = threatWarningMode == "BURST",
                        onClick = { scope.launch { repository.setThreatWarningMode("BURST") } },
                        label = { Text("Burst") }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = threatWarningMode == "OFF",
                        onClick = { scope.launch { repository.setThreatWarningMode("OFF") } },
                        label = { Text("Off") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Auto Sleep Timer
                Text(text = "Auto Sleep Standby", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf(0 to "Off", 1 to "1 min", 2 to "2 min", 5 to "5 min").forEach { (min, label) ->
                        FilterChip(
                            selected = autoSleepMinutes == min,
                            onClick = { scope.launch { repository.setAutoSleepMinutes(min) } },
                            label = { Text(label) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ANT+ Bike Light Config Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ANT+ Light Control",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isAntEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { repository.setAntEnabled(checked) }
                        }
                    )
                }

                if (isAntEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = if (antDeviceId == 0) "" else antDeviceId.toString(),
                        onValueChange = { input ->
                            val parsedId = input.filter { it.isDigit() }.toIntOrNull() ?: 0
                            scope.launch { repository.setAntDeviceId(parsedId) }
                        },
                        label = { Text("ANT+ Device ID (0 = Auto Scan / Wildcard)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Speed Adaptive Mode Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Speed Adaptive Mode",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isSpeedAdaptiveEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { repository.setSpeedAdaptiveEnabled(checked) }
                        }
                    )
                }

                if (isSpeedAdaptiveEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Speed Threshold: ${speedThreshold.toInt()} km/h",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = speedThreshold.toFloat(),
                        onValueChange = { valFloat ->
                            scope.launch { repository.setSpeedThreshold(valFloat.toDouble()) }
                        },
                        valueRange = 10f..50f,
                        steps = 40
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // G-Brake Light Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "G-Brake Light Indicator",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isBrakeLightEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { repository.setBrakeLightEnabled(checked) }
                        }
                    )
                }

                if (isBrakeLightEnabled) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Brake Sensitivity: ${"%.2f".format(gBrakeSensitivity)} G",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = gBrakeSensitivity.toFloat(),
                        onValueChange = { valFloat ->
                            scope.launch { repository.setGBrakeSensitivity(valFloat.toDouble()) }
                        },
                        valueRange = 0.1f..1.0f
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DiscoveredLightRow(
    light: DiscoveredBleLight,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${light.name} (${light.brand})",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${light.macAddress} | Signal: ${light.rssi} dBm",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Text(
                    text = "PAIRED",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                OutlinedButton(onClick = onSelect) {
                    Text("Select")
                }
            }
        }
    }
}

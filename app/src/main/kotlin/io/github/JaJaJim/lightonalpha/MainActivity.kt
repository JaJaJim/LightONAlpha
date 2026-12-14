package io.github.JaJaJim.lightonalpha

import android.content.Intent
import android.os.Bundle
import alphaext.lightonalpha.BuildConfig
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
import io.github.JaJaJim.lightonalpha.data.LightProfile
import io.github.JaJaJim.lightonalpha.data.PreferencesRepository
import io.github.JaJaJim.lightonalpha.datatypes.LightToggleReceiver
import io.github.JaJaJim.lightonalpha.ui.screens.LightDetailDialog
import io.github.JaJaJim.lightonalpha.ui.theme.LightONAlphaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: PreferencesRepository
    private lateinit var bleScanner: BleLightScanner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = PreferencesRepository(applicationContext)
        bleScanner = BleLightScanner(applicationContext)

        setContent {
            LightONAlphaTheme {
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
    var selectedProfileForEdit by remember { mutableStateOf<LightProfile?>(null) }

    val displayName by repository.displayName.collectAsState(initial = "XCADEY Light")
    val macAddress by repository.macAddress.collectAsState(initial = "")
    val bleBrand by repository.bleBrand.collectAsState(initial = "iGPSPORT")
    val primaryMode by repository.primaryMode.collectAsState(initial = "HIGH")
    val primaryBrightness by repository.primaryBrightness.collectAsState(initial = 100)
    val autoSleepMinutes by repository.autoSleepMinutes.collectAsState(initial = 2)
    val lightProfiles by repository.lightProfiles.collectAsState(initial = emptyList())

    // BLE Scanner states
    val isScanning by bleScanner.isScanning.collectAsState()
    val discoveredLights by bleScanner.discoveredLights.collectAsState()

    val gitSha = BuildConfig.GIT_SHA

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Header
        Text(
            text = "LightONAlpha v0.1.0-alpha1",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "XCADEY Alpha 800 Smart Light Controller ($gitSha)",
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

        // BLE Auto-Scan & Pairing Card
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "BLE Smart Light Auto-Scan & Pairing",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))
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
                    value = macAddress,
                    onValueChange = { mac ->
                        scope.launch { repository.setMacAddress(mac.uppercase()) }
                    },
                    label = { Text("Paired MAC Address (e.g. E6:47:A6:30:42:36)") },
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
                        text = "Discovered BLE Lights (${discoveredLights.size}):",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    discoveredLights.forEach { light ->
                        DiscoveredLightRow(
                            light = light,
                            isSelected = light.macAddress.equals(macAddress, ignoreCase = true),
                            onSelect = {
                                scope.launch {
                                    repository.setMacAddress(light.macAddress)
                                    repository.setBleBrand(light.brand)

                                    val newProfile = LightProfile(
                                        id = light.macAddress,
                                        name = light.name,
                                        macAddress = light.macAddress,
                                        brand = light.brand
                                    )
                                    val currentProfiles = lightProfiles.toMutableList()
                                    if (currentProfiles.none { it.id == newProfile.id }) {
                                        currentProfiles.add(newProfile)
                                        repository.saveProfiles(currentProfiles)
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Configured Light Profiles Card
        if (lightProfiles.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Configured Light Profiles",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    lightProfiles.forEach { profile ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedProfileForEdit = profile },
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${profile.name} (${profile.brand})",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${profile.macAddress} | Mode: ${profile.primaryMode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(onClick = { selectedProfileForEdit = profile }) {
                                    Text("Edit")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Mode & Standby Customization Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Light Mode Customization",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Set default mode, brightness & standby timer",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Default Light Mode & Brightness ($primaryBrightness%)", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("HIGH", "MEDIUM", "LOW", "DAY_FLASH", "PULSE").take(3).forEach { mode ->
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

        Spacer(modifier = Modifier.height(24.dp))
    }

    // LightDetailDialog Modal
    selectedProfileForEdit?.let { profile ->
        LightDetailDialog(
            profile = profile,
            onDismiss = { selectedProfileForEdit = null },
            onSave = { updated ->
                scope.launch {
                    val updatedList = lightProfiles.map { if (it.id == updated.id) updated else it }
                    repository.saveProfiles(updatedList)
                    selectedProfileForEdit = null
                }
            },
            onDelete = { idToDelete ->
                scope.launch {
                    val updatedList = lightProfiles.filter { it.id != idToDelete }
                    repository.saveProfiles(updatedList)
                    selectedProfileForEdit = null
                }
            }
        )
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

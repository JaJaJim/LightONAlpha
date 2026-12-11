package io.github.JaJaJim.lightonalpha.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.JaJaJim.lightonalpha.data.LightProfile

@Composable
fun LightDetailDialog(
    profile: LightProfile,
    onDismiss: () -> Unit,
    onSave: (LightProfile) -> Unit,
    onDelete: (String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var macAddress by remember { mutableStateOf(profile.macAddress) }
    var brand by remember { mutableStateOf(profile.brand) }
    var position by remember { mutableStateOf(profile.position) }
    var primaryMode by remember { mutableStateOf(profile.primaryMode) }
    var primaryBrightness by remember { mutableIntStateOf(profile.primaryBrightnessPct) }
    var secondaryMode by remember { mutableStateOf(profile.secondaryMode) }
    var secondaryBrightness by remember { mutableIntStateOf(profile.secondaryBrightnessPct) }
    var brakeAction by remember { mutableStateOf(profile.brakeAction) }
    var threatMode by remember { mutableStateOf(profile.threatMode) }

    val availableModes = listOf("HIGH", "MEDIUM", "LOW", "DAY_FLASH", "NIGHT_FLASH", "PULSE")
    val scrollState = rememberScrollState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Light Profile Settings", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = macAddress,
                    onValueChange = { macAddress = it.uppercase() },
                    label = { Text("MAC Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Brand / Protocol", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = brand == "iGPSPORT",
                        onClick = { brand = "iGPSPORT" },
                        label = { Text("iGPSPORT") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = brand == "Magicshine",
                        onClick = { brand = "Magicshine" },
                        label = { Text("Magicshine") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Light Position", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = position == "REAR",
                        onClick = { position = "REAR" },
                        label = { Text("Rear 🔴") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = position == "FRONT",
                        onClick = { position = "FRONT" },
                        label = { Text("Front ⚪") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Primary Mode & Brightness ($primaryBrightness%)", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth()) {
                    availableModes.take(3).forEach { mode ->
                        FilterChip(
                            selected = primaryMode == mode,
                            onClick = { primaryMode = mode },
                            label = { Text(mode) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Slider(
                    value = primaryBrightness.toFloat(),
                    onValueChange = { primaryBrightness = it.toInt() },
                    valueRange = 10f..100f
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Secondary Mode & Brightness ($secondaryBrightness%)", style = MaterialTheme.typography.titleSmall)
                Row(modifier = Modifier.fillMaxWidth()) {
                    availableModes.take(3).forEach { mode ->
                        FilterChip(
                            selected = secondaryMode == mode,
                            onClick = { secondaryMode = mode },
                            label = { Text(mode) }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
                Slider(
                    value = secondaryBrightness.toFloat(),
                    onValueChange = { secondaryBrightness = it.toInt() },
                    valueRange = 10f..100f
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = profile.copy(
                        name = name,
                        macAddress = macAddress,
                        brand = brand,
                        position = position,
                        primaryMode = primaryMode,
                        primaryBrightnessPct = primaryBrightness,
                        secondaryMode = secondaryMode,
                        secondaryBrightnessPct = secondaryBrightness,
                        brakeAction = brakeAction,
                        threatMode = threatMode
                    )
                    onSave(updated)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDelete(profile.id) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

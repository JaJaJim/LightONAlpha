package io.github.JaJaJim.lightonalpha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.JaJaJim.lightonalpha.data.PreferencesRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = PreferencesRepository(applicationContext)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SettingsScreen(repository = repository)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(repository: PreferencesRepository) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val displayName by repository.displayName.collectAsState(initial = "XCADEY Light")
    val speedThreshold by repository.speedThreshold.collectAsState(initial = 25.0)
    val gBrakeSensitivity by repository.gBrakeSensitivity.collectAsState(initial = 0.3)
    val isSpeedAdaptiveEnabled by repository.speedAdaptiveEnabled.collectAsState(initial = true)
    val isBrakeLightEnabled by repository.brakeLightEnabled.collectAsState(initial = true)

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
    }
}

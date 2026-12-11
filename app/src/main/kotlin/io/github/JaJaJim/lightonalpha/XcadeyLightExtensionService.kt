package io.github.JaJaJim.lightonalpha

import android.app.PendingIntent
import android.content.Intent
import android.widget.RemoteViews
import com.xcadey.sdk.ExtensionRadio
import com.xcadey.sdk.FieldViewConfig
import com.xcadey.sdk.FieldValue
import com.xcadey.sdk.GraphicFieldConfig
import com.xcadey.sdk.RadioStatus
import com.xcadey.sdk.RideMetrics
import com.xcadey.sdk.RideState
import com.xcadey.sdk.XcadeyExtension
import com.xcadey.sdk.XcadeySystem
import io.github.JaJaJim.lightonalpha.ble.IgpsportBleController
import io.github.JaJaJim.lightonalpha.ble.MagicshineBleController
import io.github.JaJaJim.lightonalpha.data.PreferencesRepository
import io.github.JaJaJim.lightonalpha.datatypes.LightToggleReceiver
import io.github.JaJaJim.lightonalpha.engine.LightControlEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import timber.log.Timber

class XcadeyLightExtensionService : XcadeyExtension() {

    companion object {
        private const val TAG = "LightONAlphaService"
        private const val RADIO_RESOURCE_ID = 2001
        const val DATA_FIELD_ID = "light-status"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var engine: LightControlEngine
    lateinit var repository: PreferencesRepository
    lateinit var magicshineController: MagicshineBleController
    lateinit var igpsportController: IgpsportBleController
    private lateinit var xcadeySystem: XcadeySystem

    override fun extensionId(): String = "light-on-alpha"

    override fun onCreate() {
        super.onCreate()
        Timber.i("$TAG: LightONAlpha XCADEY Extension Service starting...")

        repository = PreferencesRepository(applicationContext)
        engine = LightControlEngine()
        magicshineController = MagicshineBleController(applicationContext)
        igpsportController = IgpsportBleController(applicationContext)

        xcadeySystem = XcadeySystem(this)
        xcadeySystem.connect(object : XcadeySystem.Listener {
            override fun onStatus(status: XcadeySystem.Status) {
                Timber.d("$TAG: XCADEY System status: $status")
            }

            override fun onRideState(state: RideState) {
                Timber.d("$TAG: Ride state changed: $state")
            }
        })

        // Request hardware radio locks for BLE and ANT+
        xcadeySystem.requestRadio(ExtensionRadio.BLUETOOTH, RADIO_RESOURCE_ID) { status ->
            if (status == RadioStatus.SUCCESS) {
                Timber.i("$TAG: Bluetooth radio locked successfully")
            } else {
                Timber.w("$TAG: Bluetooth radio request returned: $status")
            }
        }

        xcadeySystem.requestRadio(ExtensionRadio.ANT, RADIO_RESOURCE_ID) { status ->
            if (status == RadioStatus.SUCCESS) {
                Timber.i("$TAG: ANT radio locked successfully")
            } else {
                Timber.w("$TAG: ANT radio request returned: $status")
            }
        }

        Timber.i("$TAG: LightONAlpha core engine, BLE controllers, and XCADEY System initialized!")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action != null) {
            Timber.i("$TAG: Received action command: $action")
            when (action) {
                LightToggleReceiver.ACTION_TOGGLE_LIGHTS,
                LightToggleReceiver.ACTION_TOGGLE_LIGHTS_LEFT,
                LightToggleReceiver.ACTION_TOGGLE_LIGHTS_RIGHT -> {
                    engine.toggleLights()
                }
            }
        }
        return START_STICKY
    }

    override fun evaluateField(
        fieldId: String,
        metrics: RideMetrics,
        config: FieldViewConfig
    ): FieldValue? {
        val speedMps = metrics.getMetric("speed")?.value ?: 0.0
        engine.updateSpeed(speedMps = speedMps, speedThresholdKmh = 25.0, brakeSensitivityG = 0.3)

        val state = engine.state.value

        return when (fieldId) {
            DATA_FIELD_ID -> {
                val remoteViews = RemoteViews(packageName, R.layout.light_status_view)

                remoteViews.setTextViewText(R.id.light_mode_text, state.currentMode)
                remoteViews.setTextViewText(R.id.light_device_name, state.lightDeviceName)
                remoteViews.setTextViewText(
                    R.id.light_device_status,
                    if (state.isConnected) "CONNECTED" else "DISCONNECTED"
                )
                remoteViews.setTextViewText(R.id.light_battery_text, "${state.batteryPercentage}%")

                val leftIntent = Intent(this, LightToggleReceiver::class.java).apply {
                    action = LightToggleReceiver.ACTION_TOGGLE_LIGHTS_LEFT
                }
                val leftPendingIntent = PendingIntent.getBroadcast(
                    this,
                    1,
                    leftIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                remoteViews.setOnClickPendingIntent(R.id.light_status_left, leftPendingIntent)

                val rightIntent = Intent(this, LightToggleReceiver::class.java).apply {
                    action = LightToggleReceiver.ACTION_TOGGLE_LIGHTS_RIGHT
                }
                val rightPendingIntent = PendingIntent.getBroadcast(
                    this,
                    2,
                    rightIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                remoteViews.setOnClickPendingIntent(R.id.light_status_right, rightPendingIntent)

                FieldValue.graphic(
                    remoteViews,
                    null,
                    GraphicFieldConfig(false, GraphicFieldConfig.Format.NONE)
                )
            }
            "light-mode-numeric" -> {
                FieldValue.number(
                    if (state.isLightOn) 1.0 else 0.0,
                    com.xcadey.sdk.NumericFieldConfig(GraphicFieldConfig.Format.NUMERIC, "", 0)
                )
            }
            else -> null
        }
    }

    override fun onDestroy() {
        Timber.i("$TAG: LightONAlpha Service destroyed")
        xcadeySystem.releaseRadio(ExtensionRadio.BLUETOOTH, RADIO_RESOURCE_ID)
        xcadeySystem.releaseRadio(ExtensionRadio.ANT, RADIO_RESOURCE_ID)
        xcadeySystem.disconnect()
        serviceScope.cancel()
        engine.destroy()
        super.onDestroy()
    }
}

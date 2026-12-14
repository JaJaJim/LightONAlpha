package com.xcadey.sdk

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.widget.RemoteViews

enum class SensorType {
    HEART_RATE,
    POWER,
    SPEED,
    CADENCE,
    SPEED_AND_CADENCE,
    LIGHT,
    RADAR,
    SHIFTING
}

class SensorDevice(
    val id: String,
    val name: String,
    val type: SensorType,
    val macAddress: String? = null,
    val antId: Int? = null
)

interface SensorScanCallback {
    fun onDeviceDiscovered(device: SensorDevice)
}

interface SensorConnectionCallback {
    fun onConnected(device: SensorDevice)
    fun onDisconnected(device: SensorDevice)
    fun onError(error: String)
}

abstract class XcadeyExtension : Service() {

    protected abstract fun extensionId(): String

    protected open fun evaluateField(
        fieldId: String,
        metrics: RideMetrics,
        config: FieldViewConfig
    ): FieldValue? = null

    protected open fun startFieldValues(streamId: String, emitter: StreamEmitter): Runnable? = null

    protected open fun startScan(type: SensorType, callback: SensorScanCallback): Runnable? = null

    protected open fun connectDevice(device: SensorDevice, callback: SensorConnectionCallback): Runnable? = null

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}

class XcadeySystem(private val context: Context) {

    interface Listener {
        fun onStatus(status: Status) {}
        fun onRideState(state: RideState) {}
    }

    enum class Status {
        NOT_ENABLED,
        READY,
        CONNECTED
    }

    fun connect(listener: Listener) {
        listener.onStatus(Status.READY)
    }

    fun disconnect() {
    }

    fun requestRadio(radio: ExtensionRadio, resourceId: Int, callback: (RadioStatus) -> Unit) {
        callback(RadioStatus.SUCCESS)
    }

    fun releaseRadio(radio: ExtensionRadio, resourceId: Int) {
    }
}

enum class ExtensionRadio {
    BLUETOOTH,
    ANT
}

enum class RadioStatus {
    SUCCESS,
    BUSY,
    DENIED,
    ERROR
}

enum class RideState {
    IDLE,
    RECORDING,
    PAUSED_MANUALLY,
    PAUSED_AUTOMATICALLY
}

class RideMetricValue(val value: Double?)

class RideMetrics {
    private val metricsMap = mutableMapOf<String, Double>()

    fun getMetric(name: String): RideMetricValue? {
        val valDouble = metricsMap[name] ?: return null
        return RideMetricValue(valDouble)
    }

    fun putMetric(name: String, value: Double) {
        metricsMap[name] = value
    }
}

class FieldViewConfig(
    val gridColumns: Int = 60,
    val gridRows: Int = 15,
    val isPreview: Boolean = false
)

class GraphicFieldConfig(
    val showValueBackground: Boolean = false,
    val format: Format = Format.NONE
) {
    enum class Format {
        NONE,
        DURATION,
        NUMERIC
    }
}

class NumericFieldConfig(
    val format: GraphicFieldConfig.Format = GraphicFieldConfig.Format.NONE,
    val unit: String = "",
    val precision: Int? = null
)

class FieldValue private constructor(
    val type: Type,
    val numericValue: Double?,
    val remoteViews: RemoteViews?,
    val graphicConfig: GraphicFieldConfig?,
    val numericConfig: NumericFieldConfig?
) {
    enum class Type {
        NUMERIC,
        GRAPHIC
    }

    companion object {
        fun number(value: Double?, config: NumericFieldConfig? = null): FieldValue {
            return FieldValue(Type.NUMERIC, value, null, null, config)
        }

        fun graphic(
            remoteViews: RemoteViews,
            value: Double? = null,
            config: GraphicFieldConfig? = null
        ): FieldValue {
            return FieldValue(Type.GRAPHIC, value, remoteViews, config, null)
        }
    }
}

interface StreamEmitter {
    fun publish(values: List<Double>)
}

package io.github.JaJaJim.lightonkaroo

import android.app.Service
import android.content.Intent
import android.os.IBinder
import io.github.JaJaJim.lightonkaroo.ble.IgpsportBleController
import io.github.JaJaJim.lightonkaroo.ble.MagicshineBleController
import io.github.JaJaJim.lightonkaroo.data.PreferencesRepository
import io.github.JaJaJim.lightonkaroo.engine.LightControlEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import timber.log.Timber

class XcadeyLightExtensionService : Service() {

    companion object {
        private const val TAG = "LightONAlphaService"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    lateinit var engine: LightControlEngine
    lateinit var repository: PreferencesRepository
    lateinit var magicshineController: MagicshineBleController
    lateinit var igpsportController: IgpsportBleController

    override fun onCreate() {
        super.onCreate()
        Timber.i("$TAG: LightONAlpha XCADEY Extension Service starting...")

        repository = PreferencesRepository(applicationContext)
        engine = LightControlEngine()
        magicshineController = MagicshineBleController(applicationContext)
        igpsportController = IgpsportBleController(applicationContext)

        Timber.i("$TAG: LightONAlpha core engine and BLE controllers initialized!")
    }

    override fun onBind(intent: Intent?): IBinder? {
        Timber.d("$TAG: Bound by XCADEY Bike Computer Host App")
        return null
    }

    override fun onDestroy() {
        Timber.i("$TAG: LightONAlpha Service destroyed")
        serviceScope.cancel()
        engine.destroy()
        super.onDestroy()
    }
}

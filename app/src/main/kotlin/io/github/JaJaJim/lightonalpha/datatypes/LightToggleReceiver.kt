package io.github.JaJaJim.lightonalpha.datatypes

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.JaJaJim.lightonalpha.XcadeyLightExtensionService
import timber.log.Timber

class LightToggleReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TOGGLE_LIGHTS = "io.github.JaJaJim.lightonalpha.TOGGLE_LIGHTS"
        const val ACTION_TOGGLE_LIGHTS_LEFT = "io.github.JaJaJim.lightonalpha.TOGGLE_LIGHTS_LEFT"
        const val ACTION_TOGGLE_LIGHTS_RIGHT = "io.github.JaJaJim.lightonalpha.TOGGLE_LIGHTS_RIGHT"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        val action = intent?.action ?: return
        Timber.i("LightToggleReceiver: Received action $action")

        val serviceIntent = Intent(context, XcadeyLightExtensionService::class.java).apply {
            this.action = action
        }
        context?.startService(serviceIntent)
    }
}

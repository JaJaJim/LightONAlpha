package io.github.JaJaJim.lightonalpha.light

import android.content.Context
import io.github.JaJaJim.lightonalpha.data.LightProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class LightHub(private val context: Context) {

    private val activeSessions = mutableMapOf<String, LightSession>()
    private val _sessionsFlow = MutableStateFlow<List<LightSession>>(emptyList())
    val sessionsFlow: StateFlow<List<LightSession>> = _sessionsFlow.asStateFlow()

    fun updateProfiles(profiles: List<LightProfile>) {
        val enabledProfiles = profiles.filter { it.isEnabled && it.macAddress.isNotBlank() }

        // Stop removed profiles
        val currentIds = enabledProfiles.map { it.id }.toSet()
        val toRemove = activeSessions.keys.filter { it !in currentIds }
        toRemove.forEach { id ->
            activeSessions[id]?.stop()
            activeSessions.remove(id)
        }

        // Add or update active sessions
        enabledProfiles.forEach { profile ->
            if (!activeSessions.containsKey(profile.id)) {
                val session = LightSession(context, profile)
                activeSessions[profile.id] = session
                session.start()
            }
        }

        _sessionsFlow.value = activeSessions.values.toList()
        Timber.i("LightHub: Active sessions updated (${activeSessions.size} active)")
    }

    fun toggleAllLights() {
        activeSessions.values.forEach { session ->
            session.toggleLight()
        }
    }

    fun destroy() {
        activeSessions.values.forEach { it.stop() }
        activeSessions.clear()
        _sessionsFlow.value = emptyList()
        Timber.i("LightHub destroyed")
    }
}

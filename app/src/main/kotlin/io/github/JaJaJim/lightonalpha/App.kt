package io.github.JaJaJim.lightonalpha

import android.app.Application
import alphaext.lightonalpha.BuildConfig
import timber.log.Timber

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.i("LightONAlpha Application started")
    }
}

package com.example.plantcarecompanion

import android.app.Application
import com.example.plantcarecompanion.data.AppContainer

/** Runs before any screen. Creates the [AppContainer] once for the whole app. */
class PlantCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

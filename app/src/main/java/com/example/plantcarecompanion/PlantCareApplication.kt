package com.example.plantcarecompanion

import android.app.Application
import com.example.plantcarecompanion.data.AppContainer
import com.example.plantcarecompanion.work.WateringNotifications

/** Runs before any screen. Creates the [AppContainer] and the notification channel once for the whole app. */
class PlantCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        WateringNotifications.createChannel(this)
    }
}

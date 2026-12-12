package com.example.plantcarecompanion

import android.app.Application
import com.example.plantcarecompanion.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import com.example.plantcarecompanion.work.WateringNotifications

/**
 * Runs before any screen. Creates the [AppContainer] and the notification channel,
 * and makes sure the daily watering check is scheduled.
 */
class PlantCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        WateringNotifications.createChannel(this)
        // Reading the reminder time from DataStore is a suspend call, so it runs off the main thread.
        appScope.launch {
            container.reminderScheduler.scheduleDaily(container.userPreferences.reminderTime.first())
        }
    }

    /** Lives as long as the app process; for short start-up jobs like the one above. */
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

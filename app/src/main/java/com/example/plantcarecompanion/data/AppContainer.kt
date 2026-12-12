package com.example.plantcarecompanion.data

import android.content.Context
import com.example.plantcarecompanion.data.local.PlantDatabase
import com.example.plantcarecompanion.sensors.LightSensorManager
import com.example.plantcarecompanion.sensors.ShakeDetector
import com.example.plantcarecompanion.work.ReminderScheduler

/**
 * A simple manual dependency container. It's created once in [PlantCareApplication]
 * and gives ViewModels and the reminder worker the same repository and sensors.
 */
class AppContainer(private val context: Context) {
    private val database = PlantDatabase.getDatabase(context)

    val plantRepository: PlantRepository by lazy {
        PlantRepository(database.plantDao(), database.careLogDao(), database.plantPhotoDao())
    }

    val lightSensor: LightSensorManager by lazy { LightSensorManager(context) }

    val shakeDetector: ShakeDetector by lazy { ShakeDetector(context) }

    val userPreferences: UserPreferencesRepository by lazy { UserPreferencesRepository(context) }

    val reminderScheduler: ReminderScheduler by lazy { ReminderScheduler(context) }
}

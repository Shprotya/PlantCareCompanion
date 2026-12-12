package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.plantcarecompanion.PlantCareApplication
import com.example.plantcarecompanion.data.AppContainer
import com.example.plantcarecompanion.data.PlantRepository

/**
 * One factory for every ViewModel in the app. Each ViewModel gets the shared
 * repository from the Application's container; screens with a plantId also get a
 * SavedStateHandle, which Navigation fills with the route's arguments.
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repository()) }
        initializer { PlantListViewModel(repository()) }
        initializer { UndoDeleteViewModel(repository()) }
        initializer {
            PlantDetailViewModel(
                createSavedStateHandle(),
                repository(),
                container().shakeDetector,
                container().userPreferences,
            )
        }
        initializer { CameraViewModel(createSavedStateHandle(), repository()) }
        initializer { LightMeterViewModel(createSavedStateHandle(), repository(), container().lightSensor) }
        initializer {
            SettingsViewModel(
                container().userPreferences,
                container().reminderScheduler,
                container().shakeDetector.isAvailable,
            )
        }
        initializer { EditPlantViewModel(createSavedStateHandle(), repository()) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[APPLICATION_KEY] as PlantCareApplication).container

private fun CreationExtras.repository(): PlantRepository = container().plantRepository

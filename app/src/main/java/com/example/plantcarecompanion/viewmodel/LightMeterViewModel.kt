package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.navigation.Screen
import com.example.plantcarecompanion.sensors.LightSensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What the light meter shows: the plant, the live reading, and whether there is a sensor at all. */
data class LightMeterUiState(
    val isLoading: Boolean = true,
    val plant: Plant? = null,
    val sensorAvailable: Boolean = true,
    /** Latest reading, null until the sensor sends its first value. */
    val lux: Float? = null,
)

/**
 * Live light readings for one plant's spot.
 *
 * The sensor is read through stateIn(WhileSubscribed(5000)): the screen collects
 * with collectAsStateWithLifecycle, so readings stop shortly after the app goes to
 * the background, and keep going through a rotation (the ViewModel survives it).
 */
class LightMeterViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
    private val lightSensor: LightSensorManager,
) : ViewModel() {

    val plantId: Long = checkNotNull(savedStateHandle.get<Long>(Screen.ARG_PLANT_ID))

    val uiState: StateFlow<LightMeterUiState> =
        combine(
            repository.getPlant(plantId),
            lightSensor.lux.map<Float, Float?> { it }.onStart { emit(null) },
        ) { plant, lux ->
            LightMeterUiState(
                isLoading = false,
                plant = plant,
                sensorAvailable = lightSensor.isAvailable,
                lux = lux,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LightMeterUiState(sensorAvailable = lightSensor.isAvailable),
        )

    private val _message = MutableStateFlow<String?>(null)

    /** "Reading saved" text for the Snackbar, cleared once shown. */
    val message: StateFlow<String?> = _message.asStateFlow()

    /** Stores the current reading on the plant (Plant.measuredLux). */
    fun onSaveReading() {
        val state = uiState.value
        val plant = state.plant ?: return
        val lux = state.lux ?: return
        viewModelScope.launch {
            repository.updatePlant(plant.copy(measuredLux = lux))
            _message.value = "Saved ${lux.formatLux()} for ${plant.name}"
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}

/** 3240.6 -> "3,241 lux". */
fun Float.formatLux(): String = "%,d lux".format(Math.round(this))

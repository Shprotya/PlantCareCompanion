package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.UserPreferencesRepository
import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareType
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.data.local.PlantWithDetails
import com.example.plantcarecompanion.navigation.Screen
import com.example.plantcarecompanion.sensors.ShakeDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** What the detail screen shows: the plant with its care history and photos. */
data class PlantDetailUiState(
    val isLoading: Boolean = true,
    val details: PlantWithDetails? = null,
    val error: String? = null,
) {
    val notFound get() = !isLoading && error == null && details == null
    val wateredToday get() = details?.plant?.lastWatered == LocalDate.now()
}

/** A watering logged by shaking, kept so the Snackbar's Undo can reverse it. */
data class ShakeWatering(val previousLastWatered: LocalDate?, val log: CareLog)

/** Snackbar text after a shake, with Undo when something was logged. */
data class ShakeMessage(val text: String, val undo: ShakeWatering? = null)

/** Plant detail: watering, care logs, photos, delete, and shake to water. The plant id comes from the route. */
class PlantDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
    shakeDetector: ShakeDetector,
    preferences: UserPreferencesRepository,
) : ViewModel() {

    val plantId: Long = checkNotNull(savedStateHandle.get<Long>(Screen.ARG_PLANT_ID))

    val uiState: StateFlow<PlantDetailUiState> =
        repository.getPlantWithDetails(plantId)
            .map { PlantDetailUiState(isLoading = false, details = it) }
            .catch { emit(PlantDetailUiState(isLoading = false, error = "Couldn't load this plant.")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlantDetailUiState())

    /** "Watered today": updates lastWatered and adds a WATER care log. */
    fun onWateredToday() {
        val plant = uiState.value.details?.plant ?: return
        viewModelScope.launch { repository.markWatered(plant) }
    }

    /**
     * Shake events from the accelerometer. The screen collects this only while it is
     * visible (repeatOnLifecycle), so the sensor stops in the background.
     */
    val shakes: Flow<Unit> = shakeDetector.shakes

    /** The "Shake to water" setting. When off, the screen doesn't listen at all. */
    val shakeEnabled: StateFlow<Boolean> =
        preferences.shakeToWater
            .map { it && shakeDetector.isAvailable }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _shakeMessage = MutableStateFlow<ShakeMessage?>(null)
    val shakeMessage: StateFlow<ShakeMessage?> = _shakeMessage.asStateFlow()

    /** A shake waters the plant, unless it was already watered today. */
    fun onShake() {
        val plant = uiState.value.details?.plant ?: return
        if (uiState.value.wateredToday) {
            // A long shake can fire twice. Keep the Snackbar with Undo instead of replacing it.
            if (_shakeMessage.value?.undo != null) return
            _shakeMessage.value = ShakeMessage("${plant.name} was already watered today")
            return
        }
        viewModelScope.launch {
            val log = repository.markWatered(plant)
            _shakeMessage.value = ShakeMessage(
                text = "${plant.name} watered",
                undo = ShakeWatering(previousLastWatered = plant.lastWatered, log = log),
            )
        }
    }

    /** Undo in the Snackbar: puts the old last-watered date back and removes the log. */
    fun onUndoShake(watering: ShakeWatering) {
        val plant = uiState.value.details?.plant ?: return
        viewModelScope.launch { repository.undoWatered(plant, watering.previousLastWatered, watering.log) }
    }

    /** Called once the Snackbar has been shown, so it isn't shown again after a rotation. */
    fun onShakeMessageShown() {
        _shakeMessage.value = null
    }

    /** Quick log buttons for feeding and repotting. */
    fun onAddLog(type: CareType) {
        viewModelScope.launch { repository.addLog(CareLog(plantId = plantId, type = type)) }
    }

    private val _deleted = MutableStateFlow<PlantWithDetails?>(null)

    /** Set after the plant is deleted. The screen then leaves and offers Undo with this copy. */
    val deleted: StateFlow<PlantWithDetails?> = _deleted.asStateFlow()

    /** Called after the user confirms in the dialog. Keeps a full copy for Undo first. */
    fun onDeleteConfirmed() {
        val details = uiState.value.details ?: return
        viewModelScope.launch {
            repository.deletePlant(details.plant)
            _deleted.value = details
        }
    }

    /** Deletes the photo's row and its file. */
    fun onDeletePhoto(photo: PlantPhoto) {
        viewModelScope.launch { repository.deletePhoto(photo) }
    }

    fun onDeleteLog(log: CareLog) {
        viewModelScope.launch { repository.deleteLog(log) }
    }
}

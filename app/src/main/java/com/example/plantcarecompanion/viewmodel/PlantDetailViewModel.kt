package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareType
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.data.local.PlantWithDetails
import com.example.plantcarecompanion.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PlantDetailUiState(
    val isLoading: Boolean = true,
    val details: PlantWithDetails? = null,
    val error: String? = null,
) {
    val notFound get() = !isLoading && error == null && details == null
    val wateredToday get() = details?.plant?.lastWatered == LocalDate.now()
}

class PlantDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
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

package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the camera screen shows: capture in progress, saved, or an error. */
data class CameraUiState(
    val isCapturing: Boolean = false,
    /** True once the photo row is in Room; the screen then goes back. */
    val saved: Boolean = false,
    /** Shown in a Snackbar, then cleared. */
    val error: String? = null,
)

/** Takes the photo result from CameraScreen and saves its row in Room for the plant in the route. */
class CameraViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
) : ViewModel() {

    val plantId: Long = checkNotNull(savedStateHandle.get<Long>(Screen.ARG_PLANT_ID))

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    /** The shutter was pressed: disables it until the photo is saved or fails. */
    fun onCaptureStarted() = _uiState.update { it.copy(isCapturing = true, error = null) }

    /** CameraX has written the file: remember it in Room for this plant. */
    fun onPhotoSaved(filePath: String) {
        viewModelScope.launch {
            repository.addPhoto(PlantPhoto(plantId = plantId, filePath = filePath))
            _uiState.update { it.copy(isCapturing = false, saved = true) }
        }
    }

    fun onCaptureFailed(message: String) =
        _uiState.update { it.copy(isCapturing = false, error = message) }

    fun onErrorShown() = _uiState.update { it.copy(error = null) }
}

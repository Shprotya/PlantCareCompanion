package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.navigation.Screen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the user has typed. Kept as text, so a half-typed number is never lost. */
data class PlantForm(
    val name: String = "",
    val species: String = "",
    val location: String = "",
    val waterEveryDays: String = "7",
    val lightNeed: LightNeed = LightNeed.MEDIUM,
    val notes: String = "",
)

/** Everything the Add/Edit screen shows. The error texts are worked out from the form, so they're never out of date. */
data class EditPlantUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val form: PlantForm = PlantForm(),
    /** Errors only show after the first Save attempt, then update as the user types. */
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    /** Set once the plant is saved; the screen then navigates away. */
    val savedPlantId: Long? = null,
    val loadError: String? = null,
) {
    val nameError: String? get() = if (form.name.isBlank()) "Name is required" else null

    val intervalError: String?
        get() {
            val days = form.waterEveryDays.toIntOrNull()
            return when {
                form.waterEveryDays.isBlank() -> "Enter how often to water"
                days == null -> "Enter a whole number of days"
                days !in MIN_DAYS..MAX_DAYS -> "Between $MIN_DAYS and $MAX_DAYS days"
                else -> null
            }
        }

    val isValid get() = nameError == null && intervalError == null

    companion object {
        const val MIN_DAYS = 1
        const val MAX_DAYS = 60
    }
}

/**
 * Add/Edit plant form. The plantId comes from the route through SavedStateHandle:
 * none means "add a new plant". All form state lives here, so it survives rotation.
 */
class EditPlantViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PlantRepository,
) : ViewModel() {

    private val plantId: Long? =
        savedStateHandle.get<Long>(Screen.ARG_PLANT_ID)?.takeIf { it != Screen.NO_PLANT_ID }

    /** The plant as it was loaded, so fields the form doesn't show (lastWatered, lux...) are kept on save. */
    private var original: Plant? = null

    private val _uiState = MutableStateFlow(EditPlantUiState(isEditing = plantId != null, isLoading = plantId != null))
    val uiState: StateFlow<EditPlantUiState> = _uiState.asStateFlow()

    init {
        if (plantId != null) {
            viewModelScope.launch {
                val plant = repository.getPlant(plantId).first()
                original = plant
                _uiState.update {
                    if (plant == null) {
                        it.copy(isLoading = false, loadError = "This plant no longer exists.")
                    } else {
                        it.copy(
                            isLoading = false,
                            form = PlantForm(
                                name = plant.name,
                                species = plant.species,
                                location = plant.location,
                                waterEveryDays = plant.waterEveryDays.toString(),
                                lightNeed = plant.lightNeed,
                                notes = plant.notes,
                            ),
                        )
                    }
                }
            }
        }
    }

    /** Every field change goes through here, so the form lives in one StateFlow. */
    private fun updateForm(change: PlantForm.() -> PlantForm) =
        _uiState.update { it.copy(form = it.form.change()) }

    fun onNameChange(value: String) = updateForm { copy(name = value) }
    fun onSpeciesChange(value: String) = updateForm { copy(species = value) }
    fun onLocationChange(value: String) = updateForm { copy(location = value) }
    fun onLightNeedChange(value: LightNeed) = updateForm { copy(lightNeed = value) }
    fun onNotesChange(value: String) = updateForm { copy(notes = value) }

    /** Only digits can be typed into the interval field. */
    fun onWaterEveryDaysChange(value: String) {
        if (value.all(Char::isDigit) && value.length <= 3) updateForm { copy(waterEveryDays = value) }
    }

    /** Validates, then adds or updates the plant. On success [EditPlantUiState.savedPlantId] is set and the screen navigates away. */
    fun onSave() {
        val state = _uiState.value
        if (state.isSaving) return
        if (!state.isValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        val f = state.form
        viewModelScope.launch {
            val base = original
            val id = if (base == null) {
                repository.addPlant(
                    Plant(
                        name = f.name.trim(),
                        species = f.species.trim(),
                        location = f.location.trim(),
                        waterEveryDays = f.waterEveryDays.toInt(),
                        lightNeed = f.lightNeed,
                        notes = f.notes.trim(),
                    ),
                )
            } else {
                repository.updatePlant(
                    base.copy(
                        name = f.name.trim(),
                        species = f.species.trim(),
                        location = f.location.trim(),
                        waterEveryDays = f.waterEveryDays.toInt(),
                        lightNeed = f.lightNeed,
                        notes = f.notes.trim(),
                    ),
                )
                base.id
            }
            _uiState.update { it.copy(isSaving = false, savedPlantId = id) }
        }
    }
}

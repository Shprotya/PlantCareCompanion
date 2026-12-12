package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.Plant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** What Home shows: the plants due today, or one of the empty states. */
data class HomeUiState(
    val isLoading: Boolean = true,
    val duePlants: List<Plant> = emptyList(),
    /** How many plants exist at all, to tell "no plants yet" from "nothing due". */
    val totalPlants: Int = 0,
    /** plantId -> newest photo, for the card images. */
    val photoPaths: Map<Long, String> = emptyMap(),
    val error: String? = null,
) {
    val hasNoPlants get() = !isLoading && error == null && totalPlants == 0
    val nothingDue get() = !isLoading && error == null && totalPlants > 0 && duePlants.isEmpty()
}

/** Home screen: combines the due plants, the plant count and the card photos into one StateFlow. */
class HomeViewModel(private val repository: PlantRepository) : ViewModel() {

    val today: LocalDate = LocalDate.now()

    val uiState: StateFlow<HomeUiState> =
        combine(
            repository.getPlantsDueForWater(today),
            repository.getAllPlants(),
            repository.getLatestPhotoPaths(),
        ) { due, all, photos ->
            HomeUiState(isLoading = false, duePlants = due, totalPlants = all.size, photoPaths = photos)
        }
            .catch { emit(HomeUiState(isLoading = false, error = "Couldn't load your plants.")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** The "Watered" button: Room updates lastWatered and adds a care log, so the plant leaves the list. */
    fun onWatered(plant: Plant) {
        viewModelScope.launch { repository.markWatered(plant, today) }
    }
}

package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.Plant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** What the Plants screen shows: the filtered list plus the search text and room chips. */
data class PlantListUiState(
    val isLoading: Boolean = true,
    val plants: List<Plant> = emptyList(),
    /** Every room that has at least one plant, for the filter chips. */
    val rooms: List<String> = emptyList(),
    val query: String = "",
    /** null means "All rooms". */
    val selectedRoom: String? = null,
    val totalPlants: Int = 0,
    /** plantId -> newest photo, for the card images. */
    val photoPaths: Map<Long, String> = emptyMap(),
    val error: String? = null,
) {
    val hasNoPlants get() = !isLoading && error == null && totalPlants == 0
    val noMatches get() = !isLoading && error == null && totalPlants > 0 && plants.isEmpty()
}

/** Plants screen: filters the full list by the search text and the chosen room. */
class PlantListViewModel(repository: PlantRepository) : ViewModel() {

    // Search text and room filter live here, so they survive rotation.
    private val query = MutableStateFlow("")
    private val selectedRoom = MutableStateFlow<String?>(null)

    val uiState: StateFlow<PlantListUiState> =
        combine(repository.getAllPlants(), repository.getLatestPhotoPaths(), query, selectedRoom) { all, photos, q, room ->
            val filtered = all.filter { plant ->
                (room == null || plant.location == room) &&
                    (q.isBlank() || plant.name.contains(q, ignoreCase = true) ||
                        plant.species.contains(q, ignoreCase = true))
            }
            PlantListUiState(
                isLoading = false,
                plants = filtered,
                rooms = all.map { it.location }.filter { it.isNotBlank() }.distinct().sorted(),
                query = q,
                selectedRoom = room,
                totalPlants = all.size,
                photoPaths = photos,
            )
        }
            .catch { emit(PlantListUiState(isLoading = false, error = "Couldn't load your plants.")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlantListUiState())

    /** Search runs as the user types, on name and species. */
    fun onQueryChange(text: String) {
        query.value = text
    }

    /** Tapping the selected room again clears the filter. */
    fun onRoomSelected(room: String?) {
        selectedRoom.value = if (selectedRoom.value == room) null else room
    }
}

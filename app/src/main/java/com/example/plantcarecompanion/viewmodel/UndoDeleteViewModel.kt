package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.PlantWithDetails
import kotlinx.coroutines.launch

/**
 * Lives as long as the app shell, not one screen, because the Undo snackbar is
 * shown after the Plant detail screen has already closed.
 */
class UndoDeleteViewModel(private val repository: PlantRepository) : ViewModel() {
    /** Undo: puts the deleted plant back with its logs and photos. */
    fun restore(details: PlantWithDetails) {
        viewModelScope.launch { repository.restorePlant(details) }
    }

    /** No Undo: the plant is gone for good, so its photo files can go too. */
    fun deleteForGood(details: PlantWithDetails) {
        viewModelScope.launch { repository.deleteFiles(details.photos) }
    }
}

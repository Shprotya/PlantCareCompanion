package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantcarecompanion.data.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = true,
    val shakeToWater: Boolean = true,
    /** false on devices without an accelerometer: the switch is then disabled. */
    val shakeAvailable: Boolean = true,
)

class SettingsViewModel(
    private val preferences: UserPreferencesRepository,
    shakeAvailable: Boolean,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        preferences.shakeToWater
            .map { SettingsUiState(isLoading = false, shakeToWater = it, shakeAvailable = shakeAvailable) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(shakeAvailable = shakeAvailable))

    fun onShakeToWaterChange(enabled: Boolean) {
        viewModelScope.launch { preferences.setShakeToWater(enabled) }
    }
}

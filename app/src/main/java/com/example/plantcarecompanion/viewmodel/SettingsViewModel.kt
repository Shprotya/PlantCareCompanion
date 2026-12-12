package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.example.plantcarecompanion.data.ThemeChoice
import com.example.plantcarecompanion.data.UserPreferencesRepository
import com.example.plantcarecompanion.work.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime

/** Everything on the Settings screen, from DataStore and from WorkManager. */
data class SettingsUiState(
    val isLoading: Boolean = true,
    val shakeToWater: Boolean = true,
    /** false on devices without an accelerometer: the switch is then disabled. */
    val shakeAvailable: Boolean = true,
    /** The daily check: normally ENQUEUED, waiting for its next run. */
    val dailyCheckState: WorkInfo.State? = null,
    /** When the daily check runs next (epoch millis), null if not scheduled. */
    val nextDailyCheckAt: Long? = null,
    /** The last "Run check now": ENQUEUED, RUNNING, then SUCCEEDED. null if never run. */
    val runNowState: WorkInfo.State? = null,
    val themeChoice: ThemeChoice = ThemeChoice.SYSTEM,
    val reminderTime: LocalTime = LocalTime.of(9, 0),
)

/** Settings: theme, reminder time, shake to water, and the state of the watering check. */
class SettingsViewModel(
    private val preferences: UserPreferencesRepository,
    private val reminderScheduler: ReminderScheduler,
    shakeAvailable: Boolean,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        combine(
            preferences.shakeToWater,
            reminderScheduler.dailyState,
            reminderScheduler.runNowState,
            preferences.themeChoice,
            preferences.reminderTime,
        ) { shake, daily, runNow, theme, time ->
            SettingsUiState(
                isLoading = false,
                shakeToWater = shake,
                shakeAvailable = shakeAvailable,
                dailyCheckState = daily?.state,
                nextDailyCheckAt = daily?.nextScheduleTimeMillis?.takeIf { it != Long.MAX_VALUE },
                runNowState = runNow?.state,
                themeChoice = theme,
                reminderTime = time,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState(shakeAvailable = shakeAvailable))

    fun onShakeToWaterChange(enabled: Boolean) {
        viewModelScope.launch { preferences.setShakeToWater(enabled) }
    }

    fun onThemeChoiceChange(choice: ThemeChoice) {
        viewModelScope.launch { preferences.setThemeChoice(choice) }
    }

    /** Saves the new time and moves the daily check to it. */
    fun onReminderTimeChange(time: LocalTime) {
        viewModelScope.launch {
            preferences.setReminderTime(time)
            reminderScheduler.reschedule(time)
        }
    }

    /** Demo button: runs the watering check once, now. */
    fun onRunCheckNow() = reminderScheduler.runNow()
}

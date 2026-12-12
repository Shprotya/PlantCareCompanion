package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.SettingsUiState
import com.example.plantcarecompanion.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(uiState = uiState, onShakeToWaterChange = viewModel::onShakeToWaterChange)
}

/** Settings. Phase 9 adds the theme and daily reminder settings here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(uiState: SettingsUiState, onShakeToWaterChange: (Boolean) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            Text(
                "Sensors",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
            )
            val enabled = uiState.shakeAvailable && !uiState.isLoading
            ListItem(
                headlineContent = { Text("Shake to water") },
                supportingContent = {
                    Text(
                        if (uiState.shakeAvailable) {
                            "Shake your phone on a plant's page to log watering."
                        } else {
                            "This device has no accelerometer."
                        },
                    )
                },
                leadingContent = { Icon(Icons.Outlined.Vibration, contentDescription = null) },
                // The switch only shows the state; the whole row is the toggle (bigger touch target).
                trailingContent = { Switch(checked = uiState.shakeToWater && uiState.shakeAvailable, onCheckedChange = null, enabled = enabled) },
                modifier = Modifier.toggleable(
                    value = uiState.shakeToWater,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onShakeToWaterChange,
                ),
            )
        }
    }
}

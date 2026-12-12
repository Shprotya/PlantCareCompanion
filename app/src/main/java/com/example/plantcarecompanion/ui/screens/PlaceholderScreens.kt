package com.example.plantcarecompanion.ui.screens

import androidx.compose.runtime.Composable
import com.example.plantcarecompanion.ui.components.PlaceholderScaffold

/*
 * Screens that are still placeholders: Settings (Phase 9, DataStore),
 * Camera (Phase 6) and Light meter (Phase 7).
 */

@Composable
fun SettingsScreen() {
    PlaceholderScaffold(
        title = "Settings",
        description = "Theme, daily reminder time, and watering notifications on or off.",
    )
}

@Composable
fun CameraScreen(plantId: Long, onBack: () -> Unit) {
    PlaceholderScaffold(
        title = "Add photo",
        description = "CameraX preview and capture for plant #$plantId.",
        onBack = onBack,
    )
}

@Composable
fun LightMeterScreen(plantId: Long, onBack: () -> Unit) {
    PlaceholderScaffold(
        title = "Light meter",
        description = "Live light reading for plant #$plantId's spot.",
        onBack = onBack,
    )
}

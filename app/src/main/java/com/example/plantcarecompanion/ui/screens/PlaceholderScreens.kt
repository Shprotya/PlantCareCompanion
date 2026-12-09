package com.example.plantcarecompanion.ui.screens

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.plantcarecompanion.ui.components.PlaceholderScaffold

/*
 * Phase 3 placeholder screens. Each one is a Material 3 Scaffold with its title,
 * so every route can be reached. The buttons stand in for the real list items and
 * actions until Phase 5, when Room data replaces them.
 */

/** Sample ID used by the placeholder buttons until real plants exist (Phase 4). */
private const val SAMPLE_PLANT_ID = 1L

@Composable
fun HomeScreen(onPlantClick: (Long) -> Unit, onAddPlant: () -> Unit, showFab: Boolean) {
    PlaceholderScaffold(
        title = "Due today",
        description = "Plants that need water today, with a quick \"Watered\" action.",
        onAddPlant = onAddPlant.takeIf { showFab },
    ) {
        OutlinedButton(onClick = { onPlantClick(SAMPLE_PLANT_ID) }) { Text("Open a sample plant") }
    }
}

@Composable
fun PlantListScreen(onPlantClick: (Long) -> Unit, onAddPlant: () -> Unit, showFab: Boolean) {
    PlaceholderScaffold(
        title = "My plants",
        description = "All plants, with search and a filter by room.",
        onAddPlant = onAddPlant.takeIf { showFab },
    ) {
        OutlinedButton(onClick = { onPlantClick(SAMPLE_PLANT_ID) }) { Text("Open a sample plant") }
    }
}

@Composable
fun SettingsScreen() {
    PlaceholderScaffold(
        title = "Settings",
        description = "Theme, daily reminder time, and watering notifications on or off.",
    )
}

@Composable
fun PlantDetailScreen(
    plantId: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddPhoto: () -> Unit,
    onMeasureLight: () -> Unit,
) {
    PlaceholderScaffold(
        title = "Plant detail",
        description = "Plant #$plantId: info, care history and photo timeline.",
        onBack = onBack,
    ) {
        Button(onClick = onEdit) { Text("Edit plant") }
        OutlinedButton(onClick = onAddPhoto) { Text("Add photo") }
        OutlinedButton(onClick = onMeasureLight) { Text("Measure light") }
    }
}

/** @param plantId null when adding a new plant. */
@Composable
fun EditPlantScreen(plantId: Long?, onBack: () -> Unit) {
    PlaceholderScaffold(
        title = if (plantId == null) "Add plant" else "Edit plant",
        description = if (plantId == null) {
            "Form for a new plant, with validation."
        } else {
            "Form for editing plant #$plantId."
        },
        onBack = onBack,
    ) {
        OutlinedButton(onClick = onBack) { Text("Cancel") }
    }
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

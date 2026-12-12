package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.ui.components.EmptyState
import com.example.plantcarecompanion.ui.components.LoadingState
import com.example.plantcarecompanion.ui.components.PlantThumbnail
import com.example.plantcarecompanion.ui.components.isLandscape
import com.example.plantcarecompanion.ui.components.waterStatus
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.PlantListUiState
import com.example.plantcarecompanion.viewmodel.PlantListViewModel

/** All plants, with search and a filter by room. */
@Composable
fun PlantListScreen(
    onPlantClick: (Long) -> Unit,
    onAddPlant: () -> Unit,
    showFab: Boolean,
    viewModel: PlantListViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PlantListContent(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onRoomSelected = viewModel::onRoomSelected,
        onPlantClick = onPlantClick,
        onAddPlant = onAddPlant,
        showFab = showFab,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListContent(
    uiState: PlantListUiState,
    onQueryChange: (String) -> Unit,
    onRoomSelected: (String?) -> Unit,
    onPlantClick: (Long) -> Unit,
    onAddPlant: () -> Unit,
    showFab: Boolean,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My plants") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            )
        },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = onAddPlant,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ) { Icon(Icons.Filled.Add, contentDescription = "Add plant") }
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when {
            uiState.isLoading -> LoadingState(modifier)
            uiState.error != null -> EmptyState("Something went wrong", uiState.error, modifier)
            uiState.hasNoPlants -> EmptyState(
                title = "No plants yet",
                message = "Add a plant to start tracking its watering, light and growth.",
                modifier = modifier,
                actionLabel = "Add plant",
                onAction = onAddPlant,
            )
            else -> Column(modifier.fillMaxSize()) {
                SearchAndFilters(uiState, onQueryChange, onRoomSelected)
                if (uiState.noMatches) {
                    EmptyState("No matches", "No plants match your search or filter.")
                } else {
                    // One column in portrait, two side by side in landscape (instead of stretching).
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape()) 2 else 1),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(uiState.plants, key = { it.id }) { plant ->
                            PlantRow(plant, uiState.photoPaths[plant.id], onClick = { onPlantClick(plant.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilters(
    uiState: PlantListUiState,
    onQueryChange: (String) -> Unit,
    onRoomSelected: (String?) -> Unit,
) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search by name or species") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
        )
        if (uiState.rooms.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = uiState.selectedRoom == null,
                    onClick = { onRoomSelected(null) },
                    label = { Text("All") },
                )
                uiState.rooms.forEach { room ->
                    FilterChip(
                        selected = uiState.selectedRoom == room,
                        onClick = { onRoomSelected(room) },
                        label = { Text(room) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlantRow(plant: Plant, photoPath: String?, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlantThumbnail(photoPath, plant.name)
            Column(Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleMedium)
                if (plant.species.isNotBlank()) {
                    Text(
                        plant.species,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    listOf(plant.location, plant.waterStatus()).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

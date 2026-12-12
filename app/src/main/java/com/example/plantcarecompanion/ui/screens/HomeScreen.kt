package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.plantcarecompanion.viewmodel.HomeUiState
import com.example.plantcarecompanion.viewmodel.HomeViewModel
import java.time.format.DateTimeFormatter

/** Home (start destination): the plants that need water today. */
@Composable
fun HomeScreen(
    onPlantClick: (Long) -> Unit,
    onAddPlant: () -> Unit,
    onSeeAllPlants: () -> Unit,
    showFab: Boolean,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        dateLabel = viewModel.today.format(DateTimeFormatter.ofPattern("EEEE d MMMM")),
        onPlantClick = onPlantClick,
        onWatered = viewModel::onWatered,
        onAddPlant = onAddPlant,
        onSeeAllPlants = onSeeAllPlants,
        showFab = showFab,
    )
}

/** Stateless version: everything comes in as parameters, so it is easy to preview and test. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    dateLabel: String,
    onPlantClick: (Long) -> Unit,
    onWatered: (Plant) -> Unit,
    onAddPlant: () -> Unit,
    onSeeAllPlants: () -> Unit,
    showFab: Boolean,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            dateLabel.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text("Due today")
                    }
                },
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
                message = "Add your first plant and it will show up here when it needs water.",
                modifier = modifier,
                actionLabel = "Add plant",
                onAction = onAddPlant,
            )
            uiState.nothingDue -> EmptyState(
                title = "All watered",
                message = "Nothing needs water today.",
                modifier = modifier,
                actionLabel = "See all plants",
                onAction = onSeeAllPlants,
            )
            // One column in portrait, two in landscape. Header and footer span the full width.
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (isLandscape()) 2 else 1),
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val n = uiState.duePlants.size
                    Text(
                        if (n == 1) "1 plant needs water" else "$n plants need water",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(uiState.duePlants, key = { it.id }) { plant ->
                    DuePlantCard(plant, uiState.photoPaths[plant.id], onClick = { onPlantClick(plant.id) }, onWatered = { onWatered(plant) })
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TextButton(onClick = onSeeAllPlants) { Text("See all plants") }
                }
            }
        }
    }
}

@Composable
private fun DuePlantCard(plant: Plant, photoPath: String?, onClick: () -> Unit, onWatered: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PlantThumbnail(photoPath, plant.name)
            Column(Modifier.weight(1f)) {
                Text(plant.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(plant.location, plant.waterStatus()).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalButton(onClick = onWatered) {
                Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Watered", modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

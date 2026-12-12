package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareType
import com.example.plantcarecompanion.data.local.PlantWithDetails
import com.example.plantcarecompanion.ui.components.EmptyState
import com.example.plantcarecompanion.ui.components.LoadingState
import com.example.plantcarecompanion.ui.components.label
import com.example.plantcarecompanion.ui.components.relative
import com.example.plantcarecompanion.ui.components.waterStatus
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.PlantDetailUiState
import com.example.plantcarecompanion.viewmodel.PlantDetailViewModel

/** One plant: its info, a "Watered today" action, links to camera and light meter, and care history. */
@Composable
fun PlantDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAddPhoto: (Long) -> Unit,
    onMeasureLight: (Long) -> Unit,
    onDeleted: (PlantWithDetails) -> Unit,
    viewModel: PlantDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val id = viewModel.plantId

    // Leave the screen once Room has deleted the plant.
    LaunchedEffect(deleted) { deleted?.let(onDeleted) }
    PlantDetailContent(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEdit(id) },
        onAddPhoto = { onAddPhoto(id) },
        onMeasureLight = { onMeasureLight(id) },
        onWateredToday = viewModel::onWateredToday,
        onAddLog = viewModel::onAddLog,
        onDeleteLog = viewModel::onDeleteLog,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        isDeleting = deleted != null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDetailContent(
    uiState: PlantDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onAddPhoto: () -> Unit,
    onMeasureLight: () -> Unit,
    onWateredToday: () -> Unit,
    onAddLog: (CareType) -> Unit,
    onDeleteLog: (CareLog) -> Unit,
    onDeleteConfirmed: () -> Unit,
    isDeleting: Boolean = false,
) {
    // rememberSaveable keeps the dialog open across rotation.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    val plantName = uiState.details?.plant?.name ?: "this plant"

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("Delete $plantName?") },
            text = { Text("Its care history and photos will be deleted too.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteConfirmed()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.details?.plant?.name ?: "Plant") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.details != null) {
                        IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit plant") }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete plant")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        val details = uiState.details
        when {
            uiState.isLoading || isDeleting -> LoadingState(modifier)
            uiState.error != null -> EmptyState("Something went wrong", uiState.error, modifier)
            details == null -> EmptyState("Plant not found", "It may have been deleted.", modifier, "Go back", onBack)
            else -> LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { PhotoPlaceholder() }
                item { InfoTiles(details) }
                item {
                    WaterCard(
                        status = details.plant.waterStatus(),
                        lastWatered = details.plant.lastWatered?.relative(),
                        wateredToday = uiState.wateredToday,
                        onWateredToday = onWateredToday,
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onMeasureLight, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.WbSunny, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Measure light", Modifier.padding(start = 8.dp))
                        }
                        OutlinedButton(onClick = onAddPhoto, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Add photo", Modifier.padding(start = 8.dp))
                        }
                    }
                }
                if (details.plant.notes.isNotBlank()) {
                    item {
                        Text("Notes", style = MaterialTheme.typography.titleMedium)
                        Text(details.plant.notes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                item {
                    Text("Care history", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { onAddLog(CareType.FEED) }, label = { Text("+ Fed") })
                        AssistChip(onClick = { onAddLog(CareType.REPOT) }, label = { Text("+ Repotted") })
                    }
                }
                val logs = details.logs.sortedWith(compareByDescending<CareLog> { it.date }.thenByDescending { it.id })
                if (logs.isEmpty()) {
                    item {
                        Text(
                            "No care logged yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(logs, key = { it.id }) { log ->
                    CareLogRow(log, onDelete = { onDeleteLog(log) })
                    HorizontalDivider()
                }
            }
        }
    }
}

/** Stands in for the latest photo until the camera arrives in Phase 6. */
@Composable
private fun PhotoPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Outlined.LocalFlorist,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun InfoTiles(details: PlantWithDetails) {
    val plant = details.plant
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoTile("Room", plant.location.ifBlank { "Not set" }, Modifier.weight(1f))
        InfoTile("Water", "Every ${plant.waterEveryDays} days", Modifier.weight(1f))
        InfoTile("Light", plant.lightNeed.label(), Modifier.weight(1f))
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun WaterCard(status: String, lastWatered: String?, wateredToday: Boolean, onWateredToday: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(status, style = MaterialTheme.typography.titleMedium)
                Text(
                    if (lastWatered == null) "Never watered" else "Last watered $lastWatered",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Button(onClick = onWateredToday, enabled = !wateredToday) {
                Icon(
                    if (wateredToday) Icons.Filled.Check else Icons.Filled.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(if (wateredToday) "Done" else "Watered today", Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun CareLogRow(log: CareLog, onDelete: () -> Unit) {
    val title = when (log.type) {
        CareType.WATER -> "Watered"
        CareType.FEED -> "Fed"
        CareType.REPOT -> "Repotted"
    }
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = log.note.takeIf { it.isNotBlank() }?.let { { Text(it) } },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(log.date.relative(), style = MaterialTheme.typography.bodySmall)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Close, contentDescription = "Delete $title entry")
                }
            }
        },
    )
}

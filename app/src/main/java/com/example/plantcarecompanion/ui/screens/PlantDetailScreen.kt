package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.ui.components.PlantImage
import com.example.plantcarecompanion.ui.components.isLandscape
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.platform.testTag
import com.example.plantcarecompanion.ui.TestTags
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
import com.example.plantcarecompanion.viewmodel.formatLux
import com.example.plantcarecompanion.viewmodel.PlantDetailUiState
import com.example.plantcarecompanion.viewmodel.PlantDetailViewModel
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle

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
    val shakeMessage by viewModel.shakeMessage.collectAsStateWithLifecycle()
    val shakeEnabled by viewModel.shakeEnabled.collectAsStateWithLifecycle()
    val id = viewModel.plantId
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Shake to water. repeatOnLifecycle starts collecting (and so the accelerometer)
    // when the screen is visible and stops it when the app goes to the background.
    // Turning the setting off restarts this effect and skips the listener entirely.
    LaunchedEffect(lifecycleOwner, shakeEnabled) {
        if (!shakeEnabled) return@LaunchedEffect
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.shakes.collect { viewModel.onShake() }
        }
    }
    LaunchedEffect(shakeMessage) {
        // A new shake changes shakeMessage, which restarts this effect and replaces the Snackbar.
        val message = shakeMessage ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message.text,
            actionLabel = message.undo?.let { "Undo" },
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) message.undo?.let(viewModel::onUndoShake)
        viewModel.onShakeMessageShown()
    }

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
        onDeletePhoto = viewModel::onDeletePhoto,
        isDeleting = deleted != null,
        snackbarHostState = snackbarHostState,
        shakeToWater = shakeEnabled,
    )
}

/** The detail screen without its ViewModel: one list in portrait, two panes in landscape. */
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
    onDeletePhoto: (PlantPhoto) -> Unit,
    isDeleting: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    shakeToWater: Boolean = false,
) {
    // rememberSaveable keeps the dialog and the open photo across rotation.
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var openPhotoId by rememberSaveable { mutableStateOf<Long?>(null) }
    val photos = uiState.details?.photos.orEmpty().sortedByDescending { it.takenAt }
    photos.firstOrNull { it.id == openPhotoId }?.let { photo ->
        PhotoViewer(
            photo = photo,
            onDismiss = { openPhotoId = null },
            onDelete = {
                openPhotoId = null
                onDeletePhoto(photo)
            },
        )
    }
    val plantName = uiState.details?.plant?.name ?: "this plant"

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
            title = { Text("Delete $plantName?") },
            text = { Text("Its care history and photos will be deleted too.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    },
                    modifier = Modifier.testTag(TestTags.CONFIRM_DELETE_BUTTON),
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") } },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                        IconButton(onClick = { showDeleteDialog = true }, modifier = Modifier.testTag(TestTags.DELETE_PLANT_BUTTON)) {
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
            else -> {
                val landscape = isLandscape()
                // What the plant is and what to do now: photo, info, watering, actions.
                val infoItems: LazyListScope.() -> Unit = {
                    item {
                        // Newest photo on top; tap it to see it full size.
                        val latest = photos.firstOrNull()
                        PlantImage(
                            filePath = latest?.filePath,
                            contentDescription = latest?.let { "Latest photo of ${details.plant.name}" },
                            iconSize = 64.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                // Shorter in landscape, so the watering card fits on screen too.
                                .then(if (landscape) Modifier.height(112.dp) else Modifier.aspectRatio(16f / 9f))
                                .then(if (latest != null) Modifier.clickable { openPhotoId = latest.id } else Modifier),
                        )
                    }
                    item { InfoTiles(details) }
                    item {
                        WaterCard(
                            status = details.plant.waterStatus(),
                            lastWatered = details.plant.lastWatered?.relative(),
                            wateredToday = uiState.wateredToday,
                            onWateredToday = onWateredToday,
                            shakeHint = shakeToWater && !uiState.wateredToday,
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
                }
                // What has happened: photos over time, notes and the care history.
                val historyItems: LazyListScope.() -> Unit = {
                    item {
                        PhotoTimeline(
                            photos = photos,
                            plantName = details.plant.name,
                            onPhotoClick = { openPhotoId = it.id },
                            onAddPhoto = onAddPhoto,
                        )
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
                val padding16 = PaddingValues(16.dp)
                val spacing = Arrangement.spacedBy(12.dp)
                if (landscape) {
                    // Side by side, each half scrolling on its own.
                    Row(modifier.fillMaxSize()) {
                        LazyColumn(Modifier.weight(1f), contentPadding = padding16, verticalArrangement = spacing, content = infoItems)
                        LazyColumn(Modifier.weight(1f), contentPadding = padding16, verticalArrangement = spacing, content = historyItems)
                    }
                } else {
                    LazyColumn(modifier.fillMaxSize(), contentPadding = padding16, verticalArrangement = spacing) {
                        infoItems()
                        historyItems()
                    }
                }
            }
        }
    }
}

/** Photos side by side, newest first, with the date under each. */
@Composable
private fun PhotoTimeline(
    photos: List<PlantPhoto>,
    plantName: String,
    onPhotoClick: (PlantPhoto) -> Unit,
    onAddPhoto: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Photos (${photos.size})", style = MaterialTheme.typography.titleMedium)
        if (photos.isEmpty()) {
            Text(
                "No photos yet. Add one to track how your plant grows.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(photos, key = { it.id }) { photo ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PlantImage(
                            filePath = photo.filePath,
                            contentDescription = "Photo of $plantName, ${photo.takenAt.dateLabel()}",
                            modifier = Modifier
                                .size(96.dp)
                                .clickable { onPhotoClick(photo) },
                        )
                        Text(photo.takenAt.dateLabel(), style = MaterialTheme.typography.labelSmall)
                    }
                }
                item {
                    OutlinedIconButton(onClick = onAddPhoto, modifier = Modifier.size(96.dp), shape = MaterialTheme.shapes.small) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = "Add photo")
                    }
                }
            }
        }
    }
}

/** One photo full screen, over a dark background. */
@Composable
private fun PhotoViewer(photo: PlantPhoto, onDismiss: () -> Unit, onDelete: () -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this photo?") },
            text = { Text("The image file is removed from your phone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
            Box {
                AsyncImage(
                    model = File(photo.filePath),
                    contentDescription = "Plant photo from ${photo.takenAt.dateLabel()}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close photo", tint = Color.White)
                    }
                    Text(
                        photo.takenAt.dateLabel(),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete photo", tint = Color.White)
                    }
                }
            }
        }
    }
}

private val PHOTO_DATE = DateTimeFormatter.ofPattern("d MMM yyyy")

private fun Instant.dateLabel(): String = atZone(ZoneId.systemDefault()).format(PHOTO_DATE)

/** Room, watering interval and light need, side by side. */
@Composable
private fun InfoTiles(details: PlantWithDetails) {
    val plant = details.plant
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InfoTile("Room", plant.location.ifBlank { "Not set" }, Modifier.weight(1f))
        InfoTile("Water", "Every ${plant.waterEveryDays} days", Modifier.weight(1f))
        InfoTile("Light", plant.lightNeed.label(), Modifier.weight(1f), detail = plant.measuredLux?.formatLux())
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier, detail: String? = null) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall)
            // e.g. the last saved light reading
            detail?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** When the plant needs water next, with the Watered button and the shake hint. */
@Composable
private fun WaterCard(
    status: String,
    lastWatered: String?,
    wateredToday: Boolean,
    onWateredToday: () -> Unit,
    shakeHint: Boolean = false,
) {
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
                if (shakeHint) {
                    Text("Or shake your phone", style = MaterialTheme.typography.labelSmall)
                }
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

/** One care history entry, with a delete button. */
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

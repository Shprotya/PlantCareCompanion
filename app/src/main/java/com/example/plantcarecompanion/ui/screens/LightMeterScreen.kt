package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import com.example.plantcarecompanion.ui.components.isLandscape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.sensors.LightBand
import com.example.plantcarecompanion.sensors.LightLevels
import com.example.plantcarecompanion.sensors.LightVerdict
import com.example.plantcarecompanion.ui.components.EmptyState
import com.example.plantcarecompanion.ui.components.LoadingState
import com.example.plantcarecompanion.ui.components.label
import com.example.plantcarecompanion.ui.theme.PlantCareCompanionTheme
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.LightMeterUiState
import com.example.plantcarecompanion.viewmodel.LightMeterViewModel
import com.example.plantcarecompanion.viewmodel.formatLux

/** Light meter for one plant: connects the ViewModel to [LightMeterContent]. */
@Composable
fun LightMeterScreen(
    onBack: () -> Unit,
    viewModel: LightMeterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    // Lifecycle-aware: collection (and so the sensor) stops when the app is in the background.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }
    LightMeterContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onSaveReading = viewModel::onSaveReading,
    )
}

/** The live lux reading, its band, the verdict and Save reading. Shows a message instead on devices with no light sensor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightMeterContent(
    uiState: LightMeterUiState,
    onBack: () -> Unit,
    onSaveReading: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val isLandscape = isLandscape()
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Light meter")
                        uiState.plant?.let {
                            Text(it.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val plant = uiState.plant
        val modifier = Modifier.padding(padding)
        when {
            // Checked first: no light sensor means nothing else on this screen can work.
            !uiState.sensorAvailable -> EmptyState(
                title = "This device has no light sensor",
                message = "The light meter needs an ambient light sensor, and this device doesn't have one. " +
                    "You can still set the plant's light need by hand in Edit plant.",
                modifier = modifier,
            )
            uiState.isLoading -> LoadingState(modifier)
            plant == null -> EmptyState("Plant not found", "It may have been deleted.", modifier)
            isLandscape -> Row(
                modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiveReading(uiState.lux, Modifier.weight(1f))
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) { ReadingDetails(plant, uiState.lux, onSaveReading) }
            }
            else -> Column(
                modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                LiveReading(uiState.lux, Modifier.fillMaxWidth())
                ReadingDetails(plant, uiState.lux, onSaveReading)
            }
        }
    }
}

/** The big live number and the Low / Medium / Bright band under it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiveReading(lux: Float?, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Outlined.LightMode, contentDescription = null, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = lux?.let { "%,d".format(Math.round(it)) } ?: "–",
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text("lux", style = MaterialTheme.typography.titleMedium)
        if (lux == null) {
            // Some sensors only report when the light changes, so the first value can take a moment.
            Text(
                "Waiting for the light sensor… Move the phone a little.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(16.dp))
        LightBandIndicator(lux?.let(LightLevels::band))
    }
}

/**
 * Low / Medium / Bright with the current band filled in. It only displays, so it's
 * plain text rather than buttons, and TalkBack reads it as one sentence ("Light level: Medium").
 */
@Composable
private fun LightBandIndicator(band: LightBand?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "Light level: ${band?.label ?: "waiting for a reading"}" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LightBand.entries.forEach { entry ->
            val selected = entry == band
            Surface(
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.extraLarge,
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    entry.label,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

/** How the reading compares with the plant's need, the last saved reading, and Save. */
@Composable
private fun ReadingDetails(plant: Plant, lux: Float?, onSaveReading: () -> Unit) {
    if (lux != null) VerdictCard(plant, lux)
    Text(
        text = plant.measuredLux?.let { "Last saved reading: ${it.formatLux()}" } ?: "No reading saved yet.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Button(onClick = onSaveReading, enabled = lux != null, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text("Save reading")
    }
}

/** Says whether the reading suits this plant, and what range it wants. */
@Composable
private fun VerdictCard(plant: Plant, lux: Float) {
    val verdict = LightLevels.verdict(lux, plant.lightNeed)
    val (min, max) = LightLevels.range(plant.lightNeed)
    val wants = if (max == null) "over ${min.formatLux()}" else "${"%,d".format(Math.round(min))}–${max.formatLux()}"
    val (title, container) = when (verdict) {
        LightVerdict.TOO_DIM -> "Too dim for ${plant.name}" to MaterialTheme.colorScheme.tertiaryContainer
        LightVerdict.GOOD -> "Good spot for ${plant.name}" to MaterialTheme.colorScheme.primaryContainer
        LightVerdict.TOO_BRIGHT -> "Too bright for ${plant.name}" to MaterialTheme.colorScheme.errorContainer
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${plant.lightNeed.label()} light: $wants",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Preview of the no-light-sensor message, which the emulator can't show (it always has a sensor). */
@Preview(showBackground = true)
@Composable
private fun NoSensorPreview() {
    PlantCareCompanionTheme {
        LightMeterContent(
            uiState = LightMeterUiState(isLoading = false, sensorAvailable = false),
            onBack = {},
            onSaveReading = {},
        )
    }
}

/** Preview of a reading that is too dim for the plant. */
@Preview(showBackground = true)
@Composable
private fun TooDimPreview() {
    PlantCareCompanionTheme {
        LightMeterContent(
            uiState = LightMeterUiState(
                isLoading = false,
                plant = Plant(name = "Cactus", waterEveryDays = 14, lightNeed = LightNeed.DIRECT),
                lux = 1_800f,
            ),
            onBack = {},
            onSaveReading = {},
        )
    }
}

package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.plantcarecompanion.ui.TestTags
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.ui.components.EmptyState
import com.example.plantcarecompanion.ui.components.LoadingState
import com.example.plantcarecompanion.ui.components.isLandscape
import com.example.plantcarecompanion.ui.components.label
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.EditPlantUiState
import com.example.plantcarecompanion.viewmodel.EditPlantViewModel

/** Suggestions for the dropdowns; the user can also type their own. */
private val SPECIES_SUGGESTIONS = listOf(
    "Monstera deliciosa", "Ficus lyrata (fiddle-leaf fig)", "Epipremnum aureum (pothos)",
    "Sansevieria (snake plant)", "Zamioculcas (ZZ plant)", "Spathiphyllum (peace lily)",
    "Chlorophytum (spider plant)", "Aloe vera", "Cactus", "Basil", "Calathea", "Orchid",
)
private val ROOM_SUGGESTIONS = listOf("Living room", "Bedroom", "Kitchen", "Bathroom", "Office", "Hallway", "Balcony")

/**
 * Add or edit a plant.
 * @param onSaved called with the plant's id once it is saved in Room.
 */
@Composable
fun EditPlantScreen(
    onBack: () -> Unit,
    onSaved: (plantId: Long, wasNew: Boolean) -> Unit,
    viewModel: EditPlantViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigate once, when the ViewModel reports the plant was saved.
    LaunchedEffect(uiState.savedPlantId) {
        uiState.savedPlantId?.let { onSaved(it, !uiState.isEditing) }
    }

    EditPlantContent(
        uiState = uiState,
        onBack = onBack,
        onSave = viewModel::onSave,
        onNameChange = viewModel::onNameChange,
        onSpeciesChange = viewModel::onSpeciesChange,
        onLocationChange = viewModel::onLocationChange,
        onWaterEveryDaysChange = viewModel::onWaterEveryDaysChange,
        onLightNeedChange = viewModel::onLightNeedChange,
        onNotesChange = viewModel::onNotesChange,
    )
}

/** The Add/Edit form without its ViewModel, so it can be previewed and tested with any state. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlantContent(
    uiState: EditPlantUiState,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWaterEveryDaysChange: (String) -> Unit,
    onLightNeedChange: (LightNeed) -> Unit,
    onNotesChange: (String) -> Unit,
) {
    val landscape = isLandscape()
    val formReady = !uiState.isLoading && uiState.loadError == null
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditing) "Edit plant" else "Add plant") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.Close, contentDescription = "Cancel") }
                },
                actions = {
                    // Landscape has little height (less still with the keyboard open), so Save
                    // moves up into the top bar, where it is always on screen.
                    if (landscape && formReady) {
                        Button(onClick = onSave, enabled = !uiState.isSaving, modifier = Modifier.padding(end = 8.dp).testTag(TestTags.SAVE_BUTTON)) {
                            Text("Save plant")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            )
        },
        bottomBar = {
            if (!landscape && formReady) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Cancel") }
                        Button(onClick = onSave, enabled = !uiState.isSaving, modifier = Modifier.weight(1f).testTag(TestTags.SAVE_BUTTON)) {
                            Text("Save plant")
                        }
                    }
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when {
            uiState.isLoading -> LoadingState(modifier)
            uiState.loadError != null -> EmptyState("Plant not found", uiState.loadError, modifier, "Go back", onBack)
            else -> PlantFormFields(
                uiState, onNameChange, onSpeciesChange, onLocationChange,
                onWaterEveryDaysChange, onLightNeedChange, onNotesChange, modifier,
            )
        }
    }
}

/** The form fields: one column in portrait, two columns in landscape. */
@Composable
private fun PlantFormFields(
    uiState: EditPlantUiState,
    onNameChange: (String) -> Unit,
    onSpeciesChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onWaterEveryDaysChange: (String) -> Unit,
    onLightNeedChange: (LightNeed) -> Unit,
    onNotesChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = uiState.form
    val nameError = uiState.nameError.takeIf { uiState.showErrors }
    val intervalError = uiState.intervalError.takeIf { uiState.showErrors }

    val name: @Composable () -> Unit = {
        OutlinedTextField(
            value = form.name,
            onValueChange = onNameChange,
            label = { Text("Name *") },
            modifier = Modifier.fillMaxWidth().testTag(TestTags.NAME_FIELD),
            placeholder = { Text("e.g. Monstera") },
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        )
    }
    val species: @Composable () -> Unit = {
        SuggestionField(
            value = form.species,
            onValueChange = onSpeciesChange,
            label = "Species",
            placeholder = "e.g. Monstera deliciosa",
            suggestions = SPECIES_SUGGESTIONS,
        )
    }
    val room: @Composable () -> Unit = {
        SuggestionField(
            value = form.location,
            onValueChange = onLocationChange,
            label = "Room",
            placeholder = "e.g. Living room",
            suggestions = ROOM_SUGGESTIONS,
        )
    }
    val careRow: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = form.waterEveryDays,
                onValueChange = onWaterEveryDaysChange,
                // Short label plus a "days" suffix, so it fits on one line at large font sizes.
                label = { Text("Water every *") },
                modifier = Modifier.weight(1f).testTag(TestTags.INTERVAL_FIELD),
                suffix = { Text("days") },
                isError = intervalError != null,
                supportingText = { Text(intervalError ?: "${EditPlantUiState.MIN_DAYS}–${EditPlantUiState.MAX_DAYS} days") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            )
            LightNeedField(form.lightNeed, onLightNeedChange, Modifier.weight(1f))
        }
    }
    val notes: @Composable () -> Unit = {
        OutlinedTextField(
            value = form.notes,
            onValueChange = onNotesChange,
            label = { Text("Notes") },
            placeholder = { Text("Anything to remember") },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )
    }

    val scrolling = modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
    if (isLandscape()) {
        // Two columns: what the plant is on the left, how to care for it on the right.
        Row(scrolling, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                name()
                species()
                room()
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                careRow()
                notes()
            }
        }
    } else {
        Column(scrolling, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            name()
            species()
            room()
            careRow()
            notes()
        }
    }
}

/** A text field with a dropdown of suggestions that narrow as the user types. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuggestionField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    suggestions: List<String>,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val matches = suggestions.filter { value.isBlank() || it.contains(value, ignoreCase = true) }

    ExposedDropdownMenuBox(expanded = expanded && matches.isNotEmpty(), onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = value,
            onValueChange = {
                onValueChange(it)
                expanded = true
            },
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
        )
        ExposedDropdownMenu(expanded = expanded && matches.isNotEmpty(), onDismissRequest = { expanded = false }) {
            matches.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** Read-only dropdown for the light need. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LightNeedField(value: LightNeed, onChange: (LightNeed) -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = value.label(),
            onValueChange = {},
            readOnly = true,
            label = { Text("Light need") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            supportingText = { Text(" ") }, // keeps it level with the interval field
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            LightNeed.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label()) },
                    onClick = {
                        onChange(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

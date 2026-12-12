package com.example.plantcarecompanion.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.work.WorkInfo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.plantcarecompanion.data.ThemeChoice
import android.text.format.DateFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import java.time.LocalTime
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.Schedule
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

/** Settings: connects [SettingsViewModel] to the screen content. */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsContent(
        uiState = uiState,
        onShakeToWaterChange = viewModel::onShakeToWaterChange,
        onRunCheckNow = viewModel::onRunCheckNow,
        onThemeChoiceChange = viewModel::onThemeChoiceChange,
        onReminderTimeChange = viewModel::onReminderTimeChange,
    )
}

/** Settings: theme, the daily watering check, and shake to water. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onShakeToWaterChange: (Boolean) -> Unit,
    onRunCheckNow: () -> Unit,
    onThemeChoiceChange: (ThemeChoice) -> Unit,
    onReminderTimeChange: (LocalTime) -> Unit,
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            SectionTitle("Appearance")
            ThemeSection(uiState.themeChoice, onThemeChoiceChange)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Reminders")
            RemindersSection(uiState, onRunCheckNow, onReminderTimeChange)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Sensors")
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

/** A small coloured heading above each group of settings. */
@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
    )
}

/** The daily check's schedule, a "Run check now" button, and the worker's live state. */
@Composable
private fun RemindersSection(
    uiState: SettingsUiState,
    onRunCheckNow: () -> Unit,
    onReminderTimeChange: (LocalTime) -> Unit,
) {
    val context = LocalContext.current
    val time = uiState.reminderTime.format(DateTimeFormatter.ofPattern("HH:mm"))
    // Saveable so the time picker stays open through a rotation.
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    if (showTimePicker) {
        ReminderTimeDialog(
            initial = uiState.reminderTime,
            onDismiss = { showTimePicker = false },
            onConfirm = {
                showTimePicker = false
                onReminderTimeChange(it)
            },
        )
    }
    // The whole row opens the time picker: a big touch target that fits any font size.
    ListItem(
        modifier = Modifier.clickable(onClickLabel = "Change reminder time") { showTimePicker = true },
        headlineContent = { Text("Daily watering check") },
        supportingContent = {
            val next = uiState.nextDailyCheckAt?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("d MMM, HH:mm"))
            }
            Text(
                buildString {
                    append("Every day at $time (tap to change): a notification if any plant needs water.")
                    uiState.dailyCheckState?.let { append("\nState: ${it.label()}") }
                    next?.let { append(" · next run $it") }
                },
            )
        },
        leadingContent = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
        trailingContent = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
    )
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
        Text(
            "Notifications are turned off for this app, so the reminder can't be shown. " +
                "You can turn them on in the phone's settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val running = uiState.runNowState == WorkInfo.State.ENQUEUED || uiState.runNowState == WorkInfo.State.RUNNING
        OutlinedButton(onClick = onRunCheckNow, enabled = !running) { Text("Run check now") }
        Text(
            uiState.runNowState?.let { "Last check: ${it.label()}" } ?: "Not run yet",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** WorkInfo.State as plain words: Enqueued, Running, Succeeded... */
private fun WorkInfo.State.label(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }

/** System / Light / Dark. Saved with DataStore and applied by MainActivity straight away. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSection(choice: ThemeChoice, onChange: (ThemeChoice) -> Unit) {
    ListItem(
        headlineContent = { Text("Theme") },
        supportingContent = { Text("System follows your phone's dark mode setting.") },
        leadingContent = { Icon(Icons.Outlined.Palette, contentDescription = null) },
    )
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        ThemeChoice.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == choice,
                onClick = { onChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, ThemeChoice.entries.size),
            ) { Text(option.label) }
        }
    }
}

/** A Material 3 time picker in a dialog, for the daily reminder time. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(initial: LocalTime, onDismiss: () -> Unit, onConfirm: (LocalTime) -> Unit) {
    val state = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reminder time") },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

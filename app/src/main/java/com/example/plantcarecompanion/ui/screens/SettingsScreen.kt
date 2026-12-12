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
import com.example.plantcarecompanion.work.ReminderScheduler
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.plantcarecompanion.data.ThemeChoice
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
    SettingsContent(
        uiState = uiState,
        onShakeToWaterChange = viewModel::onShakeToWaterChange,
        onRunCheckNow = viewModel::onRunCheckNow,
        onThemeChoiceChange = viewModel::onThemeChoiceChange,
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
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
            SectionTitle("Appearance")
            ThemeSection(uiState.themeChoice, onThemeChoiceChange)
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Reminders")
            RemindersSection(uiState, onRunCheckNow)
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
private fun RemindersSection(uiState: SettingsUiState, onRunCheckNow: () -> Unit) {
    val context = LocalContext.current
    val time = ReminderScheduler.REMINDER_TIME.format(DateTimeFormatter.ofPattern("HH:mm"))
    ListItem(
        headlineContent = { Text("Daily watering check") },
        supportingContent = {
            val next = uiState.nextDailyCheckAt?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("d MMM, HH:mm"))
            }
            Text(
                buildString {
                    append("Every day at $time: a notification if any plant needs water.")
                    uiState.dailyCheckState?.let { append("\nState: ${it.label()}") }
                    next?.let { append(" · next run $it") }
                },
            )
        },
        leadingContent = { Icon(Icons.Outlined.Notifications, contentDescription = null) },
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

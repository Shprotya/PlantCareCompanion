package com.example.plantcarecompanion

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.plantcarecompanion.data.ThemeChoice
import com.example.plantcarecompanion.ui.PlantCareApp
import com.example.plantcarecompanion.ui.theme.PlantCareCompanionTheme

/** The app's only activity. Navigation between screens is handled in Compose by PlantCareApp. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferences = (application as PlantCareApplication).container.userPreferences
        setContent {
            // The theme setting from DataStore; changing it in Settings recolours the app at once.
            val themeChoice by preferences.themeChoice.collectAsStateWithLifecycle(ThemeChoice.SYSTEM)
            val darkTheme = when (themeChoice) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            // Status and navigation bar icons follow the app's theme, not only the phone's,
            // so they stay readable when the two differ.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
                onDispose {}
            }
            PlantCareCompanionTheme(darkTheme = darkTheme) {
                PlantCareApp()
            }
        }
    }

    private companion object {
        // The default scrims enableEdgeToEdge uses for 3-button navigation bars.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

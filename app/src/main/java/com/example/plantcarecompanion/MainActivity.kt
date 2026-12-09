package com.example.plantcarecompanion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.plantcarecompanion.ui.PlantCareApp
import com.example.plantcarecompanion.ui.theme.PlantCareCompanionTheme

/** The app's only activity. Navigation between screens is handled in Compose by PlantCareApp. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlantCareCompanionTheme {
                PlantCareApp()
            }
        }
    }
}

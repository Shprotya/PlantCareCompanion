package com.example.plantcarecompanion.ui.components

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * The one way the app decides between portrait and landscape layouts.
 *
 * It reads the orientation from LocalConfiguration, so Compose redraws the screen
 * when the phone rotates. Orientation (rather than window size classes) fits this
 * app because it only targets phones, where the choice is always "tall" or "wide".
 */
@Composable
fun isLandscape(): Boolean =
    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

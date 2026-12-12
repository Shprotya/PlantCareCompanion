package com.example.plantcarecompanion.ui.screens

import android.content.res.Configuration
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.example.plantcarecompanion.ui.components.CameraPermissionGate
import com.example.plantcarecompanion.ui.components.CameraPreview
import com.example.plantcarecompanion.ui.components.EmptyState

/**
 * Take a photo of one plant. Portrait: preview with the controls along the bottom.
 * Landscape: preview with the controls in a side column, so nothing covers the shutter.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(plantId: Long, onBack: () -> Unit) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    // Which camera is in use. Kept here, outside the Scaffold, so it survives rotation:
    // the Scaffold's layout changes between portrait and landscape.
    var lensFacing by rememberSaveable { mutableStateOf(CameraSelector.LENS_FACING_BACK) }

    Scaffold(
        topBar = {
            if (!isLandscape) {
                TopAppBar(
                    title = { Text("Add photo") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                )
            }
        },
        contentWindowInsets = if (isLandscape) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            CameraPermissionGate {
                CameraContent(
                    isLandscape = isLandscape,
                    lensFacing = lensFacing,
                    onLensChange = { lensFacing = it },
                    onBack = onBack,
                )
            }
        }
    }
}

@Composable
private fun CameraContent(
    isLandscape: Boolean,
    lensFacing: Int,
    onLensChange: (Int) -> Unit,
    onBack: () -> Unit,
) {
    var hasBack by remember { mutableStateOf(true) }
    var hasFront by remember { mutableStateOf(true) }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    }

    if (!hasBack && !hasFront) {
        EmptyState("No camera found", "This device doesn't have a camera.", actionLabel = "Go back", onAction = onBack)
        return
    }

    val preview: @Composable (Modifier) -> Unit = { modifier ->
        CameraPreview(
            lensFacing = lensFacing,
            imageCapture = imageCapture,
            onCamerasFound = { back, front ->
                hasBack = back
                hasFront = front
            },
            modifier = modifier,
        )
    }
    val switchButton: @Composable () -> Unit = {
        if (hasBack && hasFront) {
            FilledTonalIconButton(
                onClick = {
                    onLensChange(
                        if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        },
                    )
                },
                modifier = Modifier.size(56.dp),
            ) { Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera") }
        } else {
            Spacer(Modifier.size(56.dp))
        }
    }

    if (isLandscape) {
        Row(Modifier.fillMaxSize().background(Color.Black)) {
            preview(Modifier.weight(1f).fillMaxHeight())
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                switchButton()
            }
        }
    } else {
        Column(Modifier.fillMaxSize().background(Color.Black)) {
            preview(Modifier.weight(1f).fillMaxWidth())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(24.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) { switchButton() }
        }
    }
}

package com.example.plantcarecompanion.ui.screens

import android.content.Context
import com.example.plantcarecompanion.ui.components.isLandscape
import android.util.Log
import androidx.camera.core.ImageCaptureException
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.plantcarecompanion.data.PhotoStorage
import com.example.plantcarecompanion.viewmodel.AppViewModelProvider
import com.example.plantcarecompanion.viewmodel.CameraViewModel
import java.io.File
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
fun CameraScreen(
    onBack: () -> Unit,
    viewModel: CameraViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Saved in Room: back to Plant detail, where the new photo shows.
    LaunchedEffect(uiState.saved) { if (uiState.saved) onBack() }
    // Capture failed: say so, and stay on the camera.
    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onErrorShown()
        }
    }

    val isLandscape = isLandscape()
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = if (isLandscape) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
            CameraPermissionGate {
                CameraContent(
                    isLandscape = isLandscape,
                    lensFacing = lensFacing,
                    onLensChange = { lensFacing = it },
                    onBack = onBack,
                    isCapturing = uiState.isCapturing,
                    onCapture = { imageCapture ->
                        val file = PhotoStorage.newPhotoFile(context, viewModel.plantId)
                        viewModel.onCaptureStarted()
                        takePhoto(context, imageCapture, file, mirror = lensFacing == CameraSelector.LENS_FACING_FRONT,
                            onSaved = { viewModel.onPhotoSaved(file.absolutePath) },
                            onError = { viewModel.onCaptureFailed("Couldn't save the photo. Try again.") },
                        )
                    },
                )
            }
        }
    }
}

/** The preview with the shutter and switch-camera buttons, at the bottom in portrait and at the side in landscape. */
@Composable
private fun CameraContent(
    isLandscape: Boolean,
    lensFacing: Int,
    onLensChange: (Int) -> Unit,
    onBack: () -> Unit,
    isCapturing: Boolean,
    onCapture: (ImageCapture) -> Unit,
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

    val shutter: @Composable () -> Unit = {
        ShutterButton(enabled = !isCapturing, onClick = { onCapture(imageCapture) })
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
                shutter()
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.size(56.dp)) // balances the switch button, so the shutter is centred
                shutter()
                switchButton()
            }
        }
    }
}

/** Big round shutter button. Disabled while a photo is being saved, so it can't be pressed twice. */
@Composable
private fun ShutterButton(enabled: Boolean, onClick: () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        FilledIconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(76.dp),
            shape = CircleShape,
        ) { Icon(Icons.Filled.PhotoCamera, contentDescription = "Take photo", modifier = Modifier.size(32.dp)) }
        if (!enabled) CircularProgressIndicator(Modifier.size(84.dp))
    }
}

/**
 * Saves one picture to [file]. CameraX calls back on the main thread.
 * Front-camera photos are mirrored so they look like the preview did.
 */
private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    file: File,
    mirror: Boolean,
    onSaved: () -> Unit,
    onError: (ImageCaptureException) -> Unit,
) {
    val metadata = ImageCapture.Metadata().apply { isReversedHorizontal = mirror }
    val options = ImageCapture.OutputFileOptions.Builder(file).setMetadata(metadata).build()
    imageCapture.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) = onSaved()

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraScreen", "Photo capture failed", exception)
                file.delete()
                onError(exception)
            }
        },
    )
}

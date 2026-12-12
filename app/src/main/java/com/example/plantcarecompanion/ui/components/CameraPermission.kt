package com.example.plantcarecompanion.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/** The three cases the camera screen has to handle. */
enum class PermissionStatus { GRANTED, DENIED, DENIED_FOREVER }

/**
 * Asks for the camera permission the first time the screen opens, and shows
 * [content] once it's granted. Otherwise it shows a message:
 * - denied: a button to ask again;
 * - denied forever ("Don't ask again", or denied twice on Android 11+): the system
 *   won't show the dialog any more, so the button opens the app's settings page.
 * The status is checked again when the user comes back from settings.
 */
@Composable
fun CameraPermissionGate(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var status by rememberSaveable { mutableStateOf(if (context.hasCameraPermission()) PermissionStatus.GRANTED else null) }
    var hasAsked by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasAsked = true
        status = when {
            granted -> PermissionStatus.GRANTED
            context.findActivity()?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == true ->
                PermissionStatus.DENIED
            else -> PermissionStatus.DENIED_FOREVER
        }
    }

    // First visit: ask straight away.
    LaunchedEffect(Unit) {
        if (status == null && !hasAsked) launcher.launch(Manifest.permission.CAMERA)
    }

    // Coming back from the settings page: the user may have allowed it there.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && context.hasCameraPermission()) {
                status = PermissionStatus.GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    when (status) {
        PermissionStatus.GRANTED -> content()
        PermissionStatus.DENIED -> EmptyState(
            title = "Camera access needed",
            message = "Plant Care Companion uses the camera only to take photos of your plants.",
            actionLabel = "Allow camera",
            onAction = { launcher.launch(Manifest.permission.CAMERA) },
        )
        PermissionStatus.DENIED_FOREVER -> EmptyState(
            title = "Camera is turned off",
            message = "Camera access was denied. To take plant photos, allow it in the app's settings.",
            actionLabel = "Open settings",
            onAction = { context.openAppSettings() },
        )
        null -> LoadingState() // waiting for the system dialog
    }
}

private fun Context.hasCameraPermission() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

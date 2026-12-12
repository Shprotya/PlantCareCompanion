package com.example.plantcarecompanion.ui.components

import android.content.Context
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Live camera preview. A CameraX PreviewView sits inside AndroidView, and the
 * Preview and ImageCapture use cases are bound to this screen's lifecycle, so the
 * camera turns off when the screen is left or the app goes to the background.
 *
 * @param lensFacing CameraSelector.LENS_FACING_BACK or LENS_FACING_FRONT. Changing it rebinds.
 * @param onCamerasFound reports which lenses this device has, so the screen can hide the toggle.
 */
@Composable
fun CameraPreview(
    lensFacing: Int,
    imageCapture: ImageCapture,
    onCamerasFound: (hasBack: Boolean, hasFront: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    LaunchedEffect(lensFacing, lifecycleOwner) {
        val provider = context.cameraProvider()
        val hasBack = provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
        val hasFront = provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
        onCamerasFound(hasBack, hasFront)

        // Fall back to whichever camera exists.
        val selector = when {
            lensFacing == CameraSelector.LENS_FACING_FRONT && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
            hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
            hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
            else -> return@LaunchedEffect
        }
        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
        try {
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
        } catch (e: Exception) {
            Log.e("CameraPreview", "Couldn't start the camera", e)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            ProcessCameraProvider.getInstance(context).let { future ->
                future.addListener({ future.get().unbindAll() }, ContextCompat.getMainExecutor(context))
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

/** Waits for CameraX's provider without blocking the main thread. */
private suspend fun Context.cameraProvider(): ProcessCameraProvider =
    suspendCancellableCoroutine { cont ->
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                cont.resume(future.get())
            } catch (e: Exception) {
                cont.resumeWithException(e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

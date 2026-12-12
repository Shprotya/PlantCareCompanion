package com.example.plantcarecompanion.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlin.math.sqrt

/**
 * Turns the accelerometer into "shake" events.
 *
 * A shake is when the total acceleration goes over [SHAKE_THRESHOLD_G] times
 * gravity. Holding the phone still reads about 1 g, so normal handling never
 * triggers it. After a shake, further peaks are ignored for [DEBOUNCE_MS], so one
 * vigorous shake (which has several peaks) only counts once.
 */
class ShakeDetector(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val isAvailable: Boolean get() = sensor != null

    /** Emits once per shake. Listens only while collected. Emits nothing without an accelerometer. */
    val shakes: Flow<Unit> = sensor?.let { accelerometer ->
        callbackFlow {
            var lastShakeAt = 0L
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val (x, y, z) = event.values
                    val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                    val now = System.currentTimeMillis()
                    if (gForce > SHAKE_THRESHOLD_G && now - lastShakeAt > DEBOUNCE_MS) {
                        lastShakeAt = now
                        trySend(Unit)
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            awaitClose { sensorManager.unregisterListener(listener) }
        }
    } ?: emptyFlow()

    companion object {
        const val SHAKE_THRESHOLD_G = 2.5f
        const val DEBOUNCE_MS = 1_000L
    }
}

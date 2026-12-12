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

/**
 * Turns the accelerometer into "shake" events.
 *
 * A shake is when the total acceleration goes over 2.5 times gravity. Holding the
 * phone still reads about 1 g, so normal handling never triggers it. After a shake,
 * further peaks are ignored for 1 second, so one vigorous shake (which has several
 * peaks) only counts once. The check itself is in [ShakeCounter].
 */
class ShakeDetector(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    val isAvailable: Boolean get() = sensor != null

    /** Emits once per shake. Listens only while collected. Emits nothing without an accelerometer. */
    val shakes: Flow<Unit> = sensor?.let { accelerometer ->
        callbackFlow {
            val counter = ShakeCounter()
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val (x, y, z) = event.values
                    if (counter.isShake(x, y, z, System.currentTimeMillis())) trySend(Unit)
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
            awaitClose { sensorManager.unregisterListener(listener) }
        }
    } ?: emptyFlow()
}

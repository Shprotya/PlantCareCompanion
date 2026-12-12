package com.example.plantcarecompanion.sensors

import kotlin.math.sqrt

/**
 * The decision part of shake detection, kept apart from the sensor so it can be
 * unit tested with made-up readings and times.
 *
 * A reading counts as a shake when the total acceleration is over [thresholdG] times
 * gravity and the last shake was more than [debounceMs] ago.
 */
class ShakeCounter(
    private val thresholdG: Float = SHAKE_THRESHOLD_G,
    private val debounceMs: Long = DEBOUNCE_MS,
) {
    private var lastShakeAt: Long? = null

    /** @param x, y, z acceleration in m/s² @param nowMs the time of the reading */
    fun isShake(x: Float, y: Float, z: Float, nowMs: Long): Boolean {
        val gForce = sqrt(x * x + y * y + z * z) / GRAVITY
        val last = lastShakeAt
        if (gForce <= thresholdG || (last != null && nowMs - last <= debounceMs)) return false
        lastShakeAt = nowMs
        return true
    }

    companion object {
        const val SHAKE_THRESHOLD_G = 2.5f
        const val DEBOUNCE_MS = 1_000L

        /** Same value as SensorManager.GRAVITY_EARTH, without needing Android in tests. */
        const val GRAVITY = 9.80665f
    }
}

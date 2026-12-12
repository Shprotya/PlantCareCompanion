package com.example.plantcarecompanion.sensors

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** U4: the shake threshold (2.5 g) and the 1 second debounce. */
class ShakeCounterTest {

    private val still = floatArrayOf(0f, 9.8f, 0f)    // phone lying still: about 1 g
    private val shake = floatArrayOf(30f, 0f, 9.8f)   // about 3.2 g

    private fun ShakeCounter.read(values: FloatArray, at: Long) = isShake(values[0], values[1], values[2], at)

    @Test
    fun holdingThePhoneStill_isNotAShake() {
        assertFalse(ShakeCounter().read(still, at = 0))
    }

    @Test
    fun strongMovement_isAShake() {
        assertTrue(ShakeCounter().read(shake, at = 0))
    }

    @Test
    fun peaksWithinOneSecond_countOnce() {
        val counter = ShakeCounter()
        assertTrue(counter.read(shake, at = 10_000))
        assertFalse(counter.read(shake, at = 10_400))
        assertFalse(counter.read(shake, at = 11_000))
        assertTrue(counter.read(shake, at = 11_001))
    }
}

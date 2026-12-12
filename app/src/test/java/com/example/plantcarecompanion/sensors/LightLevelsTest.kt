package com.example.plantcarecompanion.sensors

import com.example.plantcarecompanion.data.local.LightNeed
import org.junit.Assert.assertEquals
import org.junit.Test

/** U3: turning a lux reading into Low/Medium/Bright and a verdict for the plant. */
class LightLevelsTest {

    @Test
    fun band_switchesAtTheThresholds() {
        assertEquals(LightBand.LOW, LightLevels.band(0f))
        assertEquals(LightBand.LOW, LightLevels.band(2_499f))
        assertEquals(LightBand.MEDIUM, LightLevels.band(2_500f))
        assertEquals(LightBand.MEDIUM, LightLevels.band(9_999f))
        assertEquals(LightBand.BRIGHT, LightLevels.band(10_000f))
    }

    @Test
    fun verdict_comparesTheReadingWithThePlantsNeed() {
        assertEquals(LightVerdict.TOO_DIM, LightLevels.verdict(600f, LightNeed.MEDIUM))
        assertEquals(LightVerdict.GOOD, LightLevels.verdict(5_200f, LightNeed.MEDIUM))
        assertEquals(LightVerdict.TOO_BRIGHT, LightLevels.verdict(16_000f, LightNeed.MEDIUM))
    }

    @Test
    fun directSun_hasNoUpperLimit() {
        assertEquals(LightVerdict.GOOD, LightLevels.verdict(100_000f, LightNeed.DIRECT))
    }
}

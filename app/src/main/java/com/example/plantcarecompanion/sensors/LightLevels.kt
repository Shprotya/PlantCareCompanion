package com.example.plantcarecompanion.sensors

import com.example.plantcarecompanion.data.local.LightNeed

/** The three bands the light meter shows. */
enum class LightBand(val label: String) { LOW("Low"), MEDIUM("Medium"), BRIGHT("Bright") }

/** How a reading compares with what the plant wants. */
enum class LightVerdict { TOO_DIM, GOOD, TOO_BRIGHT }

/**
 * My own thresholds, based on common houseplant light guides
 * (a few hundred lux in a dim corner, 10,000+ lux next to a bright window,
 * 20,000+ lux in direct sun):
 *
 * - Low: under 2,500 lux
 * - Medium: 2,500 to 10,000 lux
 * - Bright: 10,000 lux and over
 */
object LightLevels {
    const val LOW_MAX = 2_500f
    const val MEDIUM_MAX = 10_000f

    /** Which of the three bands a reading falls in. */
    fun band(lux: Float): LightBand = when {
        lux < LOW_MAX -> LightBand.LOW
        lux < MEDIUM_MAX -> LightBand.MEDIUM
        else -> LightBand.BRIGHT
    }

    /** The lux range each light need is happy with. null max = no upper limit. */
    fun range(need: LightNeed): Pair<Float, Float?> = when (need) {
        LightNeed.LOW -> 250f to LOW_MAX
        LightNeed.MEDIUM -> LOW_MAX to MEDIUM_MAX
        LightNeed.BRIGHT_INDIRECT -> MEDIUM_MAX to 20_000f
        LightNeed.DIRECT -> 20_000f to null
    }

    /** Too dim, good or too bright for a plant with this light need. */
    fun verdict(lux: Float, need: LightNeed): LightVerdict {
        val (min, max) = range(need)
        return when {
            lux < min -> LightVerdict.TOO_DIM
            max != null && lux > max -> LightVerdict.TOO_BRIGHT
            else -> LightVerdict.GOOD
        }
    }
}

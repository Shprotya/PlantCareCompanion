package com.example.plantcarecompanion.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/** How much light a plant wants. Room stores enums as their name (TEXT). */
enum class LightNeed { LOW, MEDIUM, BRIGHT_INDIRECT, DIRECT }

/**
 * One houseplant. One plant has many [CareLog]s and many [PlantPhoto]s.
 *
 * @param lastWatered null if the plant has never been watered, which counts as due.
 * @param measuredLux the last reading saved from the Light meter, null if never measured.
 */
@Entity(tableName = "plants")
data class Plant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val species: String = "",
    val location: String = "",
    val waterEveryDays: Int,
    val lastWatered: LocalDate? = null,
    val lightNeed: LightNeed = LightNeed.MEDIUM,
    val measuredLux: Float? = null,
    val notes: String = "",
    val createdAt: Instant = Instant.now(),
)

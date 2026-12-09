package com.example.plantcarecompanion.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** A plant together with all its care logs and photos, for the Plant detail screen. */
data class PlantWithDetails(
    @Embedded val plant: Plant,
    @Relation(parentColumn = "id", entityColumn = "plantId")
    val logs: List<CareLog>,
    @Relation(parentColumn = "id", entityColumn = "plantId")
    val photos: List<PlantPhoto>,
)

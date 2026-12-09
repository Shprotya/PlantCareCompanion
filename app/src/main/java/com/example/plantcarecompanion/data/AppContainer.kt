package com.example.plantcarecompanion.data

import android.content.Context
import com.example.plantcarecompanion.data.local.PlantDatabase

/**
 * A simple manual dependency container. It's created once in [PlantCareApplication]
 * and gives ViewModels and the reminder worker the same repository.
 */
class AppContainer(context: Context) {
    private val database = PlantDatabase.getDatabase(context)

    val plantRepository: PlantRepository by lazy {
        PlantRepository(database.plantDao(), database.careLogDao(), database.plantPhotoDao())
    }
}

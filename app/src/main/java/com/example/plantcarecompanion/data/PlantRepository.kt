package com.example.plantcarecompanion.data

import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareLogDao
import com.example.plantcarecompanion.data.local.CareType
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.data.local.PlantDao
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.data.local.PlantPhotoDao
import com.example.plantcarecompanion.data.local.PlantWithDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

/**
 * The single place the rest of the app gets plant data from.
 * ViewModels and the reminder worker talk to this class, never to the DAOs directly.
 */
class PlantRepository(
    private val plantDao: PlantDao,
    private val careLogDao: CareLogDao,
    private val photoDao: PlantPhotoDao,
) {
    // ----- Plants -----
    fun getAllPlants(): Flow<List<Plant>> = plantDao.getAll()

    fun getPlant(id: Long): Flow<Plant?> = plantDao.getById(id)

    fun getPlantWithDetails(id: Long): Flow<PlantWithDetails?> = plantDao.getWithDetails(id)

    /** Plants that need water on [today], kept up to date (for the Home screen). */
    fun getPlantsDueForWater(today: LocalDate = LocalDate.now()): Flow<List<Plant>> =
        plantDao.getDueForWater(today)

    /** The same list read once, for the background worker. */
    suspend fun getPlantsDueForWaterOnce(today: LocalDate = LocalDate.now()): List<Plant> =
        plantDao.getDueForWaterOnce(today)

    /** @return the new plant's id. */
    suspend fun addPlant(plant: Plant): Long = plantDao.insert(plant)

    suspend fun updatePlant(plant: Plant) = plantDao.update(plant)

    /** Also deletes the plant's logs and photo rows (CASCADE). */
    suspend fun deletePlant(plant: Plant) = plantDao.delete(plant)

    /**
     * Undo for a delete: puts the plant back with the same id, then its logs and
     * photo rows, which CASCADE removed with it.
     */
    suspend fun restorePlant(details: PlantWithDetails) {
        plantDao.insert(details.plant)
        details.logs.forEach { careLogDao.insert(it) }
        details.photos.forEach { photoDao.insert(it) }
    }

    /**
     * Marks a plant as watered on [date]: updates its last-watered date and
     * adds a WATER entry to its care history.
     */
    suspend fun markWatered(plant: Plant, date: LocalDate = LocalDate.now()): CareLog {
        plantDao.update(plant.copy(lastWatered = date))
        val log = CareLog(plantId = plant.id, type = CareType.WATER, date = date)
        return log.copy(id = careLogDao.insert(log))
    }

    /** Undo for [markWatered]: puts back the old last-watered date and removes the log it added. */
    suspend fun undoWatered(plant: Plant, previousLastWatered: LocalDate?, log: CareLog) {
        plantDao.update(plant.copy(lastWatered = previousLastWatered))
        careLogDao.delete(log)
    }

    // ----- Care logs -----
    fun getLogsForPlant(plantId: Long): Flow<List<CareLog>> = careLogDao.getForPlant(plantId)

    suspend fun addLog(log: CareLog): Long = careLogDao.insert(log)

    suspend fun deleteLog(log: CareLog) = careLogDao.delete(log)

    // ----- Photos -----
    fun getPhotosForPlant(plantId: Long): Flow<List<PlantPhoto>> = photoDao.getForPlant(plantId)

    /** plantId -> file path of that plant's newest photo. */
    fun getLatestPhotoPaths(): Flow<Map<Long, String>> =
        photoDao.getLatestPerPlant().map { photos -> photos.associate { it.plantId to it.filePath } }

    suspend fun addPhoto(photo: PlantPhoto): Long = photoDao.insert(photo)

    /** Removes the photo's row and its image file. */
    suspend fun deletePhoto(photo: PlantPhoto) {
        photoDao.delete(photo)
        deleteFiles(listOf(photo))
    }

    /**
     * Deletes image files from storage. Used for a deleted photo, and for a deleted
     * plant's photos once its Undo snackbar has gone.
     */
    suspend fun deleteFiles(photos: List<PlantPhoto>) = withContext(Dispatchers.IO) {
        photos.forEach { File(it.filePath).delete() }
    }
}

package com.example.plantcarecompanion.fake

import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareLogDao
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.data.local.PlantDao
import com.example.plantcarecompanion.data.local.PlantPhoto
import com.example.plantcarecompanion.data.local.PlantPhotoDao
import com.example.plantcarecompanion.data.local.PlantWithDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** In-memory stand-ins for the Room DAOs, so ViewModels can be tested on the JVM. */
class FakePlantDao : PlantDao {
    val plants = MutableStateFlow<List<Plant>>(emptyList())
    private var nextId = 1L

    override suspend fun insert(plant: Plant): Long {
        val id = if (plant.id == 0L) nextId++ else plant.id
        plants.value = plants.value + plant.copy(id = id)
        return id
    }

    override suspend fun update(plant: Plant) {
        plants.value = plants.value.map { if (it.id == plant.id) plant else it }
    }

    override suspend fun delete(plant: Plant) {
        plants.value = plants.value.filterNot { it.id == plant.id }
    }

    override fun getAll(): Flow<List<Plant>> = plants.map { list -> list.sortedBy { it.name.lowercase() } }

    override fun getById(id: Long): Flow<Plant?> = plants.map { list -> list.find { it.id == id } }

    private fun isDue(plant: Plant, today: LocalDate) =
        plant.lastWatered == null || !plant.lastWatered.plusDays(plant.waterEveryDays.toLong()).isAfter(today)

    override fun getDueForWater(today: LocalDate): Flow<List<Plant>> = plants.map { list -> list.filter { isDue(it, today) } }

    override suspend fun getDueForWaterOnce(today: LocalDate): List<Plant> = plants.value.filter { isDue(it, today) }

    override fun getWithDetails(id: Long): Flow<PlantWithDetails?> =
        plants.map { list -> list.find { it.id == id }?.let { PlantWithDetails(it, emptyList(), emptyList()) } }
}

class FakeCareLogDao : CareLogDao {
    val logs = MutableStateFlow<List<CareLog>>(emptyList())
    override suspend fun insert(log: CareLog): Long {
        val id = logs.value.size + 1L
        logs.value = logs.value + log.copy(id = id)
        return id
    }
    override suspend fun delete(log: CareLog) { logs.value = logs.value.filterNot { it.id == log.id } }
    override fun getForPlant(plantId: Long): Flow<List<CareLog>> = logs.map { l -> l.filter { it.plantId == plantId } }
}

class FakePlantPhotoDao : PlantPhotoDao {
    private val photos = MutableStateFlow<List<PlantPhoto>>(emptyList())
    override suspend fun insert(photo: PlantPhoto): Long { photos.value = photos.value + photo; return photos.value.size.toLong() }
    override suspend fun delete(photo: PlantPhoto) { photos.value = photos.value - photo }
    override fun getForPlant(plantId: Long): Flow<List<PlantPhoto>> = photos.map { p -> p.filter { it.plantId == plantId } }
    override fun getLatestPerPlant(): Flow<List<PlantPhoto>> = photos
}

/** A real PlantRepository backed by the fakes above. */
fun fakeRepository(plantDao: FakePlantDao = FakePlantDao()) =
    PlantRepository(plantDao, FakeCareLogDao(), FakePlantPhotoDao())

package com.example.plantcarecompanion.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantPhotoDao {

    @Insert
    suspend fun insert(photo: PlantPhoto): Long

    @Delete
    suspend fun delete(photo: PlantPhoto)

    /** Oldest first, so the photo timeline reads left to right. */
    @Query("SELECT * FROM plant_photos WHERE plantId = :plantId ORDER BY takenAt")
    fun getForPlant(plantId: Long): Flow<List<PlantPhoto>>

    /** Each plant's newest photo, used as the image on plant cards. */
    @Query(
        """
        SELECT * FROM plant_photos AS p
        WHERE takenAt = (SELECT MAX(takenAt) FROM plant_photos WHERE plantId = p.plantId)
        """
    )
    fun getLatestPerPlant(): Flow<List<PlantPhoto>>
}

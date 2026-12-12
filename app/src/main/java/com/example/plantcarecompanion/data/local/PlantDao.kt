package com.example.plantcarecompanion.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Room queries for plants. Reads return Flows, so screens update by themselves when the table changes. */
@Dao
interface PlantDao {

    /** @return the new plant's id. */
    @Insert
    suspend fun insert(plant: Plant): Long

    @Update
    suspend fun update(plant: Plant)

    @Delete
    suspend fun delete(plant: Plant)

    /** Every plant, A–Z ignoring case. */
    @Query("SELECT * FROM plants ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Plant>>

    @Query("SELECT * FROM plants WHERE id = :id")
    fun getById(id: Long): Flow<Plant?>

    /**
     * Plants due for water on [today]: never watered, or last watered + interval is
     * today or earlier. Dates are stored as day numbers, so this is plain arithmetic.
     */
    @Query(
        """
        SELECT * FROM plants
        WHERE lastWatered IS NULL OR lastWatered + waterEveryDays <= :today
        ORDER BY name COLLATE NOCASE
        """
    )
    fun getDueForWater(today: LocalDate): Flow<List<Plant>>

    /** One-off read of the due plants, for the background worker (no Flow needed). */
    @Query("SELECT * FROM plants WHERE lastWatered IS NULL OR lastWatered + waterEveryDays <= :today")
    suspend fun getDueForWaterOnce(today: LocalDate): List<Plant>

    /** A plant with its logs and photos, read in one transaction so they stay consistent. */
    @Transaction
    @Query("SELECT * FROM plants WHERE id = :id")
    fun getWithDetails(id: Long): Flow<PlantWithDetails?>
}

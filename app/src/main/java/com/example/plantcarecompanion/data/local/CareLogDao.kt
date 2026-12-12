package com.example.plantcarecompanion.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Room queries for care history entries (watered, fed, repotted). */
@Dao
interface CareLogDao {

    @Insert
    suspend fun insert(log: CareLog): Long

    @Delete
    suspend fun delete(log: CareLog)

    /** Newest first. */
    @Query("SELECT * FROM care_logs WHERE plantId = :plantId ORDER BY date DESC, id DESC")
    fun getForPlant(plantId: Long): Flow<List<CareLog>>
}

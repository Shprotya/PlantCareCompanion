package com.example.plantcarecompanion.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

/** The kinds of care that can be logged on a plant's history. */
enum class CareType { WATER, FEED, REPOT }

/** One care action for a plant. Deleted automatically when its plant is deleted. */
@Entity(
    tableName = "care_logs",
    foreignKeys = [
        ForeignKey(
            entity = Plant::class,
            parentColumns = ["id"],
            childColumns = ["plantId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("plantId")],
)
data class CareLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val plantId: Long,
    val type: CareType,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
)

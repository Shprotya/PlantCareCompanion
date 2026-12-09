package com.example.plantcarecompanion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** The app's Room database. There is only ever one instance, made by [getDatabase]. */
@Database(
    entities = [Plant::class, CareLog::class, PlantPhoto::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class PlantDatabase : RoomDatabase() {

    abstract fun plantDao(): PlantDao
    abstract fun careLogDao(): CareLogDao
    abstract fun plantPhotoDao(): PlantPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: PlantDatabase? = null

        /** Returns the single database instance, creating it the first time it's needed. */
        fun getDatabase(context: Context): PlantDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    "plant_database",
                ).build().also { INSTANCE = it }
            }
    }
}

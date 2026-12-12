package com.example.plantcarecompanion.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.plantcarecompanion.data.local.CareLog
import com.example.plantcarecompanion.data.local.CareType
import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.data.local.PlantDatabase
import com.example.plantcarecompanion.data.local.PlantPhoto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** R1–R5: the Room DAOs against a fresh in-memory database (the app's real data is never touched). */
@RunWith(AndroidJUnit4::class)
class PlantDaoTest {

    private lateinit var db: PlantDatabase
    private val today = LocalDate.of(2026, 12, 12)

    @Before
    fun createDb() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PlantDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() = db.close()

    @Test
    fun insertAndReadBack() = runTest {
        val id = db.plantDao().insert(Plant(name = "Basil", waterEveryDays = 2, lightNeed = LightNeed.BRIGHT_INDIRECT, lastWatered = today))
        val plant = db.plantDao().getById(id).first()!!
        assertEquals("Basil", plant.name)
        assertEquals(LightNeed.BRIGHT_INDIRECT, plant.lightNeed)
        assertEquals(today, plant.lastWatered) // LocalDate goes through the type converter
    }

    @Test
    fun updateChangesTheRow() = runTest {
        val id = db.plantDao().insert(Plant(name = "Fern", waterEveryDays = 3))
        db.plantDao().update(Plant(id = id, name = "Boston fern", waterEveryDays = 4))
        val plant = db.plantDao().getById(id).first()!!
        assertEquals("Boston fern", plant.name)
        assertEquals(4, plant.waterEveryDays)
    }

    @Test
    fun deleteRemovesThePlant() = runTest {
        val id = db.plantDao().insert(Plant(name = "Cactus", waterEveryDays = 21))
        db.plantDao().delete(db.plantDao().getById(id).first()!!)
        assertNull(db.plantDao().getById(id).first())
        assertTrue(db.plantDao().getAll().first().isEmpty())
    }

    @Test
    fun deletingAPlant_cascadesToItsLogsAndPhotos() = runTest {
        val id = db.plantDao().insert(Plant(name = "Monstera", waterEveryDays = 7))
        db.careLogDao().insert(CareLog(plantId = id, type = CareType.WATER, date = today))
        db.plantPhotoDao().insert(PlantPhoto(plantId = id, filePath = "/photos/1.jpg"))
        assertEquals(1, db.careLogDao().getForPlant(id).first().size)

        db.plantDao().delete(db.plantDao().getById(id).first()!!)

        assertTrue(db.careLogDao().getForPlant(id).first().isEmpty())
        assertTrue(db.plantPhotoDao().getForPlant(id).first().isEmpty())
    }

    @Test
    fun dueForWater_includesNeverWateredAndDueOrOverdue_only() = runTest {
        val dao = db.plantDao()
        dao.insert(Plant(name = "Never watered", waterEveryDays = 7))
        dao.insert(Plant(name = "Due today", waterEveryDays = 3, lastWatered = today.minusDays(3)))
        dao.insert(Plant(name = "Overdue", waterEveryDays = 1, lastWatered = today.minusDays(5)))
        dao.insert(Plant(name = "Not yet", waterEveryDays = 7, lastWatered = today.minusDays(2)))

        val due = dao.getDueForWater(today).first().map { it.name }

        assertEquals(listOf("Due today", "Never watered", "Overdue"), due) // sorted by name
        assertEquals(3, dao.getDueForWaterOnce(today).size)
    }
}

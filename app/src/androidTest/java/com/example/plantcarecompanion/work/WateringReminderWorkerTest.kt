package com.example.plantcarecompanion.work

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.data.local.PlantDatabase
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** W1: the watering worker succeeds and counts the plants that are due. */
@RunWith(AndroidJUnit4::class)
class WateringReminderWorkerTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var db: PlantDatabase
    private lateinit var repository: PlantRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, PlantDatabase::class.java).build()
        repository = PlantRepository(db.plantDao(), db.careLogDao(), db.plantPhotoDao())
    }

    @After
    fun tearDown() = db.close()

    /** Builds the worker with the in-memory repository instead of the app's database. */
    private fun worker() = TestListenableWorkerBuilder<WateringReminderWorker>(context)
        .setWorkerFactory(object : WorkerFactory() {
            override fun createWorker(appContext: Context, workerClassName: String, workerParameters: WorkerParameters): ListenableWorker =
                WateringReminderWorker(appContext, workerParameters, repository)
        })
        .build()

    @Test
    fun findsTheDuePlants_andSucceeds() = runTest {
        val today = LocalDate.now()
        repository.addPlant(Plant(name = "Test fern", waterEveryDays = 3, lastWatered = today.minusDays(4)))
        repository.addPlant(Plant(name = "Test basil", waterEveryDays = 2))
        repository.addPlant(Plant(name = "Test cactus", waterEveryDays = 21, lastWatered = today))

        val result = worker().doWork()

        assertEquals(ListenableWorker.Result.success(androidx.work.workDataOf(WateringReminderWorker.KEY_DUE_COUNT to 2)), result)
    }

    @Test
    fun noPlantsDue_stillSucceeds() = runTest {
        repository.addPlant(Plant(name = "Test cactus", waterEveryDays = 21, lastWatered = LocalDate.now()))

        val result = worker().doWork()

        assertEquals(ListenableWorker.Result.success(androidx.work.workDataOf(WateringReminderWorker.KEY_DUE_COUNT to 0)), result)
    }
}

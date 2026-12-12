package com.example.plantcarecompanion.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.fake.FakePlantDao
import com.example.plantcarecompanion.fake.fakeRepository
import com.example.plantcarecompanion.navigation.Screen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

/** U5: the Add/Edit ViewModel's state changes, with a fake repository instead of Room. */
@OptIn(ExperimentalCoroutinesApi::class)
class EditPlantViewModelTest {

    private val dao = FakePlantDao()

    // viewModelScope runs on Dispatchers.Main, which doesn't exist on the JVM: swap in a test one.
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(plantId: Long? = null) = EditPlantViewModel(
        SavedStateHandle(mapOf(Screen.ARG_PLANT_ID to (plantId ?: Screen.NO_PLANT_ID))),
        fakeRepository(dao),
    )

    @Test
    fun saveWithEmptyName_showsErrorsAndSavesNothing() = runTest {
        val vm = viewModel()
        vm.onSave()
        assertTrue(vm.uiState.value.showErrors)
        assertNull(vm.uiState.value.savedPlantId)
        assertTrue(dao.plants.value.isEmpty())
    }

    @Test
    fun saveValidForm_addsThePlantWithTrimmedText() = runTest {
        val vm = viewModel()
        vm.onNameChange("  Basil ")
        vm.onWaterEveryDaysChange("2")
        vm.onLightNeedChange(LightNeed.BRIGHT_INDIRECT)
        vm.onSave()
        val saved = dao.plants.value.single()
        assertEquals("Basil", saved.name)
        assertEquals(2, saved.waterEveryDays)
        assertEquals(LightNeed.BRIGHT_INDIRECT, saved.lightNeed)
        assertEquals(saved.id, vm.uiState.value.savedPlantId)
    }

    @Test
    fun intervalField_ignoresLetters() {
        val vm = viewModel()
        vm.onWaterEveryDaysChange("1a")
        assertEquals("7", vm.uiState.value.form.waterEveryDays)
    }

    @Test
    fun editing_loadsThePlantAndKeepsFieldsTheFormDoesNotShow() = runTest {
        val watered = LocalDate.of(2026, 12, 10)
        val id = dao.insert(Plant(name = "Fern", waterEveryDays = 3, lastWatered = watered, measuredLux = 800f))
        val vm = viewModel(id)
        assertEquals("Fern", vm.uiState.value.form.name)
        vm.onNameChange("Boston fern")
        vm.onSave()
        val saved = dao.plants.value.single()
        assertEquals("Boston fern", saved.name)
        assertEquals(watered, saved.lastWatered)
        assertEquals(800f, saved.measuredLux)
    }
}

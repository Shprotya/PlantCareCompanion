package com.example.plantcarecompanion.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.PlantDatabase
import com.example.plantcarecompanion.ui.screens.EditPlantScreen
import com.example.plantcarecompanion.ui.screens.HomeContent
import com.example.plantcarecompanion.ui.theme.PlantCareCompanionTheme
import com.example.plantcarecompanion.viewmodel.EditPlantViewModel
import com.example.plantcarecompanion.viewmodel.HomeUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** C1–C2: single screens on their own, with no app database involved. */
@RunWith(AndroidJUnit4::class)
class ScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), PlantDatabase::class.java).build()
    private val repository = PlantRepository(db.plantDao(), db.careLogDao(), db.plantPhotoDao())

    @After
    fun closeDb() = db.close()

    @Test
    fun homeWithNoPlants_showsTheEmptyState() {
        composeRule.setContent {
            PlantCareCompanionTheme {
                HomeContent(
                    uiState = HomeUiState(isLoading = false),
                    dateLabel = "Saturday 12 December",
                    onPlantClick = {}, onWatered = {}, onAddPlant = {}, onSeeAllPlants = {},
                )
            }
        }
        composeRule.onNodeWithText("No plants yet").assertIsDisplayed()
        composeRule.onNodeWithText("Add plant").assertIsDisplayed()
    }

    @Test
    fun saveWithEmptyName_isBlocked() {
        var saved = false
        composeRule.setContent {
            PlantCareCompanionTheme {
                EditPlantScreen(
                    onBack = {},
                    onSaved = { _, _ -> saved = true },
                    viewModel = EditPlantViewModel(SavedStateHandle(), repository),
                )
            }
        }
        composeRule.onNodeWithTag(TestTags.SAVE_BUTTON).performClick()

        composeRule.onNodeWithText("Name is required").assertIsDisplayed()
        composeRule.waitForIdle()
        assertFalse(saved)
        assertTrue(runBlocking { repository.getAllPlants().first() }.isEmpty())
    }
}

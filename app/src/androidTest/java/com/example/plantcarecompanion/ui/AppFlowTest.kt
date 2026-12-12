package com.example.plantcarecompanion.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.plantcarecompanion.MainActivity
import com.example.plantcarecompanion.PlantCareApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * C3–C5: whole-app flows through MainActivity. These use the app's own database,
 * so each plant gets a unique "UI test" name and is removed again afterwards.
 */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val plantName = "UI test plant ${System.currentTimeMillis() % 100_000}"

    private val repository get() =
        ApplicationProvider.getApplicationContext<PlantCareApplication>().container.plantRepository

    @After
    fun removeTestPlants() = runBlocking {
        repository.getAllPlants().first().filter { it.name.startsWith("UI test plant") }.forEach { repository.deletePlant(it) }
    }

    /** Home → Add → fill in the form → Save. The app then opens the new plant's page. */
    private fun addPlant() {
        composeRule.onNodeWithTag(TestTags.ADD_PLANT_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.NAME_FIELD).performTextInput(plantName)
        composeRule.onNodeWithTag(TestTags.INTERVAL_FIELD).performTextReplacement("4")
        composeRule.onNodeWithTag(TestTags.SAVE_BUTTON).performClick()
        composeRule.waitUntil(5_000) { composeRule.onAllNodes(hasText("Measure light")).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun pressBack() = composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

    /** The plant's row in the list (the search field holds the same text, so leave that out). */
    private val plantRow get() = hasText(plantName) and !hasSetTextAction()

    /** Plants tab, then search, so the plant shows however long the list is. */
    private fun searchPlantList(text: String) {
        composeRule.onNodeWithText("Plants").performClick()
        composeRule.onNodeWithText("Search by name or species").performTextInput(text)
    }

    @Test
    fun addPlant_appearsInTheList() {
        addPlant()
        pressBack()
        searchPlantList(plantName)
        composeRule.onNode(plantRow).assertIsDisplayed()
        composeRule.onNodeWithText("No matches").assertDoesNotExist()
    }

    @Test
    fun tappingAPlant_opensItsDetailPage() {
        addPlant()
        pressBack()
        searchPlantList(plantName)
        composeRule.onNode(plantRow).performClick()
        composeRule.onNodeWithText("Measure light").assertIsDisplayed()
        composeRule.onNodeWithText("Every 4 days").assertIsDisplayed()
    }

    @Test
    fun deleteDialog_removesThePlant() {
        addPlant()
        composeRule.onNodeWithTag(TestTags.DELETE_PLANT_BUTTON).performClick()
        composeRule.onNodeWithText("Delete $plantName?").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.CONFIRM_DELETE_BUTTON).performClick()
        composeRule.waitForIdle()
        searchPlantList(plantName)
        composeRule.onNodeWithText("No matches").assertIsDisplayed()
    }
}

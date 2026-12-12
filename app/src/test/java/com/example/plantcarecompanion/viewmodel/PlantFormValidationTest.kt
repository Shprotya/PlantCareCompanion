package com.example.plantcarecompanion.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** U1: the Add/Edit form's validation rules. */
class PlantFormValidationTest {

    private fun state(name: String = "Basil", days: String = "7") =
        EditPlantUiState(form = PlantForm(name = name, waterEveryDays = days))

    @Test
    fun blankName_isAnError() {
        assertEquals("Name is required", state(name = "   ").nameError)
        assertFalse(state(name = "").isValid)
    }

    @Test
    fun interval_mustBeAWholeNumberFrom1To60() {
        assertEquals("Enter how often to water", state(days = "").intervalError)
        assertEquals("Between 1 and 60 days", state(days = "0").intervalError)
        assertEquals("Between 1 and 60 days", state(days = "61").intervalError)
        assertNull(state(days = "1").intervalError)
        assertNull(state(days = "60").intervalError)
    }

    @Test
    fun nameAndIntervalFilledIn_isValid() {
        assertTrue(state().isValid)
    }
}

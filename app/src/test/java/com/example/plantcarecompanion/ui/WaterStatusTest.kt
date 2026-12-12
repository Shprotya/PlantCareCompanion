package com.example.plantcarecompanion.ui

import com.example.plantcarecompanion.data.local.Plant
import com.example.plantcarecompanion.ui.components.nextWaterDate
import com.example.plantcarecompanion.ui.components.waterStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** U2: the "is due for water" date logic and the text shown on cards. */
class WaterStatusTest {

    private val today = LocalDate.of(2026, 12, 12)

    private fun plantWateredDaysAgo(daysAgo: Long?, every: Int = 3) =
        Plant(name = "Fern", waterEveryDays = every, lastWatered = daysAgo?.let { today.minusDays(it) })

    @Test
    fun neverWatered_needsWaterToday() {
        val plant = plantWateredDaysAgo(null)
        assertNull(plant.nextWaterDate())
        assertEquals("Water today", plant.waterStatus(today))
    }

    @Test
    fun nextDate_isLastWateredPlusInterval() {
        assertEquals(today.plusDays(2), plantWateredDaysAgo(1).nextWaterDate())
    }

    @Test
    fun status_countsDaysBeforeAndAfterTheDueDate() {
        assertEquals("Water in 2 days", plantWateredDaysAgo(1).waterStatus(today))
        assertEquals("Water tomorrow", plantWateredDaysAgo(2).waterStatus(today))
        assertEquals("Water today", plantWateredDaysAgo(3).waterStatus(today))
        assertEquals("1 day overdue", plantWateredDaysAgo(4).waterStatus(today))
        assertEquals("5 days overdue", plantWateredDaysAgo(8).waterStatus(today))
    }
}

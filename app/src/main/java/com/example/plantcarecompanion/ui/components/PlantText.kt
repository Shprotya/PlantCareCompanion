package com.example.plantcarecompanion.ui.components

import com.example.plantcarecompanion.data.local.LightNeed
import com.example.plantcarecompanion.data.local.Plant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Small text helpers shared by the plant screens. */

/** The light need as shown to the user. */
fun LightNeed.label(): String = when (this) {
    LightNeed.LOW -> "Low"
    LightNeed.MEDIUM -> "Medium"
    LightNeed.BRIGHT_INDIRECT -> "Bright, indirect"
    LightNeed.DIRECT -> "Direct sun"
}

/** The date the plant next needs water, or null if it has never been watered. */
fun Plant.nextWaterDate(): LocalDate? = lastWatered?.plusDays(waterEveryDays.toLong())

/** "Water today", "Water in 3 days", "2 days overdue". */
fun Plant.waterStatus(today: LocalDate = LocalDate.now()): String {
    val next = nextWaterDate() ?: return "Water today"
    val days = ChronoUnit.DAYS.between(today, next)
    return when {
        days == 0L -> "Water today"
        days == 1L -> "Water tomorrow"
        days > 1 -> "Water in $days days"
        days == -1L -> "1 day overdue"
        else -> "${-days} days overdue"
    }
}

/** "today", "yesterday", "5 days ago". */
fun LocalDate.relative(today: LocalDate = LocalDate.now()): String {
    val days = ChronoUnit.DAYS.between(this, today)
    return when {
        days == 0L -> "today"
        days == 1L -> "yesterday"
        days > 1 -> "$days days ago"
        else -> "in ${-days} days"
    }
}

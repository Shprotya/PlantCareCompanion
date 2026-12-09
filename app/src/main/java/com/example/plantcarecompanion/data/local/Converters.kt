package com.example.plantcarecompanion.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate

/**
 * Room can't store java.time types directly, so they are saved as numbers:
 * LocalDate as days since 1970-01-01, Instant as milliseconds since 1970.
 * Storing days as a number lets the "due for water" query do plain arithmetic.
 */
class Converters {
    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(day: Long?): LocalDate? = day?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun instantToEpochMilli(instant: Instant?): Long? = instant?.toEpochMilli()

    @TypeConverter
    fun epochMilliToInstant(millis: Long?): Instant? = millis?.let(Instant::ofEpochMilli)
}

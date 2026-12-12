package com.example.plantcarecompanion.data

import android.content.Context
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Where plant photos are kept: the app's private storage (filesDir/photos/).
 * Other apps can't see these files, and no storage permission is needed.
 */
object PhotoStorage {
    private val NAME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS")

    /** A new, empty file named with the current time, e.g. plant_12_20261212_151530_123.jpg. */
    fun newPhotoFile(context: Context, plantId: Long): File {
        val dir = File(context.filesDir, "photos").apply { mkdirs() }
        return File(dir, "plant_${plantId}_${LocalDateTime.now().format(NAME_FORMAT)}.jpg")
    }
}

package com.example.plantcarecompanion.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/** The notification channel for watering reminders, and the permission check before posting. */
object WateringNotifications {
    const val CHANNEL_ID = "watering_reminders"
    const val NOTIFICATION_ID = 1

    /**
     * Creates the channel. Safe to call on every app start: Android ignores it if the
     * channel already exists, and keeps any changes the user made in system settings.
     */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Watering reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = "A daily message when plants need water." }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** On Android 13+ posting needs the POST_NOTIFICATIONS permission; before that it's always allowed. */
    fun hasPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
}

package com.example.plantcarecompanion.work

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.plantcarecompanion.MainActivity
import com.example.plantcarecompanion.PlantCareApplication
import com.example.plantcarecompanion.R
import com.example.plantcarecompanion.data.PlantRepository
import com.example.plantcarecompanion.data.local.Plant
import kotlinx.coroutines.delay

/**
 * The daily watering check. WorkManager runs it in the background, even if the app
 * is closed. It reads the plants that are due from Room and, if there are any,
 * posts one notification listing them.
 */
class WateringReminderWorker(
    context: Context,
    params: WorkerParameters,
    /** Tests pass a repository over an in-memory database; normally null, so the app's one is used. */
    private val testRepository: PlantRepository?,
) : CoroutineWorker(context, params) {

    /** The constructor WorkManager calls. */
    constructor(context: Context, params: WorkerParameters) : this(context, params, null)

    override suspend fun doWork(): Result = try {
        // Only the "Run check now" button sets this: a short pause so the demo can
        // show the Running state on screen. The daily check doesn't wait.
        delay(inputData.getLong(KEY_DEMO_DELAY_MS, 0L))
        val repository = testRepository ?: (applicationContext as PlantCareApplication).container.plantRepository
        val due = repository.getPlantsDueForWaterOnce()
        Log.d(TAG, "Watering check: ${due.size} plant(s) due")
        if (due.isNotEmpty()) postReminder(due)
        Result.success(workDataOf(KEY_DUE_COUNT to due.size))
    } catch (e: Exception) {
        // e.g. the database couldn't be read: WorkManager tries again later, with backoff.
        Log.e(TAG, "Watering check failed", e)
        Result.retry()
    }

    /** One notification listing the due plants. Tapping it opens the app. Skipped if notifications aren't allowed. */
    @SuppressLint("MissingPermission") // checked with hasPermission() first
    private fun postReminder(plants: List<Plant>) {
        if (!WateringNotifications.hasPermission(applicationContext)) return

        val title = if (plants.size == 1) {
            "${plants.first().name} needs water"
        } else {
            "${plants.size} plants need water"
        }
        val names = plants.joinToString(", ") { it.name }

        // Tapping the notification opens the app on Home, which lists the plants due.
        val openApp = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(applicationContext, WateringNotifications.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_water)
            .setContentTitle(title)
            .setContentText(names)
            .setStyle(NotificationCompat.BigTextStyle().bigText(names))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        // Same id every time, so a new reminder replaces yesterday's instead of piling up.
        NotificationManagerCompat.from(applicationContext)
            .notify(WateringNotifications.NOTIFICATION_ID, notification)
    }

    companion object {
        private const val TAG = "WateringReminderWorker"
        const val KEY_DEMO_DELAY_MS = "demo_delay_ms"

        /** Output: how many plants were due. Shown in the logs and checked by the worker test. */
        const val KEY_DUE_COUNT = "due_count"
    }
}

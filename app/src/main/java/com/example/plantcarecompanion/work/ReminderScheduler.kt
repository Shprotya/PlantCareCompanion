package com.example.plantcarecompanion.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/** Schedules the watering check with WorkManager and reports its state. */
class ReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context)

    /**
     * The daily check. Unique work with UPDATE, so calling this on every app start
     * keeps one schedule instead of adding a new one each time.
     * The first run is at the next [REMINDER_TIME]; after that, once a day.
     */
    fun scheduleDaily() {
        val request = PeriodicWorkRequestBuilder<WateringReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
            .setInitialDelay(delayUntilNext(REMINDER_TIME).toMillis(), TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(DAILY_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    /** For the demo: the same worker once, straight away. */
    fun runNow() {
        val request = OneTimeWorkRequestBuilder<WateringReminderWorker>()
            .setInputData(workDataOf(WateringReminderWorker.KEY_DEMO_DELAY_MS to 3_000L))
            .build()
        workManager.enqueueUniqueWork(RUN_NOW_WORK, ExistingWorkPolicy.REPLACE, request)
    }

    /** State of the daily check (Enqueued between runs), null before it's scheduled. */
    val dailyState: Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(DAILY_WORK).map { it.firstOrNull() }

    /** State of the last "Run check now": Enqueued, Running, Succeeded. */
    val runNowState: Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(RUN_NOW_WORK).map { it.firstOrNull() }

    private fun delayUntilNext(time: LocalTime): Duration {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(time)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next)
    }

    companion object {
        const val DAILY_WORK = "watering_check"
        const val RUN_NOW_WORK = "watering_check_now"

        /** When the daily reminder arrives. A time picker in Settings comes in Phase 9. */
        val REMINDER_TIME: LocalTime = LocalTime.of(9, 0)
    }
}

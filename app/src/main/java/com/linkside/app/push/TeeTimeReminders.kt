package com.linkside.app.push

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.linkside.app.data.model.TeeTime
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit

/**
 * Local 24-hour and 1-hour reminders for upcoming tee times (mirrors iOS NotificationService).
 * Safe to call on every tee-time refresh: replaces all previously scheduled reminders.
 */
object TeeTimeReminders {
    private const val TAG = "tee_time_reminder"
    private const val KEY_TITLE = "title"
    private const val KEY_BODY = "body"
    private const val KEY_TEE_TIME_ID = "teeTimeId"

    fun schedule(context: Context, teeTimes: List<TeeTime>) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelAllWorkByTag(TAG)
        val now = Instant.now()

        for (tt in teeTimes) {
            val start = tt.parsedInstant() ?: continue
            if (!start.isAfter(now)) continue

            val minus24h = start.minus(Duration.ofHours(24))
            if (minus24h.isAfter(now)) {
                enqueue(
                    workManager, "tt-${tt.id}-24h", Duration.between(now, minus24h), tt.id,
                    title = "Tee time tomorrow ⛳",
                    body = "${tt.courseName} — ${tt.yesCount}/${tt.golfersNeeded} confirmed.",
                )
            }

            // Flexible-time tee times have no specific start to count down to.
            val minus1h = start.minus(Duration.ofHours(1))
            if (minus1h.isAfter(now) && !tt.isFlexibleTime) {
                enqueue(
                    workManager, "tt-${tt.id}-1h", Duration.between(now, minus1h), tt.id,
                    title = "Tee time in 1 hour ⛳",
                    body = "${tt.courseName} — time to gear up! ${tt.yesCount} confirmed.",
                )
            }
        }
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(TAG)
    }

    private fun enqueue(
        workManager: WorkManager,
        name: String,
        delay: Duration,
        teeTimeId: String,
        title: String,
        body: String,
    ) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_TITLE to title, KEY_BODY to body, KEY_TEE_TIME_ID to teeTimeId))
            .addTag(TAG)
            .build()
        workManager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
        override suspend fun doWork(): Result {
            val title = inputData.getString(KEY_TITLE) ?: return Result.success()
            val body = inputData.getString(KEY_BODY).orEmpty()
            val teeTimeId = inputData.getString(KEY_TEE_TIME_ID).orEmpty()
            PushNotificationHelper.show(
                applicationContext,
                title,
                body,
                if (teeTimeId.isNotEmpty()) mapOf("teeTimeId" to teeTimeId) else emptyMap(),
            )
            return Result.success()
        }
    }
}

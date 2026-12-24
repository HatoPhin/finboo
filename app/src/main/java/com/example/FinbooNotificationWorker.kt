package com.example

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FinbooNotificationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!FinbooNotificationStore.isEnabled(context)) {
            return Result.success()
        }

        val now = Calendar.getInstance()
        val hour = now.get(Calendar.HOUR_OF_DAY)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now.time)

        if (hour >= NOON_HOUR) {
            val sent = FinbooNotificationStore.getSentKeys(context)
            val events = FinbooNotificationStore.getScheduledEvents(context)
            events.forEach { event ->
                if (event.date == today && !sent.contains(event.key)) {
                    val posted = FinbooNotificationManager.showNotification(
                        context = context,
                        title = event.title,
                        body = event.body,
                        tag = "finboo-card-${event.key}",
                        cardSettingId = event.cardSettingId.ifBlank { null }
                    )
                    if (posted) {
                        FinbooNotificationStore.markSent(context, event.key)
                    }
                }
            }
        }

        // Queue the next daily 12:00 check
        FinbooNotificationScheduler.scheduleNextNoonCheck(context)
        return Result.success()
    }

    companion object {
        const val NOON_HOUR = 12
    }
}

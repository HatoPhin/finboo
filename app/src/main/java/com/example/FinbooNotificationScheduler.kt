package com.example

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object FinbooNotificationScheduler {
    private const val UNIQUE_NOON_WORK = "finboo_noon_notification_work"
    private const val UNIQUE_PERIODIC_WORK = "finboo_periodic_notification_work"

    fun scheduleDailyChecks(context: Context) {
        val appContext = context.applicationContext
        scheduleNextNoonCheck(appContext)
        schedulePeriodicSafetyCheck(appContext)
    }

    fun scheduleNextNoonCheck(context: Context) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, FinbooNotificationWorker.NOON_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 5)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val delayMillis = (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
        val request = OneTimeWorkRequestBuilder<FinbooNotificationWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            UNIQUE_NOON_WORK,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun schedulePeriodicSafetyCheck(context: Context) {
        val periodicRequest = PeriodicWorkRequestBuilder<FinbooNotificationWorker>(
            6,
            TimeUnit.HOURS
        ).build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_PERIODIC_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
    }

    fun cancelAll(context: Context) {
        val manager = WorkManager.getInstance(context.applicationContext)
        manager.cancelUniqueWork(UNIQUE_NOON_WORK)
        manager.cancelUniqueWork(UNIQUE_PERIODIC_WORK)
    }
}

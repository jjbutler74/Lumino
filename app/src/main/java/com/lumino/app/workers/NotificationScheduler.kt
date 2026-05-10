package com.lumino.app.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

object NotificationScheduler {

    const val CHANNEL_AFFIRMATIONS = "lumino_affirmations"
    const val CHANNEL_GRATITUDE = "lumino_gratitude"
    const val KEY_TIME = "key_time"

    private fun affirmationWorkName(time: String) = "affirmation_$time"
    private const val WORK_GRATITUDE = "work_gratitude"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_AFFIRMATIONS,
                "Affirmations",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Daily affirmation reminders" }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_GRATITUDE,
                "Gratitude",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Evening gratitude prompt" }
        )
    }

    fun scheduleAll(context: Context, affirmationTimes: Set<String>, gratitudeTime: String) {
        affirmationTimes.forEach { time -> scheduleAffirmation(context, time) }
        scheduleGratitude(context, gratitudeTime)
    }

    fun scheduleAffirmation(context: Context, time: String) {
        val request = OneTimeWorkRequestBuilder<AffirmationWorker>()
            .setInitialDelay(delayUntilMillis(time), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_TIME to time))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(affirmationWorkName(time), ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleGratitude(context: Context, time: String) {
        val request = OneTimeWorkRequestBuilder<GratitudeWorker>()
            .setInitialDelay(delayUntilMillis(time), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KEY_TIME to time))
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(WORK_GRATITUDE, ExistingWorkPolicy.REPLACE, request)
    }

    // Calculates milliseconds until the next wall-clock occurrence of HH:mm.
    // If the time has already passed today, targets tomorrow.
    fun delayUntilMillis(time: String): Long {
        val (hour, minute) = time.split(":").map { it.toInt() }
        val now = LocalDateTime.now()
        var target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!target.isAfter(now)) target = target.plusDays(1)
        return ChronoUnit.MILLIS.between(now, target)
    }
}

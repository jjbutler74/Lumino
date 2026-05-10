package com.lumino.app.workers

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lumino.app.LuminoApp
import com.lumino.app.MainActivity

class AffirmationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val time = inputData.getString(NotificationScheduler.KEY_TIME)
            ?: return Result.failure()

        val app = applicationContext as LuminoApp
        val affirmation = app.container.affirmationRepository.getRandom()

        if (affirmation != null) {
            postNotification(affirmation.text)
        }

        NotificationScheduler.scheduleAffirmation(applicationContext, time)
        return Result.success()
    }

    private fun postNotification(text: String) {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_DESTINATION, MainActivity.DEST_AFFIRMATIONS)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, NotificationScheduler.CHANNEL_AFFIRMATIONS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val REQUEST_CODE = 101
    }
}

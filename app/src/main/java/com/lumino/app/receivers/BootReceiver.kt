package com.lumino.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lumino.app.LuminoApp
import com.lumino.app.workers.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // goAsync() gives us ~10s beyond onReceive to finish async work.
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = (context.applicationContext as LuminoApp).container.settingsRepository
                val affirmationTimes = settings.affirmationTimesFlow.first()
                val gratitudeTime = settings.gratitudeTimeFlow.first()
                NotificationScheduler.scheduleAll(context, affirmationTimes, gratitudeTime)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

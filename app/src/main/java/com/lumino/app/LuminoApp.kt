package com.lumino.app

import android.app.Application
import com.lumino.app.workers.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class LuminoApp : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationScheduler.createChannels(this)
        applicationScope.launch {
            container.affirmationRepository.seedDefaultsIfEmpty()
            val times = container.settingsRepository.affirmationTimesFlow.first()
            val gratitudeTime = container.settingsRepository.gratitudeTimeFlow.first()
            NotificationScheduler.scheduleAll(this@LuminoApp, times, gratitudeTime)
        }
    }
}

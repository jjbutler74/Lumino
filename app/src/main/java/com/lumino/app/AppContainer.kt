package com.lumino.app

import android.content.Context
import com.lumino.app.data.db.LuminoDatabase
import com.lumino.app.data.repository.AffirmationRepository
import com.lumino.app.data.repository.GratitudeRepository
import com.lumino.app.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val database = LuminoDatabase.getInstance(context)

    val affirmationRepository = AffirmationRepository(database.affirmationDao())
    val gratitudeRepository = GratitudeRepository(database.gratitudeEntryDao())
    val settingsRepository = SettingsRepository(context)
}

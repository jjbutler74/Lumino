package com.lumino.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.lumino.app.ui.navigation.LuminoNavGraph
import com.lumino.app.ui.theme.LuminoTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val requestPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    private val pendingDestination = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        // On cold start, read the destination from the notification tap intent.
        val coldStartDest = if (savedInstanceState == null) {
            intent?.getStringExtra(EXTRA_DESTINATION)
        } else null

        setContent {
            val warmDest by pendingDestination.collectAsState()
            LuminoTheme {
                LuminoNavGraph(
                    initialRoute = coldStartDest ?: "home",
                    pendingRoute = warmDest,
                    onRouteConsumed = { pendingDestination.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDestination.value = intent.getStringExtra(EXTRA_DESTINATION)
    }

    companion object {
        const val EXTRA_DESTINATION = "extra_destination"
        const val DEST_AFFIRMATIONS = "affirmations"
        const val DEST_GRATITUDE = "gratitude"
    }
}

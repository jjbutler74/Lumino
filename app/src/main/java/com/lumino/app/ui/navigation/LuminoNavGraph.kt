package com.lumino.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lumino.app.ui.affirmations.AffirmationsScreen
import com.lumino.app.ui.gratitude.GratitudeScreen
import com.lumino.app.ui.home.HomeScreen
import com.lumino.app.ui.settings.SettingsScreen

private object Routes {
    const val HOME = "home"
    const val AFFIRMATIONS = "affirmations"
    const val GRATITUDE = "gratitude"
    const val SETTINGS = "settings"
}

@Composable
fun LuminoNavGraph(
    initialRoute: String = Routes.HOME,
    pendingRoute: String? = null,
    onRouteConsumed: () -> Unit = {},
) {
    val navController = rememberNavController()

    // Handles warm starts: app already running when notification is tapped.
    LaunchedEffect(pendingRoute) {
        if (pendingRoute != null) {
            navController.navigate(pendingRoute) {
                popUpTo(Routes.HOME) { inclusive = false }
            }
            onRouteConsumed()
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialRoute,
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToAffirmations = { navController.navigate(Routes.AFFIRMATIONS) },
                onNavigateToGratitude = { navController.navigate(Routes.GRATITUDE) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.AFFIRMATIONS) {
            AffirmationsScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Routes.GRATITUDE) {
            GratitudeScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

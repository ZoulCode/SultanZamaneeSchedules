package com.sultanzamanee.schedules.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sultanzamanee.schedules.ui.screens.editor.EventEditorScreen
import com.sultanzamanee.schedules.ui.screens.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val EDITOR = "editor/{scheduleId}/{eventId}/{day}"
    fun editor(scheduleId: Long, eventId: Long, day: Int) = "editor/$scheduleId/$eventId/$day"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.96f) },
        exitTransition = { fadeOut(tween(150)) },
        popEnterTransition = { fadeIn(tween(250)) },
        popExitTransition = { fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.96f) }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onAddEvent = { scheduleId, day -> navController.navigate(Routes.editor(scheduleId, -1L, day)) },
                onEditEvent = { scheduleId, eventId, day ->
                    navController.navigate(Routes.editor(scheduleId, eventId, day))
                }
            )
        }
        composable(
            route = Routes.EDITOR,
            arguments = listOf(
                navArgument("scheduleId") { type = NavType.LongType },
                navArgument("eventId") { type = NavType.LongType },
                navArgument("day") { type = NavType.IntType }
            )
        ) {
            EventEditorScreen(onClose = { navController.navigateUp() })
        }
    }
}

package com.baloosof.notesap.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.baloosof.notesap.ui.screens.AchievementsScreen
import com.baloosof.notesap.ui.screens.CreateBalloonScreen
import com.baloosof.notesap.ui.screens.HomeScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object CreateBalloon : Screen("create/{balloonId}") {
        fun createRoute(balloonId: String = "new") = "create/$balloonId"
    }
    object Achievements : Screen("achievements")
}

@Composable
fun NavigationGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }
        composable(
            route = Screen.CreateBalloon.route,
            arguments = listOf(navArgument("balloonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val balloonId = backStackEntry.arguments?.getString("balloonId") ?: "new"
            CreateBalloonScreen(
                navController = navController,
                balloonId = balloonId
            )
        }
        composable(Screen.Achievements.route) {
            AchievementsScreen(navController)
        }
    }
}


package com.nexora.browser.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.nexora.browser.ui.screens.browser.BrowserScreen
import com.nexora.browser.ui.screens.home.HomeScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screens.Home.route
    ) {
        composable(Screens.Home.route) {
            HomeScreen(
                onOpenWebsite = { url ->
                    navController.navigate(Screens.Browser.createRoute(url))
                }
            )
        }
        composable(
            route = "browser/{url}",
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            BrowserScreen(
                url = url,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

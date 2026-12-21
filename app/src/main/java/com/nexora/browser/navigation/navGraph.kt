package com.nexora.browser.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
        startDestination = Screens.Home.route,
        enterTransition = {
            fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                slideInHorizontally(
                    initialOffsetX = { it / 12 },
                    animationSpec = tween(240, easing = FastOutSlowInEasing)
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(
                    targetOffsetX = { it / 12 },
                    animationSpec = tween(220, easing = FastOutSlowInEasing)
                )
        }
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

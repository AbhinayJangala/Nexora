package com.nexora.browser.navigation

sealed class Screens(val route: String) {
    object Home : Screens(route = "home")
    object Browser : Screens(route = "browser/{url}") {
        fun createRoute(url: String): String {
            val encodedUrl = android.net.Uri.encode(url)
            return "browser/$encodedUrl"
        }
    }
}

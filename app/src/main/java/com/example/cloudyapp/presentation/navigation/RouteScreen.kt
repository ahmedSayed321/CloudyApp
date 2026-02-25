package com.example.cloudyapp.presentation.navigation

sealed class RouteScreen(val route: String) {
    object Splash : RouteScreen("splash")
    object Permission : RouteScreen("permission")
    object Settings : RouteScreen("settings")
    object Home : RouteScreen("home")
    object Favorite : RouteScreen("favorite")
    object Alarms : RouteScreen("alarms")
    object Map : RouteScreen("map/{source}") {
        fun createRoute(source: String) = "map/$source"
    }
}
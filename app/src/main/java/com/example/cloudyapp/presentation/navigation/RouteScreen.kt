package com.example.cloudyapp.presentation.navigation
import kotlinx.serialization.Serializable

//
//@Serializable
//sealed class RouteScreen {
//
//    @Serializable
//    data object Splash : RouteScreen()
//
//    @Serializable
//    data object Permission : RouteScreen()
//
//
//    @Serializable
//    data object Settings : RouteScreen()
//
//    @Serializable
//    data object Home : RouteScreen()
//
//    @Serializable
//    data object Favorite : RouteScreen()
//
//
//    @Serializable
//    data object Alarms : RouteScreen()
//
//    @Serializable
//    data class Map(
//        val source: String
//    ) : RouteScreen()
//}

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
package com.example.cloudyapp.presentation.navigation

import com.example.cloudyapp.R

data class NavigationItem(
    val title: String,
    val icon: Int,
    val route: RouteScreen
)

val navigationItems = listOf(
    NavigationItem(
        title = "Weather",
        icon = R.drawable.home,
        route = RouteScreen.Home
    ),
    NavigationItem(
        title = "Favorite",
        icon = R.drawable.heart,
        route = RouteScreen.Favorite
    ),
    NavigationItem(
        title = "Alarms",
        icon = R.drawable.alarm,
        route = RouteScreen.Alarms
    ),
    NavigationItem(
        title = "Setting",
        icon = R.drawable.setting,
        route = RouteScreen.Settings
    )
)
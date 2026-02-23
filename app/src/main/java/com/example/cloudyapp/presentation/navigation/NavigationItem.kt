package com.example.cloudyapp.presentation.navigation

import android.content.Context
import com.example.cloudyapp.R

data class NavigationItem(
    val title: String,
    val icon: Int,
    val route: String
)

fun navigationItems(context: Context) = listOf(
    NavigationItem(
        title = context.getString(R.string.weather_home),
        icon = R.drawable.home,
        route = RouteScreen.Home.route
    ),
    NavigationItem(
        title = context.getString(R.string.favourites),
        icon = R.drawable.heart,
        route = RouteScreen.Favorite.route
    ),
    NavigationItem(
        title = context.getString(R.string.alarms),
        icon = R.drawable.alarm,
        route = RouteScreen.Alarms.route
    ),
    NavigationItem(
        title = context.getString(R.string.settings),
        icon = R.drawable.setting,
        route = RouteScreen.Settings.route
    )
)
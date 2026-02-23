package com.example.cloudyapp

import LocationPermissionGate
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import com.example.cloudyapp.presentation.map.MapScreen
import com.example.cloudyapp.presentation.navigation.BottomNavigationBar
import com.example.cloudyapp.presentation.navigation.RouteScreen
import com.example.cloudyapp.presentation.view.alarm.AlarmScreen
import com.example.cloudyapp.presentation.view.favourite.FavouriteScreen
import com.example.cloudyapp.presentation.view.home.HomeScreen
import com.example.cloudyapp.presentation.view.splash.SplashScreen
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.utilites.SettingsScreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            val context = LocalContext.current

            val savedLanguage = LocalPrefsData.getLanguage(context)

            val layoutDirection = if (savedLanguage == "ar") {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(
                LocalLayoutDirection provides layoutDirection
            ) {

                CloudyAppTheme {

                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    val bottomBarScreens = listOf(
                        RouteScreen.Home.route,
                        RouteScreen.Settings.route,
                        RouteScreen.Favorite.route,
                        RouteScreen.Alarms.route
                    )

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (currentRoute in bottomBarScreens) {
                                BottomNavigationBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->

                        NavHost(
                            navController = navController,
                            startDestination = RouteScreen.Splash.route
                        ) {

                            composable(RouteScreen.Splash.route) {
                                var permissionGranted by remember { mutableStateOf(false) }

                                LocationPermissionGate(
                                    onPermissionGranted = {
                                        checkAndEnableLocation(context) {
                                            fetchCurrentLocation(context) { latLng ->
                                                LocalPrefsData.saveLocation(
                                                    context,
                                                    latLng.latitude,
                                                    latLng.longitude
                                                )
                                                permissionGranted = true
                                            }
                                        }
                                    },
                                    onPermissionDenied = {
                                        Toast.makeText(
                                            context,
                                            "Location permission is required",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                )

                                if (permissionGranted) {
                                    SplashScreen(
                                        onNavigateToHome = {
                                            navController.navigate(RouteScreen.Home.route) {
                                                popUpTo(RouteScreen.Splash.route) { inclusive = true }
                                            }
                                        }
                                    )
                                }
                            }

                            composable(RouteScreen.Home.route) {
                                HomeScreen(modifier = Modifier.padding(innerPadding))
                            }

                            composable(RouteScreen.Settings.route) {
                                SettingsScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onMapClick = {
                                        navController.navigate(
                                            RouteScreen.Map.createRoute("settings")
                                        )
                                    }
                                )
                            }

                            composable(RouteScreen.Favorite.route) {
                                val localWeatherRepo = LocalWeatherRepo(
                                    context,
                                    LocalDataSource(
                                        DatabaseProvider
                                            .getDatabase(context)
                                            .favoriteLocationDao()
                                    )
                                )

                                FavouriteScreen(
                                    localWeatherRepo = localWeatherRepo,
                                    modifier = Modifier.padding(innerPadding),
                                    onAddClick = {
                                        navController.navigate(
                                            RouteScreen.Map.createRoute("favorite")
                                        )
                                    }
                                )
                            }

                            composable(
                                route = "map/{source}",
                                arguments = listOf(
                                    navArgument("source") {
                                        type = NavType.StringType
                                    }
                                )
                            ) { backStackEntry ->

                                val source =
                                    backStackEntry.arguments?.getString("source")
                                        ?: "favorite"

                                MapScreen(
                                    onLocationSelected = { latLng ->

                                        when (source) {
                                            "settings" -> {
                                                LocalPrefsData.saveLocation(
                                                    context,
                                                    latLng.latitude,
                                                    latLng.longitude
                                                )
                                            }

                                            "favorite" -> {
                                                navController.previousBackStackEntry
                                                    ?.savedStateHandle
                                                    ?.set("lat", latLng.latitude)

                                                navController.previousBackStackEntry
                                                    ?.savedStateHandle
                                                    ?.set("lon", latLng.longitude)

                                                Log.i("Map", "Lat: ${latLng.latitude}, Lon: ${latLng.longitude}"


                                                )
                                            }
                                        }

                                        navController.popBackStack()
                                    }
                                )
                            }

                            composable(RouteScreen.Alarms.route) {
                                AlarmScreen(modifier = Modifier.padding(innerPadding))
                            }
                        }
                    }
                }
            }
        }
    }
}@SuppressLint("MissingPermission")
fun fetchCurrentLocation(
    context: Context,
    onLocationFetched: (LatLng) -> Unit
) {
    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.getCurrentLocation(
        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->

        if (location != null) {
            onLocationFetched(
                LatLng(location.latitude, location.longitude)
            )
        } else {
            Toast.makeText(
                context,
                "Waiting for GPS...",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

fun checkAndEnableLocation(
    context: Context,
    onGpsEnabled: () -> Unit
) {
    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE)
                as LocationManager

    if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        context.startActivity(intent)

    } else {
        onGpsEnabled()
    }
}
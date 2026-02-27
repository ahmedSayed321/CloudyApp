package com.example.cloudyapp

import LocationPermissionGate
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cloudyapp.data.data_source.local_data_source.LocalDataSource
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.data.data_source.remote_data_source.RemoteDataSource
import com.example.cloudyapp.data.db.DatabaseProvider
import com.example.cloudyapp.data.repo.LocalWeatherRepo
import com.example.cloudyapp.data.repo.RemoteWeatherRepo
import com.example.cloudyapp.presentation.map.MapScreen
import com.example.cloudyapp.presentation.map.fetchCurrentLocation
import com.example.cloudyapp.presentation.navigation.BottomNavigationBar
import com.example.cloudyapp.presentation.navigation.RouteScreen
import com.example.cloudyapp.presentation.view.favourite.FavouriteScreen
import com.example.cloudyapp.presentation.view.home.HomeScreen
import com.example.cloudyapp.presentation.view.splash.SplashScreen
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModel
import com.example.cloudyapp.presentation.view_model.home.FavoriteViewModelFactory
import com.example.cloudyapp.ui.alerts.AlertsScreen
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.utilites.SettingsScreen

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val savedLanguage = LocalPrefsData.getLanguage(context)
            val layoutDirection =
                if (savedLanguage == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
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

                            // Splash Screen
                            composable(RouteScreen.Splash.route) {
                                var permissionGranted by remember { mutableStateOf(false) }
                                var gpsSettingsOpened by remember { mutableStateOf(false) }

                                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

                                // Re-check GPS when user returns from Settings
                                DisposableEffect(lifecycleOwner) {
                                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME && gpsSettingsOpened) {
                                            gpsSettingsOpened = false
                                            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                                            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                                                fetchCurrentLocation(context) { latLng ->
                                                    LocalPrefsData.saveLocation(
                                                        context,
                                                        latLng.latitude,
                                                        latLng.longitude
                                                    )
                                                    permissionGranted = true
                                                }
                                            } else {
                                                // GPS still off, re-open settings
                                                gpsSettingsOpened = true
                                                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                                context.startActivity(intent)
                                            }
                                        }
                                    }
                                    lifecycleOwner.lifecycle.addObserver(observer)
                                    onDispose {
                                        lifecycleOwner.lifecycle.removeObserver(observer)
                                    }
                                }

                                LocationPermissionGate(
                                    onPermissionGranted = {
                                        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                                        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                                            fetchCurrentLocation(context) { latLng ->
                                                LocalPrefsData.saveLocation(
                                                    context,
                                                    latLng.latitude,
                                                    latLng.longitude
                                                )
                                                permissionGranted = true
                                                LocalPrefsData.saveLocationType(context, "gps")
                                            }
                                        } else {
                                            // GPS is off — open settings and set flag for lifecycle observer
                                            gpsSettingsOpened = true
                                            val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                            context.startActivity(intent)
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

                            // Home Screen
                            composable(RouteScreen.Home.route) {
                                HomeScreen(modifier = Modifier.padding(innerPadding))
                            }

                            // Settings Screen
                            composable(RouteScreen.Settings.route) {
                                SettingsScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onMapClick = {
                                        navController.navigate(RouteScreen.Map.createRoute("settings"))
                                    }
                                )
                            }

                            // Favorite Screen
                            composable(RouteScreen.Favorite.route) { backStackEntry ->
                                val localWeatherRepo = LocalWeatherRepo(
                                    context,
                                    LocalDataSource(
                                        DatabaseProvider.getDatabase(context).favoriteLocationDao(),
                                        DatabaseProvider.getDatabase(context).alertDao()
                                    )
                                )
                                val remoteWeatherRepo = RemoteWeatherRepo(RemoteDataSource())

                                val favViewModel: FavoriteViewModel = viewModel(
                                    factory = FavoriteViewModelFactory(localWeatherRepo, remoteWeatherRepo)
                                )

                                // Listen for coordinates returned from MapScreen via savedStateHandle
                                val savedStateHandle = backStackEntry.savedStateHandle
                                val selectedLat by savedStateHandle.getStateFlow("selected_lat", 0.0).collectAsState()
                                val selectedLon by savedStateHandle.getStateFlow("selected_lon", 0.0).collectAsState()
                                val hasResult by savedStateHandle.getStateFlow("has_map_result", false).collectAsState()

                                LaunchedEffect(hasResult) {
                                    if (hasResult) {
                                        favViewModel.onLocationPicked(selectedLat, selectedLon)
                                        savedStateHandle["has_map_result"] = false
                                    }
                                }

                                FavouriteScreen(
                                    localWeatherRepo = localWeatherRepo,
                                    remoteWeatherRepo = remoteWeatherRepo,
                                    modifier = Modifier.padding(innerPadding),
                                    onNavigateToMap = {
                                        navController.navigate(RouteScreen.Map.createRoute("favorite"))
                                    }
                                )
                            }


                            // Map Screen
                            composable(
                                route = "map/{source}",
                                arguments = listOf(navArgument("source") { type = NavType.StringType })
                            ) { backStackEntry ->
                                val source = backStackEntry.arguments?.getString("source") ?: "favorite"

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
                                                    ?.savedStateHandle?.apply {
                                                        set("selected_lat", latLng.latitude)
                                                        set("selected_lon", latLng.longitude)
                                                        set("has_map_result", true)
                                                    }
                                            }
                                        }
                                        navController.popBackStack()
                                    }
                                )
                            }

                            // Alarm Screen
                            composable(RouteScreen.Alarms.route) {
                                AlertsScreen(modifier = Modifier.padding(innerPadding))
                            }
                        }
                    }
                }
            }
        }
    }
}




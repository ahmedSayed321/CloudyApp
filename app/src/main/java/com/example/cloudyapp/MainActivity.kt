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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cloudyapp.data.data_source.pref.LocationPrefs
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            CloudyAppTheme {
                val navController: NavHostController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomBarScreens = listOf(
                    RouteScreen.Home::class.qualifiedName,
                    RouteScreen.Settings::class.qualifiedName,
                    RouteScreen.Favorite::class.qualifiedName,
                    RouteScreen.Alarms::class.qualifiedName
                )
                Scaffold(modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute in bottomBarScreens) {
                            BottomNavigationBar(navController = navController)
                        }
                    }) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = RouteScreen.Splash
                    ) {
                        composable<RouteScreen.Splash> { innerPadding ->
                            var permissionGranted by remember { mutableStateOf(false) }
                            val context = LocalContext.current

                            LocationPermissionGate(
                                onPermissionGranted = {
                                    checkAndEnableLocation(context) {
                                        fetchCurrentLocation(context) { latLng ->
                                            LocationPrefs.saveLocation(context, latLng.latitude, latLng.longitude)
                                            permissionGranted = true
                                        }
                                    }
                                },
                                onPermissionDenied = {
                                    Toast.makeText(context, "Location permission is required", Toast.LENGTH_LONG).show()
                                }
                            )

                            if (permissionGranted) {
                                SplashScreen(
                                    onNavigateToHome = {
                                        navController.navigate(RouteScreen.Home) {
                                            popUpTo(RouteScreen.Splash) { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }


//                        composable<RouteScreen.Splash> {
//                            SplashScreen(
//                                modifier = Modifier.padding(innerPadding),
//                                onNavigateToHome = {
//                                    //navController.navigate(RouteScreen.Permission)
//                                    navController.navigate(RouteScreen.Home) {
//                                        popUpTo(RouteScreen.Splash) { inclusive = true }
//                                    }
//                                }
//                            )
//                        }




//                        composable<RouteScreen.Map> {
//                            val mapViewModel: MapPickerViewModel = viewModel(
//                                factory = MapPickerViewModelFactory(repository)
//                            )
//                            MapPickerScreen(
//                                nav = navController,
//                                viewModel = mapViewModel,
//                                initialLocation = LatLng(30.0444, 31.2357),
//                                showInitialMarker = true,
//                                onLocationSelected = { _, _ ->
//                                    navController.popBackStack()
//                                }
//                            )
//                        }

                        composable<RouteScreen.Map> {
                            MapScreen(
                                onLocationSelected = { latLng ->
                                    Log.d("MAP", "Lat: ${latLng.latitude}")
                                    Log.d("MAP", "Lon: ${latLng.longitude}")

                                    LocationPrefs.saveLocation(
                                        context = context,
                                        lat = latLng.latitude,
                                        lon = latLng.longitude
                                    )
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable<RouteScreen.Home> {
                            HomeScreen(
                                //viewModel = homeViewModel,
                                modifier = Modifier.padding(innerPadding),

                                )
                        }
                        composable<RouteScreen.Settings> {
                            SettingsScreen(
                                modifier = Modifier.padding(innerPadding),

                                )
                        }
                        composable<RouteScreen.Favorite> {
                            FavouriteScreen(
                                modifier = Modifier.padding(innerPadding),
                                onAddClick = {
                                    navController.navigate(RouteScreen.Map)
                                }
                                )
                        }

                        composable<RouteScreen.Alarms> {
                            AlarmScreen(
                                modifier = Modifier.padding(innerPadding),

                                )
                        }

                    }
                }
                }
            }
        }
    }


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CloudyAppTheme {
        Greeting("Android")
    }
}

fun getCurrentLocation(context: Context, onLocationFetched: (LatLng) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    try {
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                onLocationFetched(LatLng(location.latitude, location.longitude))
            } else {
                Toast.makeText(context, "Unable to get location", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: SecurityException) {
        e.printStackTrace()
    }
}

@SuppressLint("MissingPermission")
fun fetchCurrentLocation(context: Context, onLocationFetched: (LatLng) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.getCurrentLocation(
        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->
        if (location != null) {
            onLocationFetched(LatLng(location.latitude, location.longitude))
        } else {
            Toast.makeText(context, "Waiting for GPS...", Toast.LENGTH_SHORT).show()
        }
    }
}
//fun checkAndEnableLocation(context: Context) {
//    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
//    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
//
//    if (!isGpsEnabled) {
//        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
//        context.startActivity(intent)
//    }
//}

fun checkAndEnableLocation(context: Context, onGpsEnabled: () -> Unit) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        context.startActivity(intent)

        // هنا نقدر نعمل حاجة بسيطة: المستخدم لازم يرجع للتطبيق
        // وهنجرب fetchLocation تاني عند PermissionGranted
    } else {
        onGpsEnabled()
    }
}
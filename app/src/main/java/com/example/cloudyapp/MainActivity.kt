package com.example.cloudyapp

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cloudyapp.presentation.navigation.BottomNavigationBar
import com.example.cloudyapp.presentation.navigation.RouteScreen
import com.example.cloudyapp.presentation.view.alarm.AlarmScreen
import com.example.cloudyapp.presentation.view.favourite.FavouriteScreen
import com.example.cloudyapp.presentation.view.home.HomeScreen
import com.example.cloudyapp.presentation.view.splash.SplashScreen
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.utilites.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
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
                        composable<RouteScreen.Splash> {
                            SplashScreen(
                                modifier = Modifier.padding(innerPadding),
                                onNavigateToHome = {
                                    //navController.navigate(RouteScreen.Permission)
                                    navController.navigate(RouteScreen.Home) {
                                        popUpTo(RouteScreen.Splash) { inclusive = true }
                                    }
                                }
                            )
                        }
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


//                        composable<RouteScreen.Permission> {
//                            PermissionScreen(
//                                modifier = Modifier.padding(innerPadding),
//                                onNavigateToHome = {
//                                    //   navController.navigate(RouteScreen.Home)
//                                }
//                            )
//                        }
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
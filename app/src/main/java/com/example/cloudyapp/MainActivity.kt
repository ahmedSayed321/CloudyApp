package com.example.cloudyapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cloudyapp.data.data_source.pref.LocalPrefsData
import com.example.cloudyapp.presentation.navigation.AppNavHost
import com.example.cloudyapp.presentation.navigation.BottomNavigationBar
import com.example.cloudyapp.presentation.navigation.RouteScreen
import com.example.cloudyapp.ui.theme.CloudyAppTheme
import com.example.cloudyapp.utilites.AnimatedBackground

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
                AnimatedBackground(modifier = Modifier.fillMaxSize()) {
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
                        containerColor =  Color.Transparent,
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            if (currentRoute in bottomBarScreens) {
                                BottomNavigationBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->
                        AppNavHost(
                            navController = navController,
                            innerPadding = innerPadding
                        )
                    }
                }
                }
            }
        }
    }
}




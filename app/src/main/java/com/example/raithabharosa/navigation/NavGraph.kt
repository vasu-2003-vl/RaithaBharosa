package com.example.raithabharosa.navigation

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.raithabharosa.ui.screens.*
import com.example.raithabharosa.ui.viewmodel.CalendarViewModel
import com.example.raithabharosa.ui.viewmodel.FarmViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph() {
    val context = LocalContext.current
    val sharedPreferences = remember { context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE) }
    
    // Check if user is already logged in
    val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
    val startDestination = if (isLoggedIn) "home" else "welcome"

    val navController = rememberNavController()
    
    // Shared ViewModels
    val farmViewModel: FarmViewModel = viewModel()
    val calendarViewModel: CalendarViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable("welcome") {
            WelcomeScreen(navController)
        }

        composable("login") {
            AuthScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("dashboard") {
            DashboardScreen(navController)
        }

        composable("input") {
            InputScreen(navController, farmViewModel)
        }

        composable("calendar") {
            CalendarScreen(navController, calendarViewModel, farmViewModel)
        }

        composable("select_crop") {
            SelectCropScreen(navController)
        }

        composable("account") {
            AccountScreen(navController)
        }

        composable("history") {
            HistoryScreen(navController)
        }
    }
}

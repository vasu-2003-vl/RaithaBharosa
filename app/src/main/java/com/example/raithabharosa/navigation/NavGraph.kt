package com.example.raithabharosa.navigation

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.*
import com.example.raithabharosa.ui.screens.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph() {

    val context = LocalContext.current
    val sharedPreferences = remember {
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
    }

    // Check if user is already logged in
    val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
    val startDestination = if (isLoggedIn) "home" else "welcome"

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // 🌿 WELCOME SCREEN
        composable("welcome") {
            WelcomeScreen(navController)
        }

        // 🔐 LOGIN / AUTH SCREEN
        composable("login") {
            AuthScreen(navController)
        }

        // 🏠 HOME SCREEN
        composable("home") {
            HomeScreen(navController)
        }

        // 📊 DASHBOARD SCREEN
        composable("dashboard") {
            DashboardScreen(navController)
        }

        // 🌾 INPUT SCREEN (FARM DETAILS)
        composable("input") {
            InputScreen(navController)
        }

        // 📅 CALENDAR SCREEN
        composable("calendar") {
            CalendarScreen(navController)
        }

        // 🌱 SELECT CROP SCREEN
        composable("select_crop") {
            SelectCropScreen(navController)
        }
    }
}

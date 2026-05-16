package com.example.raithabharosa.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController

@Composable
fun BottomNav(navController: NavController) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {

        IconButton(onClick = { navController.navigate("home") }) {
            Icon(Icons.Default.Home, null)
        }

        IconButton(onClick = { navController.navigate("input") }) {
            Icon(Icons.Default.Edit, null)
        }

        IconButton(onClick = { navController.navigate("calendar") }) {
            Icon(Icons.Default.DateRange, null)
        }
    }
}
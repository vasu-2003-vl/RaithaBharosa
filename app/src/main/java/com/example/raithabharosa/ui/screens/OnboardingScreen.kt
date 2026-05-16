package com.example.raithabharosa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun OnboardingScreen(navController: NavController) {

    var name by remember { mutableStateOf("") }
    var crop by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Welcome Farmer 🌾", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter Name") }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = crop,
            onValueChange = { crop = it },
            label = { Text("Enter Crop")
            })

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            navController.navigate("dashboard")
        }) {
            Text("Continue")
        }
    }
}
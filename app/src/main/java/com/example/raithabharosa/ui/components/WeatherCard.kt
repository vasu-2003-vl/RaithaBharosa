package com.example.raithabharosa.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun WeatherCard() {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF43A047))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Today's Weather", color = Color.White)
            Text("33°C", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Text("Cloudy", color = Color.White)
        }
    }
}
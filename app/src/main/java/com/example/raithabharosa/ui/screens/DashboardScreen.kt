package com.example.raithabharosa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.raithabharosa.ui.viewmodel.WeatherUiState
import com.example.raithabharosa.ui.viewmodel.WeatherViewModel

@Composable
fun DashboardScreen(navController: NavController, weatherViewModel: WeatherViewModel = viewModel()) {
    val weatherState by weatherViewModel.weatherState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Farm Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFF1B5E20),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

        when (weatherState) {
            is WeatherUiState.Loading -> {
                CircularProgressIndicator(color = Color(0xFF1B5E20))
            }
            is WeatherUiState.Success -> {
                val data = (weatherState as WeatherUiState.Success).data
                
                // Real-time Soil Moisture Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Soil Moisture Level", color = Color.Gray, fontSize = 16.sp)
                        Text(
                            text = data.soilMoisture,
                            style = MaterialTheme.typography.displayMedium,
                            color = Color(0xFF2196F3),
                            fontWeight = FontWeight.Bold
                        )
                        
                        val moistureValue = data.soilMoisture.replace("%", "").toIntOrNull() ?: 0
                        Text(
                            text = when {
                                moistureValue < 30 -> "Soil is Dry - Irrigation Recommended 💧"
                                moistureValue > 70 -> "Soil is Wet - No watering needed ✅"
                                else -> "Optimal Moisture Level 🌱"
                            },
                            color = Color.DarkGray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Sowing Index (Calculated from Moisture & Temp)
                val tempValue = data.temperature.replace("°C", "").toIntOrNull() ?: 25
                val moistureValue = data.soilMoisture.replace("%", "").toIntOrNull() ?: 50
                val sowingIndex = (moistureValue + (40 - tempValue)) / 2 + 30 // Mock calculation logic

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Sowing Index Score", fontWeight = FontWeight.Bold)
                        Text(
                            "$sowingIndex%",
                            style = MaterialTheme.typography.displayLarge,
                            color = if (sowingIndex > 70) Color(0xFF2E7D32) else Color.Red
                        )
                        Text(
                            if (sowingIndex > 70) "Perfect time to sow! 🌾"
                            else "Wait for better conditions"
                        )
                    }
                }
            }
            is WeatherUiState.Error -> {
                Text("Failed to load real-time data", color = Color.Red)
                Button(onClick = { weatherViewModel.fetchWeatherData() }) {
                    Text("Retry")
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { navController.navigate("input") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
            ) {
                Text("Update Soil Data")
            }

            OutlinedButton(
                onClick = { navController.navigate("calendar") },
                modifier = Modifier.weight(1f)
            ) {
                Text("View Calendar")
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

package com.example.raithabharosa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.raithabharosa.ui.components.SoilItem
import com.example.raithabharosa.ui.viewmodel.FarmUiState
import com.example.raithabharosa.ui.viewmodel.FarmViewModel
import com.example.raithabharosa.ui.viewmodel.WeatherUiState
import com.example.raithabharosa.ui.viewmodel.WeatherViewModel

@Composable
fun DashboardScreen(
    navController: NavController, 
    weatherViewModel: WeatherViewModel = viewModel(),
    farmViewModel: FarmViewModel = viewModel()
) {
    val weatherState by weatherViewModel.weatherState
    val farmState by farmViewModel.farmState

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

        Spacer(modifier = Modifier.height(20.dp))

        if (farmState is FarmUiState.Loading || weatherState is WeatherUiState.Loading) {
            CircularProgressIndicator(color = Color(0xFF1B5E20))
        } else if (farmState is FarmUiState.Success && weatherState is WeatherUiState.Success) {
            val farmData = (farmState as FarmUiState.Success).data
            val weatherData = (weatherState as WeatherUiState.Success).data

            // Real-time Soil moisture (combined from farm sensors if available, else weather)
            val moisture = farmData.moistureLevel
            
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
                    Text("Live Soil Moisture", color = Color.Gray, fontSize = 16.sp)
                    Text(
                        text = moisture,
                        style = MaterialTheme.typography.displayMedium,
                        color = Color(0xFF2196F3),
                        fontWeight = FontWeight.Bold
                    )
                    
                    val moistureValue = moisture.replace("%", "").toIntOrNull() ?: 0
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

            Spacer(modifier = Modifier.height(16.dp))

            // Soil Health Details from Backend
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Soil Health Indicators", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SoilItem("pH", farmData.phLevel.toString(), Color.Green, Icons.Default.Science)
                        SoilItem("N", farmData.nitrogen, if(farmData.nitrogen == "High") Color.Green else Color(0xFFFFA000), Icons.Default.Grass)
                        SoilItem("P", farmData.phosphorus, Color.Red, Icons.Default.WaterDrop)
                        SoilItem("K", farmData.potassium, Color.Green, Icons.Default.Eco)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sowing Index (Calculated)
            val tempValue = weatherData.temperature.replace("°C", "").toIntOrNull() ?: 25
            val currentMoistureValue = moisture.replace("%", "").toIntOrNull() ?: 50
            val sowingIndex = ((currentMoistureValue + (40 - tempValue)) / 2 + 30).coerceIn(0, 100)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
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
                        if (sowingIndex > 70) "Perfect time to sow ${farmData.crop}! 🌾"
                        else "Wait for better conditions for ${farmData.crop}"
                    )
                }
            }
        } else {
            Text("Failed to load real-time data", color = Color.Red)
            Button(onClick = { 
                farmViewModel.fetchFarmData()
                weatherViewModel.fetchWeatherData() 
            }) {
                Text("Retry Sync")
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

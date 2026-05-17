package com.example.raithabharosa.ui.viewmodel

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raithabharosa.data.api.RetrofitInstance
import kotlinx.coroutines.launch

// UI STATE
sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val data: WeatherData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

// SIMPLE UI MODEL
data class WeatherData(
    val temperature: String,
    val condition: String,
    val humidity: String,
    val windSpeed: String,
    val soilMoisture: String
)

class WeatherViewModel : ViewModel() {

    var weatherState = mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    private val apiKey = "051926daa5c8c820910f6bb45a59350b"

    fun fetchWeatherData(city: String = "Bengaluru") {
        viewModelScope.launch {
            weatherState.value = WeatherUiState.Loading
            try {
                val response = RetrofitInstance.api.getWeather(city, apiKey)

                val data = WeatherData(
                    temperature = "${response.main.temp}°C",
                    condition = response.weather[0].description,
                    humidity = "${response.main.humidity}%",
                    windSpeed = "${response.wind.speed} km/h",
                    soilMoisture = "45%" // Simulated soil moisture as most free APIs don't provide it
                )

                weatherState.value = WeatherUiState.Success(data)

            } catch (e: Exception) {
                weatherState.value = WeatherUiState.Error(e.message ?: "Error connecting to server")
            }
        }
    }
}

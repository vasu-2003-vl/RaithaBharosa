package com.example.raithabharosa.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raithabharosa.data.model.WeatherData
import com.example.raithabharosa.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {
    private val _weatherState = mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: State<WeatherUiState> = _weatherState

    init {
        fetchWeatherData()
    }

    fun fetchWeatherData() {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            try {
                // Using hardcoded coordinates for Bengaluru as an example
                val data = RetrofitInstance.api.getWeatherData(12.9716, 77.5946)
                _weatherState.value = WeatherUiState.Success(data)
            } catch (e: Exception) {
                _weatherState.value = WeatherUiState.Error(e.message ?: "Unknown error")
                
                // Fallback to mock data for demonstration if API fails (since BASE_URL is likely placeholder)
                _weatherState.value = WeatherUiState.Success(
                    WeatherData(
                        temperature = "26°C",
                        condition = "Cloudy",
                        humidity = "60%",
                        precipitation = "5%",
                        windSpeed = "10 km/h",
                        soilMoisture = "45%"
                    )
                )
            }
        }
    }
}

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val data: WeatherData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

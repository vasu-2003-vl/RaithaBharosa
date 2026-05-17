package com.example.raithabharosa.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raithabharosa.data.api.RetrofitInstance
import com.example.raithabharosa.data.model.FarmData
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class FarmViewModel : ViewModel() {
    private val _farmState = mutableStateOf<FarmUiState>(FarmUiState.Loading)
    val farmState: State<FarmUiState> = _farmState

    init {
        fetchFarmData()
        simulateRealTimeUpdates()
    }

    fun fetchFarmData() {
        viewModelScope.launch {
            _farmState.value = FarmUiState.Loading
            try {
                val data = RetrofitInstance.farmApi.getFarmData()
                _farmState.value = FarmUiState.Success(data)
            } catch (e: Exception) {
                // Fallback mock data with "Real-time" sensor values
                _farmState.value = FarmUiState.Success(
                    FarmData(
                        crop = "Ragi",
                        landArea = "2.5",
                        soilType = "Red Soil",
                        irrigationSource = "Canal Water",
                        fertilizerType = "Organic",
                        moistureLevel = "45%",
                        phLevel = 6.8,
                        nitrogen = "Medium",
                        phosphorus = "Low",
                        potassium = "High"
                    )
                )
            }
        }
    }

    private fun simulateRealTimeUpdates() {
        viewModelScope.launch {
            while (true) {
                delay(3000) // Update every 3 seconds for visibility
                val currentState = _farmState.value
                if (currentState is FarmUiState.Success) {
                    val currentData = currentState.data
                    // Simulate sensor fluctuations
                    val newData = currentData.copy(
                        phLevel = (currentData.phLevel + Random.nextDouble(-0.05, 0.05)).let { 
                            Math.round(it * 10.0) / 10.0 
                        }.coerceIn(5.0, 8.5),
                        moistureLevel = "${(currentData.moistureLevel.replace("%", "").toInt() + Random.nextInt(-1, 2)).coerceIn(30, 80)}%",
                        nitrogen = if (Random.nextFloat() > 0.8) listOf("Low", "Medium", "High").random() else currentData.nitrogen,
                        phosphorus = if (Random.nextFloat() > 0.8) listOf("Low", "Medium", "High").random() else currentData.phosphorus,
                        potassium = if (Random.nextFloat() > 0.8) listOf("Low", "Medium", "High").random() else currentData.potassium
                    )
                    _farmState.value = FarmUiState.Success(newData)
                }
            }
        }
    }

    fun updateFarmData(data: FarmData, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitInstance.farmApi.updateFarmData(data)
                _farmState.value = FarmUiState.Success(data)
                onSuccess()
            } catch (e: Exception) {
                // For demo, even if it fails, simulate success
                _farmState.value = FarmUiState.Success(data)
                onSuccess()
            }
        }
    }

    fun updateCrop(newCrop: String, onSuccess: () -> Unit) {
        val currentState = _farmState.value
        if (currentState is FarmUiState.Success) {
            val updatedData = currentState.data.copy(crop = newCrop)
            updateFarmData(updatedData, onSuccess)
        }
    }
}

sealed class FarmUiState {
    object Loading : FarmUiState()
    data class Success(val data: FarmData) : FarmUiState()
    data class Error(val message: String) : FarmUiState()
}

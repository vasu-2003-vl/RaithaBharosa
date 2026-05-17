package com.example.raithabharosa.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

data class FarmData(
    val crop: String = "Ragi",
    val soil: String = "Red Soil",
    val irrigation: String = "Canal Water",
    val fertilizer: String = "Organic"
)

class FarmDataViewModel : ViewModel() {

    var farmData = mutableStateOf(FarmData())
        private set

    fun updateData(
        crop: String,
        soil: String,
        irrigation: String,
        fertilizer: String
    ) {
        farmData.value = FarmData(crop, soil, irrigation, fertilizer)
    }
}
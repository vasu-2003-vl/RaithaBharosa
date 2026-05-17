package com.example.raithabharosa.data.model

data class FarmData(
    val crop: String,
    val landArea: String,
    val soilType: String,
    val irrigationSource: String,
    val fertilizerType: String,
    val moistureLevel: String = "0%",
    val phLevel: Double = 7.0,
    val nitrogen: String = "Normal",
    val phosphorus: String = "Normal",
    val potassium: String = "Normal"
)

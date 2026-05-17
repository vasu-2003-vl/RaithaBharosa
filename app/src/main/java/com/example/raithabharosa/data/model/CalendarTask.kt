package com.example.raithabharosa.data.model

data class CalendarTask(
    val id: Int,
    val title: String,
    val description: String,
    val time: String?,
    val type: String, // e.g., "Sowing", "Fertilizing", "Irrigation", "Pest"
    val date: String // ISO Format yyyy-MM-dd
)

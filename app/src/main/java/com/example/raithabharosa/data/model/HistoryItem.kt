package com.example.raithabharosa.data.model

data class HistoryItem(
    val id: String,
    val type: String, // "Farm Update" or "Calendar Task"
    val title: String,
    val date: String,
    val description: String
)

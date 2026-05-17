package com.example.raithabharosa.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raithabharosa.data.api.RetrofitInstance
import com.example.raithabharosa.data.model.CalendarTask
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class CalendarViewModel : ViewModel() {
    private val _calendarState = mutableStateOf<CalendarUiState>(CalendarUiState.Loading)
    val calendarState: State<CalendarUiState> = _calendarState

    fun fetchTasksForDate(date: LocalDate, crop: String) {
        viewModelScope.launch {
            _calendarState.value = CalendarUiState.Loading
            try {
                val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                // In a real app, passing crop to API
                val tasks = RetrofitInstance.calendarApi.getTasks(dateString)
                _calendarState.value = CalendarUiState.Success(tasks)
            } catch (e: Exception) {
                // Crop-specific mock tasks
                val mockTasks = when (crop) {
                    "Paddy" -> listOf(
                        CalendarTask(1, "Nursery Management", "Prepare paddy nursery bed", "07:30 AM", "Sowing", date.toString()),
                        CalendarTask(2, "Water Level Check", "Maintain 2-5cm water level", "09:00 AM", "Irrigation", date.toString()),
                        CalendarTask(3, "Zinc Application", "Apply Zinc Sulphate", "04:30 PM", "Fertilizing", date.toString())
                    )
                    "Sugarcane" -> listOf(
                        CalendarTask(1, "Sett Treatment", "Treat setts with fungicides", "08:00 AM", "Sowing", date.toString()),
                        CalendarTask(2, "Earthing Up", "Perform first earthing up", "11:00 AM", "Agriculture", date.toString()),
                        CalendarTask(3, "Trash Mulching", "Spread trash between rows", "05:00 PM", "Agriculture", date.toString())
                    )
                    "Wheat" -> listOf(
                        CalendarTask(1, "CRI Stage Irrigation", "Irrigate at Crown Root Initiation", "08:30 AM", "Irrigation", date.toString()),
                        CalendarTask(2, "Urea Top Dressing", "Apply first dose of Urea", "10:30 AM", "Fertilizing", date.toString()),
                        CalendarTask(3, "Weed Control", "Check for Phalaris minor", "04:00 PM", "Pest", date.toString())
                    )
                    else -> listOf( // Ragi or Default
                        CalendarTask(1, "Fertilizer Application", "Apply FYM or compost manure", "08:00 AM", "Fertilizing", date.toString()),
                        CalendarTask(2, "Irrigation", "Light irrigation recommended", "10:00 AM", "Irrigation", date.toString()),
                        CalendarTask(3, "Pest Control", "Apply neem oil spray", "04:00 PM", "Pest", date.toString())
                    )
                }
                _calendarState.value = CalendarUiState.Success(mockTasks)
            }
        }
    }
}

sealed class CalendarUiState {
    object Loading : CalendarUiState()
    data class Success(val tasks: List<CalendarTask>) : CalendarUiState()
    data class Error(val message: String) : CalendarUiState()
}

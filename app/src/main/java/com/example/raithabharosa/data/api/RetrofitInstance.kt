package com.example.raithabharosa.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val WEATHER_BASE_URL = "https://api.openweathermap.org/data/2.5/"
    private const val FARM_BASE_URL = "https://your-farm-backend.com/api/" // Replace with actual backend URL

    val weatherApi: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(WEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }

    val api: WeatherApiService get() = weatherApi // Alias for backward compatibility if needed

    val farmApi: FarmApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FARM_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FarmApiService::class.java)
    }

    val calendarApi: CalendarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(FARM_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CalendarApiService::class.java)
    }
}
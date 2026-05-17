package com.example.raithabharosa.data.api

import com.example.raithabharosa.data.model.CalendarTask
import retrofit2.http.GET
import retrofit2.http.Query

interface CalendarApiService {
    @GET("calendar/tasks")
    suspend fun getTasks(
        @Query("date") date: String // yyyy-MM-dd
    ): List<CalendarTask>
}

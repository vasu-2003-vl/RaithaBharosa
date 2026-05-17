package com.example.raithabharosa.data.api

import com.example.raithabharosa.data.model.FarmData
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface FarmApiService {
    @GET("farm/details")
    suspend fun getFarmData(): FarmData

    @POST("farm/update")
    suspend fun updateFarmData(@Body data: FarmData): Any
}

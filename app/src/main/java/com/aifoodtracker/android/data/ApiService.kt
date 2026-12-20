package com.aifoodtracker.android.data

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body req: AuthRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body req: AuthRequest): AuthResponse

    @Multipart
    @POST("api/meals/scan")
    suspend fun scan(@Part image: MultipartBody.Part): ScanResponse

    @POST("api/meals")
    suspend fun logMeal(@Body req: LogMealRequest): Meal

    @GET("api/meals")
    suspend fun meals(): List<Meal>

    @PUT("api/meals/{id}")
    suspend fun updateMeal(@Path("id") id: Long, @Body req: UpdateMealRequest): Meal

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(@Path("id") id: Long)
}
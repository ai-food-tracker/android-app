package com.aifoodtracker.android.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Holds the login token while the app is open
object TokenStore {
    var token: String? = null
}

object ApiClient {

    // 10.0.2.2 is how the Android emulator reaches your Mac
    private const val BASE_URL = "http://10.0.2.2:8080/"

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
            TokenStore.token?.let { request.addHeader("Authorization", "Bearer $it") }
            chain.proceed(request.build())
        }
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
package com.aifoodtracker.android.data

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// Holds the login token while the app is open
object TokenStore {
    private const val PREFS = "platesense_prefs"
    private const val KEY = "jwt"
    private var prefs: SharedPreferences? = null

    // Compose watches this, so the screen switches the moment the token changes
    private var current by mutableStateOf<String?>(null)

    var token: String?
        get() = current
        set(value) {
            current = value
            prefs?.edit()?.apply {
                if (value == null) remove(KEY) else putString(KEY, value)
            }?.apply()
        }

    // Call once when the app starts
    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        current = prefs?.getString(KEY, null)
    }
}

object ApiClient {

    // 10.0.2.2 is how the Android emulator reaches your Mac
    private const val BASE_URL = "http://localhost:8080/"

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
            TokenStore.token?.let { request.addHeader("Authorization", "Bearer $it") }
            chain.proceed(request.build())
        }
        .addInterceptor { chain ->
            val response = chain.proceed(chain.request())
            // Wrong password at login also gives 401, but then there's no token yet
            if (response.code == 401 && TokenStore.token != null) {
                TokenStore.token = null
            }
            response
        }
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
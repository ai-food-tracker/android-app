package com.aifoodtracker.android.screens

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aifoodtracker.android.data.ApiClient
import com.aifoodtracker.android.data.LogMealRequest
import com.aifoodtracker.android.data.ScanResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException
import com.aifoodtracker.android.data.MealType

class ScanViewModel(app: Application) : AndroidViewModel(app) {

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var result by mutableStateOf<ScanResponse?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    fun scan(uri: Uri) {
        viewModelScope.launch {
            loading = true
            error = null
            result = null
            message = null
            try {
                // Read the chosen photo's bytes off the main thread
                val bytes = withContext(Dispatchers.IO) {
                    getApplication<Application>().contentResolver
                        .openInputStream(uri)?.use { it.readBytes() }
                } ?: throw IOException("Could not read the photo")

                val body = bytes.toRequestBody("image/jpeg".toMediaType())
                val part = MultipartBody.Part.createFormData("image", "photo.jpg", body)
                result = ApiClient.api.scan(part)
            } catch (e: HttpException) {
                error = when (e.code()) {
                    401 -> "Session expired. Please log in again."
                    503 -> "Food recognition is unavailable right now"
                    else -> "Server error (${e.code()})"
                }
            } catch (e: IOException) {
                Log.e("Scan", "Network error", e)
                error = "Can't reach the server. Is the backend running?"
            } finally {
                loading = false
            }
        }
    }

    fun logMeal(dishKey: String, portion: Double, mealType: MealType = MealType.now()) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                val meal = ApiClient.api.logMeal(LogMealRequest(dishKey, portion, mealType.name))
                message = "Logged ${meal.displayName}: ${meal.calories} kcal"
                result = null
            } catch (e: HttpException) {
                error = "Could not save the meal (${e.code()})"
            } catch (e: IOException) {
                Log.e("Scan", "Network error", e)
                error = "Can't reach the server. Is the backend running?"
            } finally {
                loading = false
            }
        }
    }
    /** Called once the message has been shown, so it never shows again by mistake. */
    fun clearMessage() {
        message = null
    }
}
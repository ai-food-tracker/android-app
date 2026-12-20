package com.aifoodtracker.android.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifoodtracker.android.data.ApiClient
import com.aifoodtracker.android.data.Meal
import kotlinx.coroutines.launch
import java.io.IOException

class TrendsViewModel : ViewModel() {
    var meals by mutableStateOf<List<Meal>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                meals = ApiClient.api.meals()
            } catch (e: IOException) {
                Log.e("Trends", "Network error", e)
                error = "Can't reach the server. Is the backend running?"
            } catch (e: Exception) {
                Log.e("Trends", "Failed", e)
                error = "Could not load your history"
            } finally {
                loading = false
            }
        }
    }
}
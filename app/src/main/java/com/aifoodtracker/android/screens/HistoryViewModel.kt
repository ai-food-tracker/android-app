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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private fun isToday(iso: String): Boolean = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
} catch (e: Exception) { false }

fun timeOf(iso: String): String = try {
    DateTimeFormatter.ofPattern("h:mm a")
        .format(Instant.parse(iso).atZone(ZoneId.systemDefault()))
} catch (e: Exception) { "" }

class HistoryViewModel : ViewModel() {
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
                meals = ApiClient.api.meals().filter { isToday(it.loggedAt) }
            } catch (e: IOException) {
                Log.e("History", "Network error", e)
                error = "Can't reach the server. Is the backend running?"
            } catch (e: Exception) {
                Log.e("History", "Failed", e)
                error = "Could not load meals"
            } finally {
                loading = false
            }
        }
    }
}
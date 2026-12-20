package com.aifoodtracker.android.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifoodtracker.android.data.ApiClient
import com.aifoodtracker.android.data.FavouriteStore
import com.aifoodtracker.android.data.Meal
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val MAX_RECENT = 6

data class QuickItem(
    val dishKey: String,
    val displayName: String,
    val portion: Double,
    val calories: Int
)

private fun isLoggedToday(iso: String): Boolean = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
} catch (e: Exception) { false }

class QuickLogViewModel : ViewModel() {
    /** Every meal of the user, newest first. */
    var meals by mutableStateOf<List<Meal>>(emptyList())
        private set

    fun load() {
        viewModelScope.launch {
            try {
                meals = ApiClient.api.meals()
            } catch (e: Exception) {
                // This is an extra, so a failure just leaves the old data
                Log.e("QuickLog", "Could not load meals", e)
            }
        }
    }

    val todayMeals: List<Meal>
        get() = meals.filter { isLoggedToday(it.loggedAt) }

    /** Favourites first, then recent dishes. One entry per dish, using its latest portion. */
    val items: List<QuickItem>
        get() {
            // The server returns newest first, so distinctBy keeps the latest meal of each dish
            val latest = meals.distinctBy { it.dishKey }
            val (favourites, others) = latest.partition { it.dishKey in FavouriteStore.keys }
            return (favourites + others.take(MAX_RECENT)).map {
                QuickItem(it.dishKey, it.displayName, it.portion, it.calories)
            }
        }
}
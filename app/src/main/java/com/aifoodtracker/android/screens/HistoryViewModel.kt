package com.aifoodtracker.android.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifoodtracker.android.data.ApiClient
import com.aifoodtracker.android.data.Meal
import com.aifoodtracker.android.data.MealType
import com.aifoodtracker.android.data.UpdateMealRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// How long the user has to tap "Undo" before the delete is really sent
private const val UNDO_MS = 4500L

private fun isToday(iso: String): Boolean = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate() == LocalDate.now()
} catch (e: Exception) { false }

fun timeOf(iso: String): String = try {
    DateTimeFormatter.ofPattern("h:mm a")
        .format(Instant.parse(iso).atZone(ZoneId.systemDefault()))
} catch (e: Exception) { "" }

class HistoryViewModel : ViewModel() {
    // Every meal of the user (the server returns them newest first)
    private var allMeals by mutableStateOf<List<Meal>>(emptyList())

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    // Meals the user swiped away that are waiting out the undo time
    private var hiddenIds by mutableStateOf<Set<Long>>(emptySet())
    private val pending = mutableMapOf<Long, Job>()

    /** All meals except the ones just swiped away. Used for streaks and badges. */
    val visibleAll: List<Meal>
        get() = allMeals.filter { it.id !in hiddenIds }

    /** Today's meals, without the ones just swiped away. */
    val visibleMeals: List<Meal>
        get() = visibleAll.filter { isToday(it.loggedAt) }

    fun load() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                allMeals = ApiClient.api.meals()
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

    /** Hides the meal now and deletes it on the server after the undo time. */
    fun deleteWithUndo(id: Long) {
        hiddenIds = hiddenIds + id
        pending[id] = viewModelScope.launch {
            delay(UNDO_MS)
            pending.remove(id)
            try {
                ApiClient.api.deleteMeal(id)
                allMeals = allMeals.filter { it.id != id }
            } catch (e: IOException) {
                Log.e("History", "Network error", e)
                error = "Can't reach the server. The meal was not deleted."
            } catch (e: Exception) {
                Log.e("History", "Delete failed", e)
                error = "Could not delete the meal"
            } finally {
                hiddenIds = hiddenIds - id
            }
        }
    }

    fun undoDelete(id: Long) {
        pending.remove(id)?.cancel()
        hiddenIds = hiddenIds - id
    }

    fun updateMeal(id: Long, portion: Double, type: MealType) {
        viewModelScope.launch {
            error = null
            try {
                val updated = ApiClient.api.updateMeal(
                    id, UpdateMealRequest(portion = portion, mealType = type.name)
                )
                allMeals = allMeals.map { if (it.id == id) updated else it }
            } catch (e: IOException) {
                Log.e("History", "Network error", e)
                error = "Can't reach the server. Is the backend running?"
            } catch (e: Exception) {
                Log.e("History", "Update failed", e)
                error = "Could not save the changes"
            }
        }
    }
}
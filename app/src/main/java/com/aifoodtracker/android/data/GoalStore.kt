package com.aifoodtracker.android.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Optional daily goals, saved on the device. null means "not set by the user". */
object GoalStore {
    const val DEFAULT_CALORIES = 2000

    private var prefs: SharedPreferences? = null

    var calories by mutableStateOf<Int?>(null)
        private set
    var protein by mutableStateOf<Int?>(null)
        private set
    var carbs by mutableStateOf<Int?>(null)
        private set
    var fat by mutableStateOf<Int?>(null)
        private set

    /** The calorie goal to actually use: the user's, or the default. */
    val calorieGoal: Int get() = calories ?: DEFAULT_CALORIES

    /** Safe to call many times; only the first call does anything. */
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("goals", Context.MODE_PRIVATE)
        prefs = p
        calories = p.getGoal("calories")
        protein = p.getGoal("protein")
        carbs = p.getGoal("carbs")
        fat = p.getGoal("fat")
    }

    fun save(newCalories: Int?, newProtein: Int?, newCarbs: Int?, newFat: Int?) {
        calories = newCalories
        protein = newProtein
        carbs = newCarbs
        fat = newFat
        prefs?.edit()?.let { e ->
            e.putOrRemove("calories", newCalories)
            e.putOrRemove("protein", newProtein)
            e.putOrRemove("carbs", newCarbs)
            e.putOrRemove("fat", newFat)
            e.apply()
        }
    }

    private fun SharedPreferences.getGoal(key: String): Int? =
        if (contains(key)) getInt(key, 0) else null

    private fun SharedPreferences.Editor.putOrRemove(key: String, value: Int?) {
        if (value == null) remove(key) else putInt(key, value)
    }
}
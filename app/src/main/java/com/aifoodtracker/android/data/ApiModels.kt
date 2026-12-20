package com.aifoodtracker.android.data

data class AuthRequest(val email: String, val password: String)
data class AuthResponse(val token: String)

data class Suggestion(
    val dishKey: String,
    val displayName: String,
    val confidence: Double,
    val serving: String,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val vegetarian: Boolean
)

data class ScanResponse(
    val suggestions: List<Suggestion>,
    val confident: Boolean = true
)

// mealType defaults to the phone's current time of day (BREAKFAST, LUNCH, SNACK or DINNER)
data class LogMealRequest(
    val dishKey: String,
    val portion: Double,
    val mealType: String? = MealType.now().name
)

// Fields left null are not sent, so the server keeps the old value
data class UpdateMealRequest(
    val dishKey: String? = null,
    val portion: Double? = null,
    val mealType: String? = null
)

data class Meal(
    val id: Long,
    val dishKey: String,
    val displayName: String,
    val portion: Double,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val loggedAt: String,
    val mealType: String? = null,
    val vegetarian: Boolean = true
)
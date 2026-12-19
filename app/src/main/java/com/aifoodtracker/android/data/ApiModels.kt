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

data class LogMealRequest(val dishKey: String, val portion: Double)

data class Meal(
    val id: Long,
    val dishKey: String,
    val displayName: String,
    val portion: Double,
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val loggedAt: String
)
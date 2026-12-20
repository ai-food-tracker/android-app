package com.aifoodtracker.android.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector
import com.aifoodtracker.android.data.Meal
import com.aifoodtracker.android.data.MealType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StreakInfo(val current: Int, val longest: Int, val loggedToday: Boolean)

/** What a badge shows inside its circle. */
sealed interface BadgeIcon {
    data class Vector(val image: ImageVector) : BadgeIcon
    data class Count(val text: String) : BadgeIcon
    data object Target : BadgeIcon
}

data class Badge(val icon: BadgeIcon, val title: String, val hint: String, val unlocked: Boolean)

private fun loggedDate(iso: String): LocalDate? = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
} catch (e: Exception) { null }

fun computeStreak(meals: List<Meal>, today: LocalDate = LocalDate.now()): StreakInfo {
    val days = meals.mapNotNull { loggedDate(it.loggedAt) }.toSet()
    if (days.isEmpty()) return StreakInfo(0, 0, false)

    val loggedToday = today in days

    // Current streak: count back from today, or from yesterday if today has no meal yet
    var cursor = if (loggedToday) today else today.minusDays(1)
    var current = 0
    while (cursor in days) {
        current++
        cursor = cursor.minusDays(1)
    }

    // Longest streak: the longest run of consecutive days
    val sorted = days.sorted()
    var longest = 1
    var run = 1
    for (i in 1 until sorted.size) {
        run = if (sorted[i - 1].plusDays(1) == sorted[i]) run + 1 else 1
        if (run > longest) longest = run
    }

    return StreakInfo(current, longest, loggedToday)
}

fun computeBadges(meals: List<Meal>, streak: StreakInfo, calorieGoal: Int): List<Badge> {
    val byDay = meals.groupBy { loggedDate(it.loggedAt) }.filterKeys { it != null }

    val fullDay = byDay.values.any { dayMeals ->
        val types = dayMeals.map { MealType.parse(it.mealType) }.toSet()
        MealType.BREAKFAST in types && MealType.LUNCH in types && MealType.DINNER in types
    }
    val onTarget = byDay.values.any { dayMeals ->
        val kcal = dayMeals.sumOf { it.calories }
        kcal >= calorieGoal * 0.9 && kcal <= calorieGoal * 1.05
    }
    val dishCount = meals.map { it.dishKey }.toSet().size

    return listOf(
        Badge(BadgeIcon.Vector(Icons.Default.Check), "First bite", "Log your first meal", meals.isNotEmpty()),
        Badge(BadgeIcon.Count("3"), "3-day streak", "Log meals 3 days in a row", streak.longest >= 3),
        Badge(BadgeIcon.Count("7"), "Week warrior", "Log meals 7 days in a row", streak.longest >= 7),
        Badge(BadgeIcon.Count("14"), "Two weeks strong", "Log meals 14 days in a row", streak.longest >= 14),
        Badge(BadgeIcon.Count("30"), "Month master", "Log meals 30 days in a row", streak.longest >= 30),
        Badge(BadgeIcon.Vector(Icons.Default.Favorite), "Foodie", "Log 10 different dishes", dishCount >= 10),
        Badge(BadgeIcon.Vector(Icons.Default.DateRange), "Full day", "Log breakfast, lunch and dinner in one day", fullDay),
        Badge(BadgeIcon.Target, "On target", "Land at 90 to 105% of your calorie goal in a day", onTarget)
    )
}
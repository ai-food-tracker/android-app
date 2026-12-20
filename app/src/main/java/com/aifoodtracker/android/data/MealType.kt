package com.aifoodtracker.android.data

import java.time.LocalTime

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACK("Snack"),
    DINNER("Dinner");

    companion object {
        // Same time ranges as the backend
        fun fromHour(hour: Int): MealType = when {
            hour in 5..10 -> BREAKFAST
            hour in 11..15 -> LUNCH
            hour in 16..18 -> SNACK
            hour >= 19 -> DINNER
            else -> SNACK
        }

        fun now(): MealType = fromHour(LocalTime.now().hour)

        fun parse(name: String?): MealType = entries.firstOrNull { it.name == name } ?: SNACK
    }
}
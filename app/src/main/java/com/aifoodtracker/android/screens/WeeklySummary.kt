package com.aifoodtracker.android.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aifoodtracker.android.data.Meal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.roundToInt

data class WeeklySummary(
    val avgKcal: Int,
    val daysLogged: Int,
    val avgProtein: Int,
    val changePercent: Int?   // compared with the 7 days before; null if there was nothing to compare
)

private fun summaryDate(iso: String): LocalDate? = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
} catch (e: Exception) { null }

/** Last 7 days (including today) against the 7 days before. Null if nothing was logged in the last 7 days. */
fun computeWeeklySummary(meals: List<Meal>, today: LocalDate = LocalDate.now()): WeeklySummary? {
    val byDay: Map<LocalDate, List<Meal>> = meals
        .mapNotNull { m -> summaryDate(m.loggedAt)?.let { it to m } }
        .groupBy({ it.first }, { it.second })

    // Meals grouped per day, for the days between start and end
    fun days(start: LocalDate, end: LocalDate): List<List<Meal>> =
        byDay.filterKeys { !it.isBefore(start) && !it.isAfter(end) }.values.toList()

    val thisWeek = days(today.minusDays(6), today)
    if (thisWeek.isEmpty()) return null
    val lastWeek = days(today.minusDays(13), today.minusDays(7))

    val avgKcal = thisWeek.map { d -> d.sumOf { it.calories } }.average()
    val avgProtein = thisWeek.map { d -> d.sumOf { it.protein } }.average()

    val change = if (lastWeek.isEmpty()) {
        null
    } else {
        val lastAvg = lastWeek.map { d -> d.sumOf { it.calories } }.average()
        if (lastAvg > 0) ((avgKcal - lastAvg) / lastAvg * 100).roundToInt() else null
    }

    return WeeklySummary(avgKcal.roundToInt(), thisWeek.size, avgProtein.roundToInt(), change)
}

@Composable
fun WeeklySummaryCard(summary: WeeklySummary?) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
        ) {
            Text("Weekly summary", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)

            if (summary == null) {
                Text(
                    "Log a few meals this week and your summary will show up here.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    "You averaged ${"%,d".format(summary.avgKcal)} kcal a day",
                    style = MaterialTheme.typography.titleLarge
                )

                val change = summary.changePercent
                if (change == null) {
                    Text(
                        "Nothing from last week to compare with yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                } else {
                    Surface(
                        color = colors.secondary,
                        contentColor = colors.onSecondary,
                        shape = CircleShape
                    ) {
                        Text(
                            when {
                                abs(change) < 3 -> "About the same as last week"
                                change > 0 -> "+$change% vs last week"
                                else -> "$change% vs last week"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Text(
                    "Logged ${summary.daysLogged} of 7 days · Protein ${summary.avgProtein} g a day",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}
package com.aifoodtracker.android.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.data.GoalStore
import com.aifoodtracker.android.data.Meal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

private enum class Metric(val label: String, val unit: String, val value: (Meal) -> Double) {
    CALORIES("Calories", "kcal", { it.calories.toDouble() }),
    PROTEIN("Protein", "g", { it.protein.toDouble() }),
    CARBS("Carbs", "g", { it.carbs.toDouble() }),
    FAT("Fat", "g", { it.fat.toDouble() })
}

private fun dateOf(iso: String): LocalDate? = try {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDate()
} catch (e: Exception) { null }

@Composable
fun TrendsScreen(vm: TrendsViewModel = viewModel()) {
    // Reload every time this tab is opened
    LaunchedEffect(Unit) { vm.load() }
    GoalStore.init(LocalContext.current)

    var days by remember { mutableIntStateOf(7) }
    var metric by remember { mutableStateOf(Metric.CALORIES) }

    val today = LocalDate.now()
    val dates = (days - 1 downTo 0).map { today.minusDays(it.toLong()) }
    val byDate = vm.meals.groupBy { dateOf(it.loggedAt) }
    val totals = dates.map { d -> (byDate[d] ?: emptyList()).sumOf { metric.value(it) } }
    val loggedDays = totals.filter { it > 0 }
    val average = if (loggedDays.isEmpty()) 0.0 else loggedDays.average()
    val best = totals.maxOrNull() ?: 0.0
    val total = totals.sum()

    val labels = dates.map { d ->
        if (days == 7) d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        else d.dayOfMonth.toString()
    }

    // The user's goal for the chosen metric, or null if they haven't set one
    val goal: Double? = when (metric) {
        Metric.CALORIES -> GoalStore.calorieGoal.toDouble()
        Metric.PROTEIN -> GoalStore.protein?.toDouble()
        Metric.CARBS -> GoalStore.carbs?.toDouble()
        Metric.FAT -> GoalStore.fat?.toDouble()
    }

    val colors = MaterialTheme.colorScheme
    val ink = colors.onPrimary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Trends", style = MaterialTheme.typography.displaySmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillChip(selected = days == 7, label = "7 days") { days = 7 }
            PillChip(selected = days == 30, label = "30 days") { days = 30 }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Metric.entries.forEach { m ->
                PillChip(selected = metric == m, label = m.label) { metric = m }
            }
        }

        vm.error?.let { Text(it, color = colors.error) }

        // Yellow hero card holding the chart
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Daily average · ${metric.label}", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("%.0f".format(average), style = MaterialTheme.typography.displayMedium)
                    Text(
                        " ${metric.unit}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))

                if (days == 7) {
                    BarChart(values = totals, labels = labels, labelEvery = 1, goal = goal, ink = ink)
                } else {
                    LineChart(values = totals, labels = labels, labelEvery = 5, goal = goal, ink = ink)
                }

                if (goal != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Dashed line: daily goal of ${goal.toInt()} ${metric.unit}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (loggedDays.isEmpty() && !vm.loading) {
            Text(
                "No meals logged in this period yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile("Best day", "%.0f".format(best), metric.unit, Modifier.weight(1f))
            StatTile("Total", "%.0f".format(total), metric.unit, Modifier.weight(1f))
            StatTile("Logged", "${loggedDays.size}", "of $days days", Modifier.weight(1f))
            WeeklySummaryCard(remember(vm.meals) { computeWeeklySummary(vm.meals) })
        }
    }
}

@Composable
private fun PillChip(selected: Boolean, label: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.secondary,
            selectedLabelColor = colors.onSecondary
        )
    )
}

@Composable
private fun StatTile(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurface
        ),
        modifier = modifier
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(unit, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChartLabels(labels: List<String>, labelEvery: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        labels.indices.forEach { i ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = if ((labels.lastIndex - i) % labelEvery == 0) labels[i] else " ",
                    style = MaterialTheme.typography.labelSmall,
                    softWrap = false,
                    modifier = Modifier.wrapContentWidth(unbounded = true)
                )
            }
        }
    }
}

private fun DrawScope.drawGoalLine(y: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(0f, y),
        end = Offset(size.width, y),
        strokeWidth = 2.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
    )
}

@Composable
private fun BarChart(
    values: List<Double>,
    labels: List<String>,
    labelEvery: Int,
    goal: Double?,
    ink: Color
) {
    // 0 -> 1: how far the bars have grown
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700))
    }

    val maxValue = maxOf(values.maxOrNull() ?: 0.0, goal ?: 0.0, 1.0) * 1.1

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val w = size.width
            val h = size.height
            val cell = w / values.size
            val barW = cell * 0.55f
            val maxRadius = minOf(barW / 2f, 10.dp.toPx())

            values.forEachIndexed { i, v ->
                val x = i * cell + (cell - barW) / 2f
                // Faint full-height track behind each bar
                drawRoundRect(
                    color = ink.copy(alpha = 0.10f),
                    topLeft = Offset(x, 0f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(maxRadius)
                )
                val barH = (v / maxValue).toFloat() * h * progress.value
                if (barH > 0f) {
                    drawRoundRect(
                        color = if (i == values.lastIndex) ink else ink.copy(alpha = 0.45f),
                        topLeft = Offset(x, h - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(minOf(maxRadius, barH / 2f))
                    )
                }
            }

            if (goal != null) {
                drawGoalLine(h - (goal / maxValue).toFloat() * h, ink.copy(alpha = 0.6f))
            }
        }
        ChartLabels(labels, labelEvery)
    }
}

@Composable
private fun LineChart(
    values: List<Double>,
    labels: List<String>,
    labelEvery: Int,
    goal: Double?,
    ink: Color
) {
    // 0 -> 1: how much of the line has been drawn so far
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900))
    }

    val maxValue = maxOf(values.maxOrNull() ?: 0.0, goal ?: 0.0, 1.0) * 1.1

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val w = size.width
            val h = size.height
            val n = values.size
            val cell = w / n
            // Each point sits in the middle of its cell, so it lines up with the labels below
            fun px(i: Int) = (i + 0.5f) * cell
            fun py(v: Double) = h - (v / maxValue).toFloat() * h

            if (goal != null) {
                drawGoalLine(py(goal), ink.copy(alpha = 0.6f))
            }

            // Smooth curve through all the points
            val line = Path()
            values.forEachIndexed { i, v ->
                if (i == 0) {
                    line.moveTo(px(i), py(v))
                } else {
                    val midX = (px(i - 1) + px(i)) / 2f
                    line.cubicTo(midX, py(values[i - 1]), midX, py(v), px(i), py(v))
                }
            }

            // Same curve closed along the bottom, for the soft fill
            val area = Path().apply {
                addPath(line)
                lineTo(px(n - 1), h)
                lineTo(px(0), h)
                close()
            }

            // Reveal the chart from left to right as the animation runs
            clipRect(right = w * progress.value) {
                drawPath(
                    path = area,
                    brush = Brush.verticalGradient(
                        colors = listOf(ink.copy(alpha = 0.25f), Color.Transparent),
                        startY = 0f,
                        endY = h
                    )
                )
                drawPath(
                    path = line,
                    color = ink,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Dot on today's value once the line has finished drawing
            if (progress.value >= 1f) {
                drawCircle(
                    color = ink,
                    radius = 5.dp.toPx(),
                    center = Offset(px(n - 1), py(values.last()))
                )
            }
        }
        ChartLabels(labels, labelEvery)
    }
}
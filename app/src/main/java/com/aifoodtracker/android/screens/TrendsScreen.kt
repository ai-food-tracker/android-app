package com.aifoodtracker.android.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.data.Meal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Trends", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = days == 7, onClick = { days = 7 }, label = { Text("7 days") })
            FilterChip(selected = days == 30, onClick = { days = 30 }, label = { Text("30 days") })
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Metric.entries.forEach { m ->
                FilterChip(selected = metric == m, onClick = { metric = m }, label = { Text(m.label) })
            }
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (days == 7) {
            BarChart(values = totals, labels = labels, labelEvery = 1)
        } else {
            LineChart(
                values = totals,
                labels = labels,
                labelEvery = 5,
                goal = if (metric == Metric.CALORIES) 2000.0 else null
            )
        }

        if (loggedDays.isEmpty() && !vm.loading) {
            Text("No meals logged in this period yet.")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Stat("Daily avg", "%.0f %s".format(average, metric.unit))
            Stat("Best day", "%.0f %s".format(best, metric.unit))
            Stat("Total", "%.0f %s".format(total, metric.unit))
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun BarChart(values: List<Double>, labels: List<String>, labelEvery: Int) {
    val maxValue = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    val barColor = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(if (values.size > 10) 3.dp else 8.dp)
    ) {
        values.forEachIndexed { i, v ->
            val fraction by animateFloatAsState(
                targetValue = (v / maxValue).toFloat().coerceIn(0f, 1f),
                animationSpec = tween(700),
                label = "bar$i"
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .background(
                                color = if (i == values.lastIndex) barColor
                                else barColor.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                            )
                    )
                }
                Text(
                    text = if ((values.lastIndex - i) % labelEvery == 0) labels[i] else " ",
                    style = MaterialTheme.typography.labelSmall,
                    softWrap = false,
                    modifier = Modifier.wrapContentWidth(unbounded = true)
                )
            }
        }
    }
}

@Composable
private fun LineChart(
    values: List<Double>,
    labels: List<String>,
    labelEvery: Int,
    goal: Double?
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val goalColor = MaterialTheme.colorScheme.outline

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

            // Dashed goal line
            if (goal != null) {
                drawLine(
                    color = goalColor,
                    start = Offset(0f, py(goal)),
                    end = Offset(w, py(goal)),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                )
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
                        colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent),
                        startY = 0f,
                        endY = h
                    )
                )
                drawPath(
                    path = line,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Dot on today's value once the line has finished drawing
            if (progress.value >= 1f) {
                drawCircle(
                    color = lineColor,
                    radius = 5.dp.toPx(),
                    center = Offset(px(n - 1), py(values.last()))
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            values.indices.forEach { i ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = if ((values.lastIndex - i) % labelEvery == 0) labels[i] else " ",
                        style = MaterialTheme.typography.labelSmall,
                        softWrap = false,
                        modifier = Modifier.wrapContentWidth(unbounded = true)
                    )
                }
            }
        }

        if (goal != null) {
            Text(
                "Dashed line: daily goal of ${goal.toInt()} kcal",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
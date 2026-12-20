package com.aifoodtracker.android.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.aifoodtracker.android.data.Meal
import com.aifoodtracker.android.ui.theme.NonVegRed
import com.aifoodtracker.android.ui.theme.VegGreen
import kotlin.math.roundToInt

private data class MacroPart(val label: String, val share: Double, val color: Color)

/** Today's balance: macro split as a donut, plus a veg vs non-veg bar. */
@Composable
fun BalanceCard(meals: List<Meal>) {
    val colors = MaterialTheme.colorScheme

    // Share of calories: protein and carbs have 4 kcal per gram, fat has 9
    val proteinKcal = meals.sumOf { it.protein } * 4
    val carbsKcal = meals.sumOf { it.carbs } * 4
    val fatKcal = meals.sumOf { it.fat } * 9
    val macroTotal = proteinKcal + carbsKcal + fatKcal
    if (macroTotal <= 0) return

    val parts = listOf(
        MacroPart("Protein", proteinKcal / macroTotal, colors.tertiary),
        MacroPart("Carbs", carbsKcal / macroTotal, colors.primary),
        MacroPart("Fat", fatKcal / macroTotal, colors.onSurface)
    )
    val top = parts.maxByOrNull { it.share }!!

    // Grows the donut in whenever the numbers change
    val progress = remember { Animatable(0f) }
    val shares = parts.map { it.share }
    LaunchedEffect(shares) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800))
    }

    val vegKcal = meals.filter { it.vegetarian }.sumOf { it.calories }
    val nonVegKcal = meals.filter { !it.vegetarian }.sumOf { it.calories }
    val vegTotal = vegKcal + nonVegKcal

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Today's balance", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(140.dp)) {
                        val stroke = 22.dp.toPx()
                        val inset = stroke / 2
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val gap = 3f // degrees of space between segments
                        var start = -90f
                        parts.forEach { p ->
                            val sweep = 360f * p.share.toFloat() * progress.value
                            val drawn = sweep - gap
                            if (drawn > 0f) {
                                drawArc(
                                    color = p.color,
                                    startAngle = start + gap / 2f,
                                    sweepAngle = drawn,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke)
                                )
                            }
                            start += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${(top.share * 100).roundToInt()}%", style = MaterialTheme.typography.titleLarge)
                        Text(
                            top.label.lowercase(),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    parts.forEach { p ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(p.color)
                            )
                            Text(p.label, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${(p.share * 100).roundToInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "Share of calories",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            if (vegTotal > 0) {
                Text("Veg vs non-veg", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                ) {
                    if (vegKcal > 0) {
                        Box(
                            Modifier
                                .weight(vegKcal.toFloat())
                                .fillMaxHeight()
                                .background(VegGreen)
                        )
                    }
                    if (nonVegKcal > 0) {
                        Box(
                            Modifier
                                .weight(nonVegKcal.toFloat())
                                .fillMaxHeight()
                                .background(NonVegRed)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Veg ${(vegKcal * 100f / vegTotal).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        "Non-veg ${(nonVegKcal * 100f / vegTotal).roundToInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}
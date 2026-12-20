package com.aifoodtracker.android.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.aifoodtracker.android.data.GoalStore
import com.aifoodtracker.android.data.Meal

/** The big "Scan your plate" card: scan corners and a shutter ring that pulse gently. */
@Composable
fun ScanHero(onClick: () -> Unit, enabled: Boolean) {
    val colors = MaterialTheme.colorScheme
    val ink = colors.onPrimary

    val transition = rememberInfiniteTransition(label = "scanPulse")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Card(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            // Four scan corners
            Canvas(Modifier.fillMaxSize()) {
                val inset = 20.dp.toPx()
                val leg = 32.dp.toPx()
                val width = 4.dp.toPx()
                val tint = ink.copy(alpha = 0.55f + 0.45f * pulse)

                fun corner(x: Float, y: Float, dx: Float, dy: Float) {
                    drawLine(tint, Offset(x, y), Offset(x + dx * leg, y), width, StrokeCap.Round)
                    drawLine(tint, Offset(x, y), Offset(x, y + dy * leg), width, StrokeCap.Round)
                }
                val cornerInset = inset + 20.dp.toPx()

                corner(cornerInset, cornerInset, 0.5f, 0.5f)
                corner(size.width - cornerInset, cornerInset, -0.5f, 0.5f)
                corner(cornerInset, size.height - cornerInset, 0.5f, -0.5f)
                corner(size.width - cornerInset, size.height - cornerInset, -0.5f, -0.5f)
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Shutter button: a ring with a disc that breathes
                Canvas(Modifier.size(72.dp)) {
                    val r = size.minDimension / 2f
                    drawCircle(ink, radius = r - 2.dp.toPx(), style = Stroke(width = 4.dp.toPx()))
                    drawCircle(ink, radius = (r - 12.dp.toPx()) * (0.85f + 0.15f * pulse))
                }
                Text("Scan your plate", style = MaterialTheme.typography.titleLarge)
                Text("Take a photo and we'll find the dish", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Small pill with the flame and the number of days in a row. */
@Composable
fun StreakChip(days: Int) {
    val colors = MaterialTheme.colorScheme
    Surface(color = colors.primary, contentColor = colors.onPrimary, shape = CircleShape) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FlameIcon(color = colors.onPrimary, cutColor = colors.primary, modifier = Modifier.size(20.dp))
            Text("$days", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** Calories and macros so far today. Tap to open the Today tab. */
@Composable
fun TodayGlanceCard(meals: List<Meal>, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    val goal = GoalStore.calorieGoal
    val kcal = meals.sumOf { it.calories }
    val protein = meals.sumOf { it.protein }
    val carbs = meals.sumOf { it.carbs }
    val fat = meals.sumOf { it.fat }

    val progress by animateFloatAsState(
        targetValue = (kcal.toFloat() / goal).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "glanceProgress"
    )

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today so far", style = MaterialTheme.typography.titleMedium)
                Text("See details", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text("%,d".format(kcal), style = MaterialTheme.typography.displaySmall)
                Text(
                    " of ${"%,d".format(goal)} kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(colors.onSurface.copy(alpha = 0.12f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(colors.primary)
                )
            }

            Text(
                if (kcal >= goal) "Goal reached" else "${"%,d".format(goal - kcal)} kcal left",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniMacro("Protein", protein, Modifier.weight(1f))
                MiniMacro("Carbs", carbs, Modifier.weight(1f))
                MiniMacro("Fat", fat, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniMacro(label: String, grams: Double, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text("%.0f g".format(grams), style = MaterialTheme.typography.titleSmall)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
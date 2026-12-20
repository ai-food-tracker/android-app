package com.aifoodtracker.android.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.data.FavouriteStore
import com.aifoodtracker.android.data.GoalStore
import com.aifoodtracker.android.data.MealType
import com.aifoodtracker.android.ui.theme.NonVegRed
import com.aifoodtracker.android.ui.theme.VegGreen
import java.time.LocalTime
import kotlin.math.roundToInt

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Hello"
}

@Composable
fun HomeScreen(
    onOpenCamera: () -> Unit,
    onOpenToday: () -> Unit = {},
    vm: ScanViewModel = viewModel(),
    quick: QuickLogViewModel = viewModel()
) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) vm.scan(uri) }

    val result = vm.result
    // These reset every time a new scan result arrives
    var selectedKey by remember(result) { mutableStateOf(result?.suggestions?.firstOrNull()?.dishKey) }
    var portion by remember(result) { mutableStateOf(1.0) }
    var mealType by remember(result) { mutableStateOf(MealType.now()) }

    val context = LocalContext.current
    FavouriteStore.init(context)
    GoalStore.init(context)
    // Reload the meals when the screen opens and after every logged meal
    LaunchedEffect(vm.message, vm.loading) { quick.load() }

    val colors = MaterialTheme.colorScheme
    val streak = remember(quick.meals) { computeStreak(quick.meals) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting and streak
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(Modifier.weight(1f)) {
                Text(greeting(), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Text("What are you eating?", style = MaterialTheme.typography.displaySmall)
            }
            if (streak.current > 0) {
                Spacer(Modifier.width(12.dp))
                StreakChip(streak.current)
            }
        }

        // Take a photo: the main action
        ScanHero(onClick = onOpenCamera, enabled = !vm.loading)

        // Choose a photo: smaller card
        Card(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            enabled = !vm.loading,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceVariant,
                contentColor = colors.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Choose a photo", style = MaterialTheme.typography.titleLarge)
                Text("Pick a picture of your meal from your gallery", style = MaterialTheme.typography.bodyMedium)
            }
        }

        if (vm.loading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = colors.secondary, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text("Recognising your meal...", style = MaterialTheme.typography.bodyMedium)
            }
        }

        vm.error?.let { Text(it, color = colors.error) }

        // Today so far and Quick log: hidden while scan results are showing
        if (result == null) {
            TodayGlanceCard(meals = quick.todayMeals, onClick = onOpenToday)

            if (quick.items.isNotEmpty()) {
                Text("Quick log", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quick.items, key = { it.dishKey }) { q ->
                        QuickLogCard(
                            item = q,
                            enabled = !vm.loading,
                            onLog = { vm.logMeal(q.dishKey, q.portion) }
                        )
                    }
                }
            }
        }

        if (result != null) {
            Text(
                if (result.confident) "Is it one of these?" else "Not sure. Pick the closest one, if any.",
                style = MaterialTheme.typography.titleMedium
            )

            result.suggestions.forEach { s ->
                val selected = s.dishKey == selectedKey
                Card(
                    onClick = { selectedKey = s.dishKey },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) colors.primary else colors.surfaceVariant,
                        contentColor = if (selected) colors.onPrimary else colors.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.displayName, style = MaterialTheme.typography.titleLarge)
                            Text("${(s.confidence * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (s.vegetarian) VegGreen else NonVegRed)
                            )
                            Text(
                                "${s.serving} · " + if (s.vegetarian) "Veg" else "Non-veg",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${(s.calories * portion).roundToInt()}", style = MaterialTheme.typography.displaySmall)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "kcal",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "P ${"%.1f".format(s.protein * portion)} g · " +
                                    "C ${"%.1f".format(s.carbs * portion)} g · " +
                                    "F ${"%.1f".format(s.fat * portion)} g",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Text("Portion", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.5, 1.0, 1.5, 2.0).forEach { p ->
                    OptionChip(
                        selected = portion == p,
                        label = if (p % 1.0 == 0.0) "${p.toInt()}x" else "${p}x"
                    ) { portion = p }
                }
            }

            Text("Log as", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { t ->
                    OptionChip(selected = mealType == t, label = t.label) { mealType = t }
                }
            }

            Button(
                onClick = { selectedKey?.let { vm.logMeal(it, portion, mealType) } },
                enabled = selectedKey != null && !vm.loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.secondary,
                    contentColor = colors.onSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) { Text("Log this meal", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun OptionChip(selected: Boolean, label: String, onClick: () -> Unit) {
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
private fun QuickLogCard(item: QuickItem, enabled: Boolean, onLog: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val favourite = item.dishKey in FavouriteStore.keys

    Card(
        onClick = onLog,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurface
        ),
        modifier = Modifier.width(170.dp)
    ) {
        Column(Modifier.padding(start = 16.dp, top = 4.dp, end = 4.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (item.portion % 1.0 == 0.0) "${item.portion.toInt()}x" else "${item.portion}x",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                IconButton(onClick = { FavouriteStore.toggle(item.dishKey) }) {
                    Icon(
                        imageVector = if (favourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (favourite) "Remove from favourites" else "Add to favourites",
                        tint = if (favourite) colors.tertiary else colors.onSurfaceVariant
                    )
                }
            }
            Text(
                item.displayName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${item.calories} kcal",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
package com.aifoodtracker.android.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.data.TokenStore
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(vm: HistoryViewModel = viewModel()) {
    // Reload every time this tab is opened
    LaunchedEffect(Unit) { vm.load() }

    val goal = 2000.0 // placeholder daily goal, we can make this user-specific later
    val totalKcal = vm.meals.sumOf { it.calories.toDouble() }
    val protein = vm.meals.sumOf { it.protein.toDouble() }
    val carbs = vm.meals.sumOf { it.carbs.toDouble() }
    val fat = vm.meals.sumOf { it.fat.toDouble() }

    val progress by animateFloatAsState(
        targetValue = (totalKcal / goal).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "kcalProgress"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today", style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = { TokenStore.token = null }) { Text("Log out") }
            }
        }

        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(170.dp),
                        strokeWidth = 12.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${totalKcal.roundToInt()}", style = MaterialTheme.typography.headlineLarge)
                        Text("of ${goal.toInt()} kcal", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text("Protein ${"%.0f".format(protein)} g")
                Text("Carbs ${"%.0f".format(carbs)} g")
                Text("Fat ${"%.0f".format(fat)} g")
            }
        }

        vm.error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }

        if (vm.meals.isEmpty() && !vm.loading && vm.error == null) {
            item { Text("No meals logged today yet.") }
        }

        items(vm.meals) { m ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(m.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${m.portion}x · ${timeOf(m.loggedAt)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text("${m.calories.toDouble().roundToInt()} kcal")
                }
            }
        }
    }
}
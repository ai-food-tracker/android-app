package com.aifoodtracker.android.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

@Composable
fun HomeScreen(onOpenCamera: () -> Unit, vm: ScanViewModel = viewModel()) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) vm.scan(uri) }

    val result = vm.result
    // These reset every time a new scan result arrives
    var selectedKey by remember(result) { mutableStateOf(result?.suggestions?.firstOrNull()?.dishKey) }
    var portion by remember(result) { mutableStateOf(1.0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PlateSense", style = MaterialTheme.typography.headlineMedium)

        Button(
            onClick = onOpenCamera,
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Take a photo") }

        Button(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            enabled = !vm.loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Choose a photo of your meal") }

        if (vm.loading) CircularProgressIndicator()

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        vm.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        if (result != null) {
            Text(
                if (result.confident) "Is it one of these?" else "Not sure. Pick the closest one, if any.",
                style = MaterialTheme.typography.titleMedium
            )

            result.suggestions.forEach { s ->
                val selected = s.dishKey == selectedKey
                Card(
                    onClick = { selectedKey = s.dishKey },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.displayName, style = MaterialTheme.typography.titleMedium)
                            Text("${(s.confidence * 100).roundToInt()}%")
                        }
                        Text(
                            "${s.serving} · " + if (s.vegetarian) "Veg" else "Non-veg",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${(s.calories * portion).roundToInt()} kcal · " +
                                    "P ${"%.1f".format(s.protein * portion)} g · " +
                                    "C ${"%.1f".format(s.carbs * portion)} g · " +
                                    "F ${"%.1f".format(s.fat * portion)} g"
                        )
                    }
                }
            }

            Text("Portion", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.5, 1.0, 1.5, 2.0).forEach { p ->
                    FilterChip(
                        selected = portion == p,
                        onClick = { portion = p },
                        label = { Text(if (p % 1.0 == 0.0) "${p.toInt()}x" else "${p}x") }
                    )
                }
            }

            Button(
                onClick = { selectedKey?.let { vm.logMeal(it, portion) } },
                enabled = selectedKey != null && !vm.loading,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Log this meal") }
        }
    }
}
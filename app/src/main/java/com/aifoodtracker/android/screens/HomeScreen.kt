package com.aifoodtracker.android.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.ui.theme.NonVegRed
import com.aifoodtracker.android.ui.theme.VegGreen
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

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("PlateSense", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
        Text("What are you eating?", style = MaterialTheme.typography.displaySmall)

        // Take a photo: yellow hero card
        Card(
            onClick = onOpenCamera,
            enabled = !vm.loading,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Take a photo", style = MaterialTheme.typography.titleLarge)
                Text("Point your camera at the meal", style = MaterialTheme.typography.bodyMedium)
            }
        }

        // Choose a photo: grey card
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
        vm.message?.let {
            Surface(color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, shape = MaterialTheme.shapes.medium) {
                Text(it, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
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
                    FilterChip(
                        selected = portion == p,
                        onClick = { portion = p },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.secondary,
                            selectedLabelColor = colors.onSecondary
                        ),
                        label = { Text(if (p % 1.0 == 0.0) "${p.toInt()}x" else "${p}x") }
                    )
                }
            }

            Button(
                onClick = { selectedKey?.let { vm.logMeal(it, portion) } },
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
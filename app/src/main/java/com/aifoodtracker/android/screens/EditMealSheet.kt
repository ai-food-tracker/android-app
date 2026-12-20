package com.aifoodtracker.android.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aifoodtracker.android.data.Meal
import com.aifoodtracker.android.data.MealType
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditMealSheet(
    meal: Meal,
    onDismiss: () -> Unit,
    onSave: (portion: Double, type: MealType) -> Unit
) {
    var portion by remember { mutableStateOf(meal.portion) }
    var type by remember { mutableStateOf(MealType.parse(meal.mealType)) }

    val colors = MaterialTheme.colorScheme
    // The usual portions, plus this meal's own portion if it is something else
    val portions = (listOf(0.5, 1.0, 1.5, 2.0) + meal.portion).distinct().sorted()
    // Rough preview; the server calculates the exact numbers when you save
    val kcal = if (meal.portion > 0) (meal.calories / meal.portion * portion).roundToInt() else meal.calories

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(meal.displayName, style = MaterialTheme.typography.titleLarge)

            Row(verticalAlignment = Alignment.Bottom) {
                Text("≈ $kcal", style = MaterialTheme.typography.displaySmall)
                Text(
                    " kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Text("Portion", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                portions.forEach { p ->
                    SheetChip(
                        selected = portion == p,
                        label = if (p % 1.0 == 0.0) "${p.toInt()}x" else "${p}x"
                    ) { portion = p }
                }
            }

            Text("Meal", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { t ->
                    SheetChip(selected = type == t, label = t.label) { type = t }
                }
            }

            Button(
                onClick = { onSave(portion, type) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.secondary,
                    contentColor = colors.onSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) { Text("Save changes", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun SheetChip(selected: Boolean, label: String, onClick: () -> Unit) {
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
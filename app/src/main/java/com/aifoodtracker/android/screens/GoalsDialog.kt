package com.aifoodtracker.android.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.aifoodtracker.android.data.GoalStore
import com.aifoodtracker.android.ui.theme.NightDialog
import androidx.compose.ui.Alignment

private fun String.toGoal(): Int? = toIntOrNull()?.takeIf { it > 0 }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsDialog(onDismiss: () -> Unit) {
    var calories by remember { mutableStateOf(GoalStore.calories?.toString() ?: "") }
    var protein by remember { mutableStateOf(GoalStore.protein?.toString() ?: "") }
    var carbs by remember { mutableStateOf(GoalStore.carbs?.toString() ?: "") }
    var fat by remember { mutableStateOf(GoalStore.fat?.toString() ?: "") }

    val colors = MaterialTheme.colorScheme
    val dark = isSystemInDarkTheme()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        cursorColor = colors.onSurface,
        focusedBorderColor = colors.onSurface,
        unfocusedBorderColor = colors.outline,
        focusedLabelColor = colors.onSurface,
        unfocusedLabelColor = colors.onSurfaceVariant
    )

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            // Dark mode: almost black, with a thin outline so it stands out from the screen
            color = if (dark) NightDialog else colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            border = if (dark) BorderStroke(1.dp, colors.outlineVariant) else null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Daily goals", style = MaterialTheme.typography.titleLarge)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "All optional. Leave a box empty to skip it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    GoalField("Calories", calories, "kcal", "${GoalStore.DEFAULT_CALORIES} (default)", fieldColors) { calories = it }
                    GoalField("Protein", protein, "g", null, fieldColors) { protein = it }
                    GoalField("Carbs", carbs, "g", null, fieldColors) { carbs = it }
                    GoalField("Fat", fat, "g", null, fieldColors) { fat = it }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
                    ) { Text("Cancel") }
                    Button(
                        onClick = {
                            GoalStore.save(calories.toGoal(), protein.toGoal(), carbs.toGoal(), fat.toGoal())
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary
                        )
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun GoalField(
    label: String,
    value: String,
    unit: String,
    placeholder: String?,
    fieldColors: TextFieldColors,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit).take(5)) },
        label = { Text(label) },
        suffix = { Text(unit) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = fieldColors,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}
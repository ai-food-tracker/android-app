package com.aifoodtracker.android.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.data.GoalStore
import com.aifoodtracker.android.data.Meal
import com.aifoodtracker.android.data.MealType
import com.aifoodtracker.android.data.TokenStore
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(vm: HistoryViewModel = viewModel()) {
    // Reload every time this tab is opened
    LaunchedEffect(Unit) { vm.load() }

    GoalStore.init(LocalContext.current)
    var showGoals by remember { mutableStateOf(false) }
    if (showGoals) GoalsDialog(onDismiss = { showGoals = false })

    var editing by remember { mutableStateOf<Meal?>(null) }
    editing?.let { meal ->
        EditMealSheet(
            meal = meal,
            onDismiss = { editing = null },
            onSave = { portion, type ->
                vm.updateMeal(meal.id, portion, type)
                editing = null
            }
        )
    }

    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dark = isSystemInDarkTheme()

    // Today's meals, without the ones just swiped away
    val meals = vm.visibleMeals
    // Streak and badges are worked out from every meal, not only today's
    val allMeals = vm.visibleAll
    val streak = remember(allMeals) { computeStreak(allMeals) }
    val badges = remember(allMeals, GoalStore.calorieGoal) {
        computeBadges(allMeals, streak, GoalStore.calorieGoal)
    }
    var showBadges by remember { mutableStateOf(false) }
    if (showBadges) {
        BadgesSheet(badges = badges, bestStreak = streak.longest, onDismiss = { showBadges = false })
    }

    val goal = GoalStore.calorieGoal.toDouble()
    val totalKcal = meals.sumOf { it.calories.toDouble() }
    val protein = meals.sumOf { it.protein.toDouble() }
    val carbs = meals.sumOf { it.carbs.toDouble() }
    val fat = meals.sumOf { it.fat.toDouble() }

    val progress by animateFloatAsState(
        targetValue = (totalKcal / goal).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "kcalProgress"
    )

    val colors = MaterialTheme.colorScheme
    val ringColor = colors.onPrimary
    val trackColor = colors.onPrimary.copy(alpha = 0.15f)

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Today", style = MaterialTheme.typography.displaySmall)
                    Row {
                        TextButton(
                            onClick = { showGoals = true },
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
                        ) { Text("Goals") }
                        TextButton(
                            onClick = { TokenStore.token = null },
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurface)
                        ) { Text("Log out") }
                    }
                }
            }

            // Yellow hero card with the calorie ring
            item {
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(Modifier.size(200.dp)) {
                                val stroke = 16.dp.toPx()
                                val inset = stroke / 2
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                drawArc(
                                    color = trackColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                if (progress > 0f) {
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * progress,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${totalKcal.roundToInt()}", style = MaterialTheme.typography.displayMedium)
                                Text("of ${goal.toInt()} kcal", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            color = colors.onPrimary,
                            contentColor = colors.primary,
                            shape = CircleShape
                        ) {
                            Text(
                                if (totalKcal >= goal) "Goal reached"
                                else "${(goal - totalKcal).roundToInt()} kcal left",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            if (GoalStore.calories == null) {
                item {
                    Text(
                        "Using the default ${GoalStore.DEFAULT_CALORIES} kcal goal. Tap Goals to set your own.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            item {
                StreakCard(
                    streak = streak,
                    unlocked = badges.count { it.unlocked },
                    total = badges.size,
                    onClick = { showBadges = true }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MacroTile("Protein", protein, GoalStore.protein, Modifier.weight(1f))
                    MacroTile("Carbs", carbs, GoalStore.carbs, Modifier.weight(1f))
                    MacroTile("Fat", fat, GoalStore.fat, Modifier.weight(1f))
                }
            }
            if (meals.isNotEmpty()) {
                item { BalanceCard(meals) }
            }
            vm.error?.let { item { Text(it, color = colors.error) } }

            item { Text("Meals", style = MaterialTheme.typography.titleLarge) }

            if (meals.isEmpty() && !vm.loading && vm.error == null) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = colors.surfaceVariant,
                            contentColor = colors.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "No meals logged today yet.",
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            // One group per meal type, in order of the day
            MealType.entries.forEach { type ->
                val group = meals.filter { MealType.parse(it.mealType) == type }
                if (group.isNotEmpty()) {
                    item(key = "header-${type.name}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(type.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${group.sumOf { it.calories }} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                    items(group, key = { it.id }) { m ->
                        SwipeMealRow(
                            meal = m,
                            onClick = { editing = m },
                            onDelete = {
                                vm.deleteWithUndo(m.id)
                                scope.launch {
                                    snackbarHost.currentSnackbarData?.dismiss()
                                    val result = snackbarHost.showSnackbar(
                                        message = "${m.displayName} removed",
                                        actionLabel = "Undo",
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) vm.undoDelete(m.id)
                                }
                            }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colors.secondary,
                contentColor = colors.onSecondary,
                actionColor = if (dark) colors.onSecondary else colors.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeMealRow(meal: Meal, onClick: () -> Unit, onDelete: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val swiping = state.dismissDirection == SwipeToDismissBoxValue.EndToStart
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.large)
                    .background(if (swiping) colors.error else Color.Transparent)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (swiping) {
                    Text("Delete", color = colors.onError, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) {
        Card(
            onClick = onClick,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = colors.surfaceVariant,
                contentColor = colors.onSurface
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(meal.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${meal.portion}x · ${timeOf(meal.loggedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${meal.calories}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        " kcal",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroTile(label: String, amount: Double, goal: Int?, modifier: Modifier = Modifier) {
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
            Text("%.0f g".format(amount), style = MaterialTheme.typography.titleLarge)
            if (goal != null) {
                Text("of $goal g", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.onSurface.copy(alpha = 0.12f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth((amount / goal).toFloat().coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(colors.tertiary)
                    )
                }
            }
        }
    }
}
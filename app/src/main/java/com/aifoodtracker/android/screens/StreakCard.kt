package com.aifoodtracker.android.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun StreakCard(streak: StreakInfo, unlocked: Int, total: Int, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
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
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
                contentAlignment = Alignment.Center
            ) {
                FlameIcon(
                    color = colors.onPrimary,
                    cutColor = colors.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    when (streak.current) {
                        0 -> "No streak yet"
                        1 -> "1 day streak"
                        else -> "${streak.current} day streak"
                    },
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    when {
                        streak.loggedToday -> "Logged today. Keep it going!"
                        streak.current > 0 -> "Log a meal today to keep your streak"
                        else -> "Log a meal today to start one"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$unlocked/$total", style = MaterialTheme.typography.titleMedium)
                Text("badges", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesSheet(badges: List<Badge>, bestStreak: Int, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Badges", style = MaterialTheme.typography.titleLarge)
            Text(
                "Best streak: $bestStreak ${if (bestStreak == 1) "day" else "days"}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            badges.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { BadgeCard(it, Modifier.weight(1f)) }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(badge: Badge, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurface
        ),
        modifier = modifier.heightIn(min = 150.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .alpha(if (badge.unlocked) 1f else 0.55f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (badge.unlocked) colors.primary else colors.onSurface.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                if (!badge.unlocked) {
                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = colors.onSurfaceVariant)
                } else {
                    when (val icon = badge.icon) {
                        is BadgeIcon.Vector -> Icon(icon.image, contentDescription = null, tint = colors.onPrimary)
                        is BadgeIcon.Count -> Text(
                            icon.text,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onPrimary
                        )
                        BadgeIcon.Target -> TargetIcon(colors.onPrimary, Modifier.size(26.dp))
                    }
                }
            }
            Text(badge.title, style = MaterialTheme.typography.titleSmall)
            Text(
                badge.hint,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
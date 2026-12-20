package com.aifoodtracker.android.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aifoodtracker.android.ui.theme.Ink
import com.aifoodtracker.android.ui.theme.PureBlack
import com.aifoodtracker.android.ui.theme.Yellow
import kotlinx.coroutines.delay

private data class TabItem(val icon: ImageVector, val label: String)

private val tabs = listOf(
    TabItem(Icons.Default.Add, "Scan"),
    TabItem(Icons.Default.Home, "Today"),
    TabItem(Icons.Default.DateRange, "Trends"),
)

@Composable
fun MainTabs() {
    var tab by remember { mutableIntStateOf(0) }
    var showCamera by remember { mutableStateOf(false) }
    val scanVm: ScanViewModel = viewModel()

    // "Logged ..." popup: show each new message once, then clear it
    var toastId by remember { mutableIntStateOf(0) }
    var toastText by remember { mutableStateOf("") }
    var toastVisible by remember { mutableStateOf(false) }

    LaunchedEffect(scanVm.message) {
        scanVm.message?.let {
            toastText = it
            toastId++
            scanVm.clearMessage()
        }
    }
    LaunchedEffect(toastId) {
        if (toastId > 0) {
            toastVisible = true
            delay(1500)
            toastVisible = false
        }
    }

    if (showCamera) {
        CameraScreen(
            onPhoto = { uri ->
                scanVm.scan(uri)
                showCamera = false
            },
            onClose = { showCamera = false }
        )
    } else {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = { BottomBar(selected = tab, onSelect = { tab = it }) }
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (tab) {
                        0 -> HomeScreen(
                            onOpenCamera = { showCamera = true },
                            onOpenToday = { tab = 1 },
                            vm = scanVm
                        )
                        1 -> HistoryScreen()
                        else -> TrendsScreen()
                    }
                }
            }

            LogToast(
                text = toastText,
                visible = toastVisible,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    val dark = isSystemInDarkTheme()
    // Light: black bar, yellow circle. Dark: white bar, black circle with yellow icon.
    val circleColor = if (dark) PureBlack else Yellow
    val circleIconColor = if (dark) Yellow else Ink
    val idleIconColor = MaterialTheme.colorScheme.onSecondary

    Surface(
        color = MaterialTheme.colorScheme.secondary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, item ->
                val isSelected = index == selected
                val bg by animateColorAsState(
                    if (isSelected) circleColor else Color.Transparent,
                    label = "tabCircle"
                )
                val tint by animateColorAsState(
                    if (isSelected) circleIconColor else idleIconColor,
                    label = "tabIcon"
                )
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(item.icon, contentDescription = item.label, tint = tint)
                }
            }
        }
    }
}
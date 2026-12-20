package com.aifoodtracker.android.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.filled.DateRange

@Composable
fun MainTabs() {
    var tab by remember { mutableIntStateOf(0) }
    var showCamera by remember { mutableStateOf(false) }
    val scanVm: ScanViewModel = viewModel()

    if (showCamera) {
        CameraScreen(
            onPhoto = { uri ->
                scanVm.scan(uri)
                showCamera = false
            },
            onClose = { showCamera = false }
        )
    } else {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = { Icon(Icons.Default.Add, contentDescription = "Scan") },
                        label = { Text("Scan") }
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Today") },
                        label = { Text("Today") }
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Trends") },
                        label = { Text("Trends") }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (tab) {
                    0 -> HomeScreen(onOpenCamera = { showCamera = true }, vm = scanVm)
                    1 -> HistoryScreen()
                    else -> TrendsScreen()
                }
            }
        }
    }
}
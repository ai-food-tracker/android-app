package com.aifoodtracker.android.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.aifoodtracker.android.data.TokenStore


    @Composable
    fun AppRoot() {
        if (TokenStore.token == null) {
            LoginScreen(onLoggedIn = { })   // keep whatever arguments yours already has
        } else {
            MainTabs()
        }
    }



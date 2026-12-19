package com.aifoodtracker.android.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifoodtracker.android.data.ApiClient
import com.aifoodtracker.android.data.AuthRequest
import com.aifoodtracker.android.data.AuthResponse
import com.aifoodtracker.android.data.TokenStore
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class AuthViewModel : ViewModel() {

    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) =
        submit(onSuccess) { ApiClient.api.login(AuthRequest(email.trim(), password)) }

    fun register(email: String, password: String, onSuccess: () -> Unit) =
        submit(onSuccess) { ApiClient.api.register(AuthRequest(email.trim(), password)) }

    private fun submit(onSuccess: () -> Unit, call: suspend () -> AuthResponse) {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                TokenStore.token = call().token
                onSuccess()
            } catch (e: HttpException) {
                error = when (e.code()) {
                    401 -> "Invalid email or password"
                    409 -> "That email is already registered"
                    400 -> "Enter an email and a password of at least 6 characters"
                    else -> "Server error (${e.code()})"
                }
            } catch (e: IOException) {
            android.util.Log.e("Auth", "Network error", e)
            error = "Can't reach the server. Is the backend running?"
        } finally {
                loading = false
            }
        }
    }
}
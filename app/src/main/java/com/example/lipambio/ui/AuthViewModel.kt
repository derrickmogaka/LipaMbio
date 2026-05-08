package com.example.lipambio.ui

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lipambio.data.FirebaseRepository
import com.example.lipambio.data.Transaction
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var fullName by mutableStateOf("")
    var userName by mutableStateOf("User")
    var balance by mutableStateOf(0.0)
    var transactions by mutableStateOf<List<Transaction>>(emptyList())
    
    var isLoading by mutableStateOf(false)
    var isResetEmailSent by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun login(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                Log.d("AuthViewModel", "Attempting login for: $email")
                repository.signIn(email, password)
                Log.d("AuthViewModel", "Login successful")
                onSuccess()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Login failed", e)
                errorMessage = e.message ?: "An unknown error occurred"
            } finally {
                isLoading = false
            }
        }
    }

    fun signup(onSuccess: () -> Unit) {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Please fill in all fields"
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                Log.d("AuthViewModel", "Attempting signup for: $email")
                repository.signUp(email, password, fullName)
                Log.d("AuthViewModel", "Signup successful")
                onSuccess()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Signup failed", e)
                errorMessage = e.message ?: "An unknown error occurred"
            } finally {
                isLoading = false
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        repository.signOut()
        onSuccess()
    }

    fun resetPassword(email: String, onSuccess: () -> Unit) {
        if (email.isBlank()) {
            errorMessage = "Please enter your email"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                repository.resetPassword(email)
                isResetEmailSent = true
                onSuccess()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to send reset email"
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchUserProfile() {
        viewModelScope.launch {
            try {
                val data = repository.getUserData()
                data?.let {
                    userName = it["name"]?.toString() ?: "User"
                    balance = (it["balance"] as? Number)?.toDouble() ?: 0.0
                }
                // Fetch transactions here if you have a method for it
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Error fetching user profile", e)
            }
        }
    }
}

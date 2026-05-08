package com.example.lipambio.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lipambio.data.FirebaseRepository
import kotlinx.coroutines.launch

class TransactionViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    var recipient by mutableStateOf("")
    var amount by mutableStateOf("")
    var note by mutableStateOf("")
    var isSendMode by mutableStateOf(true)

    var isLoading by mutableStateOf(false)
    var statusMessage by mutableStateOf<String?>(null)

    fun performAction(onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            statusMessage = null
            try {
                if (isSendMode) {
                    repository.sendMoney(recipient, amount.toDoubleOrNull() ?: 0.0, note)
                    statusMessage = "Success: Sent \$${amount} to ${recipient}"
                } else {
                    // Logic for requesting money (simplified)
                    statusMessage = "Success: Requested \$${amount} from ${recipient}"
                }
                onSuccess()
            } catch (e: Exception) {
                statusMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
}

package com.example.lipambio.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getCurrentUser() = auth.currentUser

    suspend fun signIn(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass).await()
    }

    suspend fun signUp(email: String, pass: String, name: String) {
        val result = auth.createUserWithEmailAndPassword(email, pass).await()
        result.user?.let { user ->
            val userData = mapOf(
                "uid" to user.uid,
                "name" to name,
                "email" to email,
                "balance" to 1000.0 // Starting balance for new users
            )
            db.collection("users").document(user.uid).set(userData).await()
        }
    }

    fun signOut() {
        auth.signOut()
    }

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun getUserData(): Map<String, Any>? {
        val uid = auth.currentUser?.uid ?: return null
        return db.collection("users").document(uid).get().await().data
    }

    suspend fun sendMoney(recipientEmail: String, amount: Double, note: String) {
        val currentUser = auth.currentUser ?: throw Exception("Not logged in")
        
        // 1. Find recipient
        val recipientQuery = db.collection("users")
            .whereEqualTo("email", recipientEmail)
            .get()
            .await()
        
        if (recipientQuery.isEmpty) throw Exception("Recipient not found")
        val recipientDoc = recipientQuery.documents.first()
        val recipientUid = recipientDoc.id

        // 2. Perform Transaction (simplified, should use Firestore transactions in production)
        val transaction = mapOf(
            "fromId" to currentUser.uid,
            "toId" to recipientUid,
            "amount" to amount,
            "note" to note,
            "timestamp" to System.currentTimeMillis()
        )
        
        db.collection("transactions").add(transaction).await()
    }
}

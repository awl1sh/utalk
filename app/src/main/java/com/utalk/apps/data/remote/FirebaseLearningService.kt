package com.utalk.apps.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firebase is optional until the owner adds their own google-services.json
 * and enables Email/Password authentication in the Firebase console.
 * No Firebase credentials or service-account secrets belong in source control.
 */
class FirebaseLearningService(context: Context) {
    private val appConfigured = FirebaseApp.getApps(context.applicationContext).isNotEmpty()
    private val auth: FirebaseAuth? = if (appConfigured) FirebaseAuth.getInstance() else null
    private val firestore: FirebaseFirestore? = if (appConfigured) FirebaseFirestore.getInstance() else null

    val isConfigured: Boolean get() = auth != null && firestore != null
    val currentUserId: String? get() = auth?.currentUser?.uid

    suspend fun signIn(email: String, password: String): Result<String> = runCatching {
        val firebaseAuth = auth ?: error("Firebase is not configured for this app yet.")
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await().user?.uid
            ?: error("Authentication did not return a user.")
    }

    suspend fun register(email: String, password: String): Result<String> = runCatching {
        val firebaseAuth = auth ?: error("Firebase is not configured for this app yet.")
        firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await().user?.uid
            ?: error("Registration did not return a user.")
    }

    suspend fun saveLearningProfile(languageCode: String, level: String): Result<Unit> = runCatching {
        val uid = auth?.currentUser?.uid ?: error("Sign in before syncing your profile.")
        val database = firestore ?: error("Firebase is not configured for this app yet.")
        database.collection("users").document(uid).set(
            mapOf(
                "interfaceLanguage" to languageCode,
                "learningLevel" to level,
                "updatedAt" to System.currentTimeMillis()
            )
        ).await()
    }

    fun signOut() {
        auth?.signOut()
    }
}

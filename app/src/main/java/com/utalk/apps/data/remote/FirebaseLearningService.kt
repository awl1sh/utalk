package com.utalk.apps.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.utalk.apps.BuildConfig
import kotlinx.coroutines.tasks.await

/**
 * Firebase client configuration is supplied through local Gradle properties or CI
 * variables. Firebase client identifiers are not server secrets. Never put service
 * account JSON, admin credentials, or private server keys in the Android app.
 */
class FirebaseLearningService(context: Context) {
    private val firebaseApp: FirebaseApp? = run {
        val appContext = context.applicationContext
        FirebaseApp.getApps(appContext).firstOrNull() ?: run {
            val configured = BuildConfig.FIREBASE_API_KEY.isNotBlank() &&
                BuildConfig.FIREBASE_APP_ID.isNotBlank() &&
                BuildConfig.FIREBASE_PROJECT_ID.isNotBlank()
            if (!configured) null else FirebaseApp.initializeApp(
                appContext,
                FirebaseOptions.Builder()
                    .setApiKey(BuildConfig.FIREBASE_API_KEY)
                    .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                    .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                    .setGcmSenderId(BuildConfig.FIREBASE_MESSAGING_SENDER_ID)
                    .build(),
                "utalk"
            )
        }
    }

    private val auth: FirebaseAuth? = firebaseApp?.let { FirebaseAuth.getInstance(it) }
    private val firestore: FirebaseFirestore? = firebaseApp?.let { FirebaseFirestore.getInstance(it) }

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

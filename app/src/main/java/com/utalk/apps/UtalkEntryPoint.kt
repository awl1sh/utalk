package com.utalk.apps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import com.utalk.apps.data.preferences.UserPreferences
import com.utalk.apps.data.remote.FirebaseLearningService
import com.utalk.apps.ui.onboarding.OnboardingFlow
import kotlinx.coroutines.launch

@Composable
fun UtalkEntryPoint() {
    val context = LocalContext.current
    val preferences = remember(context) { UserPreferences(context) }
    val firebase = remember(context) { FirebaseLearningService(context) }
    val settings by preferences.settings.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    if (settings == null) return
    val current = settings!!
    val direction = if (current.languageCode == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        if (!current.onboardingComplete) {
            OnboardingFlow(firebase = firebase) { language, level ->
                scope.launch {
                    preferences.completeOnboarding(language, level)
                    if (firebase.currentUserId != null) {
                        firebase.saveLearningProfile(language, level)
                    }
                }
            }
        } else {
            UtalkApp()
        }
    }
}

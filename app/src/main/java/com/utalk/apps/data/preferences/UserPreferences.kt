package com.utalk.apps.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.utalkDataStore by preferencesDataStore(name = "utalk_preferences")

data class UserSettings(
    val languageCode: String = "en",
    val onboardingComplete: Boolean = false,
    val dailyGoalMinutes: Int = 15,
    val remindersEnabled: Boolean = true,
    val learningLevel: String = "A1"
)

class UserPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val ONBOARDING = booleanPreferencesKey("onboarding_complete")
        val DAILY_GOAL = intPreferencesKey("daily_goal_minutes")
        val REMINDERS = booleanPreferencesKey("reminders_enabled")
        val LEVEL = stringPreferencesKey("learning_level")
    }

    val settings: Flow<UserSettings> = context.utalkDataStore.data.map { values ->
        UserSettings(
            languageCode = values[Keys.LANGUAGE] ?: "en",
            onboardingComplete = values[Keys.ONBOARDING] ?: false,
            dailyGoalMinutes = values[Keys.DAILY_GOAL] ?: 15,
            remindersEnabled = values[Keys.REMINDERS] ?: true,
            learningLevel = values[Keys.LEVEL] ?: "A1"
        )
    }

    suspend fun completeOnboarding(languageCode: String, level: String) {
        context.utalkDataStore.edit { values ->
            values[Keys.LANGUAGE] = languageCode
            values[Keys.LEVEL] = level
            values[Keys.ONBOARDING] = true
        }
    }

    suspend fun setLanguage(languageCode: String) {
        context.utalkDataStore.edit { it[Keys.LANGUAGE] = languageCode }
    }

    suspend fun setDailyGoal(minutes: Int) {
        context.utalkDataStore.edit { it[Keys.DAILY_GOAL] = minutes.coerceIn(5, 120) }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.utalkDataStore.edit { it[Keys.REMINDERS] = enabled }
    }

    suspend fun setLearningLevel(level: String) {
        context.utalkDataStore.edit { it[Keys.LEVEL] = level }
    }
}

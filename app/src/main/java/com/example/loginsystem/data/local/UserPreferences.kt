package com.example.loginsystem.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.loginsystem.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

/**
 * Non-sensitive preferences: theme, onboarding flag, remember-me, biometric
 * opt-in, and a cached copy of the current user for instant startup UI.
 */
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    val darkTheme: Flow<Boolean?> = context.dataStore.data.map { it[KEY_DARK_THEME] }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[KEY_ONBOARDING] ?: false }
    val rememberMe: Flow<Boolean> = context.dataStore.data.map { it[KEY_REMEMBER_ME] ?: false }
    val biometricEnabled: Flow<Boolean> = context.dataStore.data.map { it[KEY_BIOMETRIC] ?: false }

    val cachedUser: Flow<User?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER]?.let { runCatching { json.decodeFromString<UserSnapshot>(it).toDomain() }.getOrNull() }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_THEME] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[KEY_ONBOARDING] = completed }
    }

    suspend fun setRememberMe(enabled: Boolean) {
        context.dataStore.edit { it[KEY_REMEMBER_ME] = enabled }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_BIOMETRIC] = enabled }
    }

    /** One-shot read of the currently cached user, if any. */
    suspend fun cachedUserSnapshot(): User? = cachedUser.first()

    /** One-shot read of the onboarding flag. */
    suspend fun onboardingCompletedOnce(): Boolean = onboardingCompleted.first()

    suspend fun cacheUser(user: User?) {
        context.dataStore.edit { prefs ->
            if (user == null) {
                prefs.remove(KEY_USER)
            } else {
                prefs[KEY_USER] = json.encodeToString(UserSnapshot.from(user))
            }
        }
    }

    /** Clears session-scoped state (user + biometric opt-in) while keeping theme/onboarding. */
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER)
            prefs.remove(KEY_BIOMETRIC)
        }
    }

    private companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_completed")
        val KEY_REMEMBER_ME = booleanPreferencesKey("remember_me")
        val KEY_BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val KEY_USER = stringPreferencesKey("cached_user")
    }
}

package com.example.mindbridgeapp.feature.auth.data.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class AuthLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val secureTokenStorage: SecureTokenStorage
) {
    companion object {
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_USER_ID = stringPreferencesKey("session_user_id")
        private val KEY_USER_NAME = stringPreferencesKey("session_user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("session_user_email")
        private val KEY_LAST_AUTH_AT = longPreferencesKey("session_last_auth_at")
        private val KEY_HAS_ENCRYPTED_TOKEN = booleanPreferencesKey("session_has_token")
    }

    val sessionFlow: Flow<AuthSession> = dataStore.data.map { preferences ->
        val userId = preferences[KEY_USER_ID]
        val userName = preferences[KEY_USER_NAME]
        val email = preferences[KEY_USER_EMAIL]
        val hasToken = preferences[KEY_HAS_ENCRYPTED_TOKEN] ?: false
        val onboardingCompleted = preferences[KEY_ONBOARDING_COMPLETED] ?: false

        AuthSession(
            userId = userId,
            userName = userName,
            email = email,
            token = if (hasToken) "encrypted" else null,
            isOnboardingCompleted = onboardingCompleted,
            isLoggedIn = hasToken && !userId.isNullOrEmpty()
        )
    }

    suspend fun setOnboardingCompleted() {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun saveActiveSession(userId: String, userName: String, email: String, token: String) {
        secureTokenStorage.saveToken(token)
        dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = userId
            preferences[KEY_USER_NAME] = userName
            preferences[KEY_USER_EMAIL] = email
            preferences[KEY_LAST_AUTH_AT] = System.currentTimeMillis()
            preferences[KEY_HAS_ENCRYPTED_TOKEN] = true
        }
    }

    suspend fun clearSession() {
        secureTokenStorage.clearToken()
        dataStore.edit { preferences ->
            preferences.remove(KEY_USER_ID)
            preferences.remove(KEY_USER_NAME)
            preferences.remove(KEY_USER_EMAIL)
            preferences.remove(KEY_LAST_AUTH_AT)
            preferences.remove(KEY_HAS_ENCRYPTED_TOKEN)
        }
    }
}

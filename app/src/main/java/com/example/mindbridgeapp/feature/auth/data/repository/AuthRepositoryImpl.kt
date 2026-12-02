package com.example.mindbridgeapp.feature.auth.data.repository

import com.example.mindbridgeapp.core.sync.ConnectivityMonitor
import com.example.mindbridgeapp.core.sync.SyncScheduler
import com.example.mindbridgeapp.feature.auth.data.datasource.AuthLocalDataSource
import com.example.mindbridgeapp.feature.auth.data.datasource.SecureTokenStorage
import com.example.mindbridgeapp.feature.auth.data.remote.AuthApiService
import com.example.mindbridgeapp.feature.auth.data.remote.LoginRequestDto
import com.example.mindbridgeapp.feature.auth.data.remote.RegisterRequestDto
import com.example.mindbridgeapp.feature.auth.data.remote.ResetPasswordRequestDto
import com.example.mindbridgeapp.feature.auth.domain.model.AuthResult
import com.example.mindbridgeapp.feature.auth.domain.model.AuthSession
import com.example.mindbridgeapp.feature.auth.domain.model.User
import com.example.mindbridgeapp.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val localDataSource: AuthLocalDataSource,
    private val secureTokenStorage: SecureTokenStorage,
    private val authApiService: AuthApiService,
    private val connectivityMonitor: ConnectivityMonitor,
    private val syncScheduler: SyncScheduler
) : AuthRepository {

    companion object {
        private const val OFFLINE_SESSION_MARKER = "offline_local_session"
    }

    override fun observeSession(): Flow<AuthSession> = localDataSource.sessionFlow

    override suspend fun setOnboardingCompleted() {
        localDataSource.setOnboardingCompleted()
    }

    override fun login(email: String, password: String): Flow<AuthResult<User>> = flow {
        emit(AuthResult.Loading)
        if (!connectivityMonitor.checkCurrentConnectivity()) {
            val saved = secureTokenStorage.verifySavedPassword(email, password)
            if (saved != null) {
                val existingToken = secureTokenStorage.getToken() ?: OFFLINE_SESSION_MARKER
                localDataSource.saveActiveSession(saved.userId, saved.fullName, saved.email, existingToken)
                emit(AuthResult.Success(User(saved.userId, saved.fullName, saved.email)))
            } else {
                emit(AuthResult.Error("Internet connection is required to sign in."))
            }
            return@flow
        }

        try {
            val response = authApiService.login(LoginRequestDto(email = email.trim(), password = password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body() ?: run { emit(AuthResult.Error("Empty response body")); return@flow }
                val user = User(body.user.id, body.user.fullName, body.user.email)
                localDataSource.saveActiveSession(user.id, user.fullName, user.email, body.token)
                syncScheduler.scheduleImmediateSync()
                emit(AuthResult.Success(user))
            } else {
                val message = when (response.code()) {
                    401 -> "Invalid email or password."
                    404 -> "No account found with this email address."
                    else -> "Sign in failed (HTTP ${response.code()}). Please try again."
                }
                emit(AuthResult.Error(message))
            }
        } catch (e: Throwable) {
            emit(AuthResult.Error("Unable to reach server. Please check your connection.", e))
        }
    }

    override fun register(fullName: String, email: String, password: String): Flow<AuthResult<User>> = flow {
        emit(AuthResult.Loading)
        if (!connectivityMonitor.checkCurrentConnectivity()) {
            emit(AuthResult.Error("Internet connection is required to create an account."))
            return@flow
        }

        try {
            val response = authApiService.register(
                RegisterRequestDto(fullName = fullName.trim(), email = email.trim(), password = password)
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body() ?: run { emit(AuthResult.Error("Empty response body")); return@flow }
                val user = User(body.user.id, body.user.fullName, body.user.email)
                localDataSource.saveActiveSession(user.id, user.fullName, user.email, body.token)
                syncScheduler.scheduleImmediateSync()
                emit(AuthResult.Success(user))
            } else {
                val message = when (response.code()) {
                    409 -> "An account with this email address already exists."
                    400 -> "Please check your registration details."
                    else -> "Registration failed (HTTP ${response.code()})."
                }
                emit(AuthResult.Error(message))
            }
        } catch (e: Throwable) {
            emit(AuthResult.Error("Unable to reach server. Please check your connection.", e))
        }
    }

    override fun requestPasswordReset(email: String): Flow<AuthResult<String>> = flow {
        emit(AuthResult.Loading)
        if (!connectivityMonitor.checkCurrentConnectivity()) {
            emit(AuthResult.Error("Internet connection is required to reset your password."))
            return@flow
        }

        try {
            val response = authApiService.requestPasswordReset(ResetPasswordRequestDto(email.trim()))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body() ?: run { emit(AuthResult.Error("Empty response body")); return@flow }
                emit(AuthResult.Success(body.message))
            } else {
                emit(AuthResult.Error("Password reset request failed (HTTP ${response.code()})."))
            }
        } catch (e: Throwable) {
            emit(AuthResult.Error("Unable to reach server. Please check your connection.", e))
        }
    }

    override suspend fun logout() {
        // Clears active session and encrypted token without deleting unsynchronized local Room data or saved credentials
        localDataSource.clearSession()
    }

    override suspend fun saveCredentials(
        userId: String,
        fullName: String,
        email: String,
        password: String
    ) {
        secureTokenStorage.saveCredentials(userId, fullName, email, password)
    }

    override suspend fun getSavedEmail(): String? = secureTokenStorage.getSavedCredentials()?.email

    override suspend fun clearSavedCredentials() {
        secureTokenStorage.clearSavedCredentials()
    }
}

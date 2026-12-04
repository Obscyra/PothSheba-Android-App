package com.example.pothsheba.data.repository

import android.os.SystemClock
import com.example.pothsheba.core.network.ApiResponseHandler
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.network.PothShebaApi
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.AuthResponse
import com.example.pothsheba.data.model.LoginRequest
import com.example.pothsheba.data.model.RegisterRequest
import com.example.pothsheba.data.model.UserDto

class AuthRepository(
    private val api: PothShebaApi,
    private val sessionManager: SessionManager,
    private val onResetNetworkPool: () -> Unit = {}
) {
    suspend fun warmup() {
        runCatching { api.warmupAuth() }
    }

    suspend fun checkServerConnection(): ApiResult<Long> {
        val startMs = SystemClock.elapsedRealtime()
        return when (val result = ApiResponseHandler.safeCall { api.warmupAuth() }) {
            is ApiResult.Success -> {
                val elapsed = (SystemClock.elapsedRealtime() - startMs).coerceAtLeast(1L)
                ApiResult.Success(elapsed)
            }
            is ApiResult.Error -> result
        }
    }

    fun resetNetworkConnections() {
        onResetNetworkPool()
    }

    suspend fun login(loginIdentifier: String, password: String): ApiResult<AuthResponse> {
        val result = ApiResponseHandler.safeCall {
            api.login(
                LoginRequest(
                    loginIdentifier = loginIdentifier.trim(),
                    password = password,
                    portal = "mobile"
                )
            )
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(result.data.token, result.data.user)
        }
        return result
    }

    suspend fun register(
        name: String,
        loginIdentifier: String,
        phone: String?,
        password: String,
        assignedAreaId: Int? = null
    ): ApiResult<AuthResponse> {
        val result = ApiResponseHandler.safeCall {
            api.register(
                RegisterRequest(
                    name = name.trim(),
                    loginIdentifier = loginIdentifier.trim(),
                    phone = phone?.trim()?.takeIf { it.isNotEmpty() },
                    password = password,
                    assignedAreaId = assignedAreaId
                )
            )
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(result.data.token, result.data.user)
        }
        return result
    }

    suspend fun refreshMe(): ApiResult<UserDto> {
        val tokenAtStart = sessionManager.currentToken
        if (tokenAtStart.isNullOrBlank()) {
            return ApiResult.Error("Session expired. Please sign in again.", statusCode = 401)
        }
        val result = ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.getMe()
        }
        return when (result) {
            is ApiResult.Success -> {
                if (sessionManager.currentToken == tokenAtStart) {
                    sessionManager.updateCachedUser(result.data.user)
                    ApiResult.Success(result.data.user)
                } else {
                    ApiResult.Error("Session changed while refreshing.", statusCode = 401)
                }
            }
            is ApiResult.Error -> result
        }
    }

    suspend fun logout() {
        runCatching { api.logout() }
        sessionManager.clearSession()
    }
}

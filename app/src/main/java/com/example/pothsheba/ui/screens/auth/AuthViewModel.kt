package com.example.pothsheba.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.AreaDto
import com.example.pothsheba.data.model.UserDto
import com.example.pothsheba.data.repository.AreaAlertRepository
import com.example.pothsheba.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ServerConnectionStatus {
    data object Idle : ServerConnectionStatus
    data object Checking : ServerConnectionStatus
    data class Connected(val latencyMs: Long) : ServerConnectionStatus
    data class Unreachable(val message: String) : ServerConnectionStatus
}

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isLoggedIn: Boolean = false,
    val currentUser: UserDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val areas: List<AreaDto> = emptyList(),
    val currentServerUrl: String = ApiConfig.DEFAULT_BASE_URL,
    val serverStatus: ServerConnectionStatus = ServerConnectionStatus.Idle
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val areaAlertRepository: AreaAlertRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.initialize()
            val token = sessionManager.currentToken
            _uiState.update { it.copy(currentServerUrl = ApiConfig.currentBaseUrl) }

            // Observe cached user & token changes (e.g. auto-logout on 401)
            launch {
                sessionManager.tokenFlow.collect { latestToken ->
                    if (latestToken.isNullOrBlank()) {
                        _uiState.update { it.copy(isLoggedIn = false, currentUser = null) }
                    }
                }
            }
            launch {
                sessionManager.userFlow.collect { cachedUser ->
                    if (cachedUser != null && !sessionManager.currentToken.isNullOrBlank()) {
                        _uiState.update { it.copy(currentUser = cachedUser, isLoggedIn = true) }
                    }
                }
            }

            if (!token.isNullOrBlank()) {
                when (val meResult = authRepository.refreshMe()) {
                    is ApiResult.Success -> {
                        val hasTokenStill = !sessionManager.currentToken.isNullOrBlank()
                        _uiState.update {
                            it.copy(
                                isCheckingSession = false,
                                isLoggedIn = hasTokenStill,
                                currentUser = if (hasTokenStill) meResult.data else null
                            )
                        }
                    }
                    is ApiResult.Error -> {
                        val hasTokenStill = !sessionManager.currentToken.isNullOrBlank()
                        _uiState.update {
                            it.copy(
                                isCheckingSession = false,
                                isLoggedIn = hasTokenStill
                            )
                        }
                    }
                }
            } else {
                _uiState.update { it.copy(isCheckingSession = false, isLoggedIn = false) }
            }

            testServerConnection()
            loadAreas()
        }
    }

    fun testServerConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(serverStatus = ServerConnectionStatus.Checking) }
            when (val res = authRepository.checkServerConnection()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(serverStatus = ServerConnectionStatus.Connected(res.data))
                    }
                    if (_uiState.value.areas.isEmpty()) {
                        loadAreas()
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(serverStatus = ServerConnectionStatus.Unreachable(res.message))
                    }
                }
            }
        }
    }

    fun loadAreas() {
        viewModelScope.launch {
            val res = areaAlertRepository.getAreas()
            if (res is ApiResult.Success) {
                _uiState.update { it.copy(areas = res.data) }
            }
        }
    }

    fun login(identifier: String, password: String) {
        val cleanId = identifier.trim()
        val errors = mutableMapOf<String, String>()
        if (cleanId.isEmpty()) errors["loginIdentifier"] = "Email or phone is required."
        if (password.isEmpty()) errors["password"] = "Password is required."
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            when (val res = authRepository.login(cleanId, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            currentUser = res.data.user,
                            errorMessage = null,
                            fieldErrors = emptyMap()
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = res.message,
                            fieldErrors = res.fieldErrors
                        )
                    }
                }
            }
        }
    }

    fun register(
        name: String,
        loginIdentifier: String,
        phone: String,
        password: String,
        assignedAreaId: Int?
    ) {
        val errors = mutableMapOf<String, String>()
        if (name.trim().length < 2) errors["name"] = "Name must be at least 2 characters."
        if (loginIdentifier.trim().isEmpty()) errors["loginIdentifier"] = "Email or login ID is required."
        if (password.length < 6) errors["password"] = "Password must be at least 6 characters."
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, errorMessage = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
            when (
                val res = authRepository.register(
                    name = name,
                    loginIdentifier = loginIdentifier,
                    phone = phone,
                    password = password,
                    assignedAreaId = assignedAreaId
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            currentUser = res.data.user,
                            errorMessage = null,
                            fieldErrors = emptyMap()
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = res.message,
                            fieldErrors = res.fieldErrors
                        )
                    }
                }
            }
        }
    }

    fun clearErrors() {
        _uiState.update { it.copy(errorMessage = null, fieldErrors = emptyMap()) }
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            authRepository.resetNetworkConnections()
            sessionManager.saveBaseUrl(url)
            _uiState.update { it.copy(currentServerUrl = ApiConfig.currentBaseUrl) }
            testServerConnection()
            loadAreas()
            if (_uiState.value.isLoggedIn) {
                authRepository.refreshMe()
            }
        }
    }

    fun resetServerUrl() {
        viewModelScope.launch {
            authRepository.resetNetworkConnections()
            sessionManager.resetBaseUrl()
            _uiState.update { it.copy(currentServerUrl = ApiConfig.currentBaseUrl) }
            testServerConnection()
            loadAreas()
            if (_uiState.value.isLoggedIn) {
                authRepository.refreshMe()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update {
                it.copy(
                    isLoggedIn = false,
                    currentUser = null,
                    errorMessage = null,
                    fieldErrors = emptyMap()
                )
            }
        }
    }

    class Factory(
        private val authRepository: AuthRepository,
        private val areaAlertRepository: AreaAlertRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository, areaAlertRepository, sessionManager) as T
        }
    }
}

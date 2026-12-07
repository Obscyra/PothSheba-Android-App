package com.example.pothsheba.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.AlertDto
import com.example.pothsheba.data.model.AlertType
import com.example.pothsheba.data.model.WeatherDto
import com.example.pothsheba.data.repository.AreaAlertRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AlertFilter(val label: String, val type: AlertType?) {
    ALL("All", null),
    ACCIDENT("Accidents", AlertType.ACCIDENT),
    HAZARD("Hazards", AlertType.HAZARD),
    WEATHER("Weather", AlertType.WEATHER)
}

data class AlertsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val alerts: List<AlertDto> = emptyList(),
    val weather: WeatherDto? = null,
    val selectedFilter: AlertFilter = AlertFilter.ALL,
    val errorMessage: String? = null
) {
    val filteredAlerts: List<AlertDto>
        get() = selectedFilter.type?.let { type ->
            alerts.filter { it.alertType == type }
        } ?: alerts
}

class AlertsViewModel(
    private val areaAlertRepository: AreaAlertRepository,
    private val sessionManager: SessionManager? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlertsUiState())
    val uiState: StateFlow<AlertsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        initializeWithCache()
        viewModelScope.launch {
            ApiConfig.baseUrlVersion.drop(1).collect {
                loadAlerts(isRefresh = true)
            }
        }
    }

    private fun initializeWithCache() {
        viewModelScope.launch {
            val cached = sessionManager?.loadCachedAlerts()
            if (cached != null) {
                _uiState.update { state ->
                    if (state.alerts.isEmpty() && state.weather == null) {
                        state.copy(
                            isLoading = false,
                            alerts = cached.alerts,
                            weather = cached.weather
                        )
                    } else {
                        state
                    }
                }
            }
            loadAlerts()
        }
    }

    fun loadAlerts(isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.alerts.isEmpty() && it.weather == null,
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }
            when (val res = areaAlertRepository.getAlertsAndWeather()) {
                is ApiResult.Success -> {
                    sessionManager?.saveCachedAlerts(res.data)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            alerts = res.data.alerts,
                            weather = res.data.weather,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = if (it.alerts.isEmpty() && it.weather == null) res.message else null
                        )
                    }
                }
            }
        }
    }

    fun selectFilter(filter: AlertFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    class Factory(
        private val areaAlertRepository: AreaAlertRepository,
        private val sessionManager: SessionManager? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AlertsViewModel(areaAlertRepository, sessionManager) as T
        }
    }
}

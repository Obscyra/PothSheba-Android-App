package com.example.pothsheba.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.ReportStatus
import com.example.pothsheba.data.model.WeatherDto
import com.example.pothsheba.data.repository.AreaAlertRepository
import com.example.pothsheba.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyActivityCounts(
    val total: Int = 0,
    val pending: Int = 0,
    val inReview: Int = 0,
    val resolved: Int = 0
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val weather: WeatherDto? = null,
    val activityCounts: MyActivityCounts = MyActivityCounts(),
    val communityReports: List<ReportDto> = emptyList(),
    val errorMessage: String? = null
)

class HomeViewModel(
    private val reportRepository: ReportRepository,
    private val areaAlertRepository: AreaAlertRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        initializeWithCache()
        viewModelScope.launch {
            ApiConfig.baseUrlVersion.drop(1).collect {
                loadDashboard(isRefresh = true)
            }
        }
    }

    private fun initializeWithCache() {
        viewModelScope.launch {
            val cachedReports = sessionManager.loadCachedHomeReports()
            val cachedWeather = sessionManager.loadCachedAlerts()?.weather
            val currentUserId = sessionManager.userFlow.firstOrNull()?.id
            if (cachedReports.isNotEmpty() || cachedWeather != null) {
                val myCached = currentUserId?.let { uid ->
                    cachedReports.filter { it.reporterUserId == uid }
                }
                val counts = myCached?.let(::computeActivityCounts)
                _uiState.update { state ->
                    if (state.communityReports.isEmpty()) {
                        state.copy(
                            isLoading = false,
                            weather = cachedWeather ?: state.weather,
                            activityCounts = counts ?: state.activityCounts,
                            communityReports = cachedReports.take(15)
                        )
                    } else {
                        state
                    }
                }
            }
            loadDashboard()
        }
    }

    fun loadDashboard(isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.communityReports.isEmpty(),
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }

            val currentUserId = sessionManager.userFlow.firstOrNull()?.id

            val alertsDeferred = async { areaAlertRepository.getAlertsAndWeather() }
            val communityDeferred = async { reportRepository.getReports(mine = false) }
            val myReportsDeferred = if (currentUserId == null) {
                async { reportRepository.getReports(mine = true) }
            } else {
                null
            }

            val alertsRes = alertsDeferred.await()
            val communityRes = communityDeferred.await()
            val myReportsRes = myReportsDeferred?.await()

            val weather = (alertsRes as? ApiResult.Success)?.data?.weather
            if (alertsRes is ApiResult.Success) {
                sessionManager.saveCachedAlerts(alertsRes.data)
            }
            if (communityRes is ApiResult.Success) {
                sessionManager.saveCachedHomeReports(communityRes.data.reports)
            }

            val myReports: List<ReportDto>? = when {
                myReportsRes is ApiResult.Success -> myReportsRes.data.reports
                currentUserId != null && communityRes is ApiResult.Success -> {
                    communityRes.data.reports.filter { it.reporterUserId == currentUserId }
                }
                else -> null
            }

            val counts = myReports?.let(::computeActivityCounts)

            val communityReports = when (communityRes) {
                is ApiResult.Success -> communityRes.data.reports.take(15)
                is ApiResult.Error -> _uiState.value.communityReports
            }

            val err = if (communityRes is ApiResult.Error && communityReports.isEmpty()) {
                communityRes.message
            } else {
                null
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    weather = weather ?: it.weather,
                    activityCounts = counts ?: it.activityCounts,
                    communityReports = communityReports,
                    errorMessage = err
                )
            }
        }
    }

    private fun computeActivityCounts(reports: List<ReportDto>): MyActivityCounts =
        MyActivityCounts(
            total = reports.size,
            pending = reports.count { it.currentStatus == ReportStatus.PENDING },
            inReview = reports.count { it.currentStatus == ReportStatus.IN_REVIEW },
            resolved = reports.count { it.currentStatus == ReportStatus.RESOLVED }
        )

    class Factory(
        private val reportRepository: ReportRepository,
        private val areaAlertRepository: AreaAlertRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(reportRepository, areaAlertRepository, sessionManager) as T
        }
    }
}

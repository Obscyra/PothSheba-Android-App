package com.example.pothsheba.ui.screens.map

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.location.LocationHelper
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.ReportType
import com.example.pothsheba.data.model.Severity
import com.example.pothsheba.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MapFilter(val label: String) {
    ALL("All"),
    CIVIC_ISSUES("Civic Issues"),
    ACCIDENTS_HAZARDS("Accidents & Hazards"),
    HIGH_CRITICAL("High / Critical")
}

data class MapUiState(
    val isLoading: Boolean = true,
    val allReports: List<ReportDto> = emptyList(),
    val selectedFilter: MapFilter = MapFilter.ALL,
    val selectedReport: ReportDto? = null,
    val viewportLat: Double = ApiConfig.DHAKA_DEFAULT_LAT,
    val viewportLng: Double = ApiConfig.DHAKA_DEFAULT_LNG,
    val viewportZoom: Double = 12.4,
    val userLocation: Pair<Double, Double>? = null,
    val isLocating: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredReports: List<ReportDto>
        get() = when (selectedFilter) {
            MapFilter.ALL -> allReports
            MapFilter.CIVIC_ISSUES -> allReports.filter { it.reportType == ReportType.CIVIC_ISSUE }
            MapFilter.ACCIDENTS_HAZARDS -> allReports.filter {
                it.reportType == ReportType.ACCIDENT || it.reportType == ReportType.HAZARD
            }
            MapFilter.HIGH_CRITICAL -> allReports.filter {
                it.severity == Severity.HIGH || it.severity == Severity.CRITICAL
            }
        }
}

class MapViewModel(
    private val reportRepository: ReportRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        initializeWithCachedReports()
        viewModelScope.launch {
            ApiConfig.baseUrlVersion.drop(1).collect {
                loadReports()
            }
        }
    }

    private fun initializeWithCachedReports() {
        viewModelScope.launch {
            val cached = sessionManager.loadCachedMapReports()
            if (cached.isNotEmpty()) {
                _uiState.update { state ->
                    if (state.allReports.isEmpty()) {
                        state.copy(
                            isLoading = false,
                            allReports = cached
                        )
                    } else {
                        state
                    }
                }
            }
            loadReports()
        }
    }

    fun loadReports() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.allReports.isEmpty(), errorMessage = null) }
            when (val res = reportRepository.getReports(mine = false)) {
                is ApiResult.Success -> {
                    sessionManager.saveCachedMapReports(res.data.reports)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allReports = res.data.reports,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (it.allReports.isEmpty()) res.message else null
                        )
                    }
                }
            }
        }
    }

    fun selectFilter(filter: MapFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun selectReport(report: ReportDto?) {
        _uiState.update { it.copy(selectedReport = report) }
    }

    fun updateViewport(lat: Double, lng: Double, zoom: Double) {
        _uiState.update {
            it.copy(
                viewportLat = lat,
                viewportLng = lng,
                viewportZoom = zoom
            )
        }
    }

    fun detectUserLocation(
        context: Context,
        hasPermission: Boolean,
        onLocated: (Double, Double) -> Unit
    ) {
        if (_uiState.value.isLocating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLocating = true) }
            val point = LocationHelper.getCurrentOrFallbackLocation(context, hasPermission)
            _uiState.update {
                it.copy(
                    isLocating = false,
                    userLocation = if (point.isFallback) it.userLocation else (point.latitude to point.longitude)
                )
            }
            onLocated(point.latitude, point.longitude)
        }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val sessionManager: SessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MapViewModel(reportRepository, sessionManager) as T
        }
    }
}

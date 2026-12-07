package com.example.pothsheba.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.ReportStatus
import com.example.pothsheba.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MyReportsFilter(val label: String, val status: ReportStatus?) {
    ALL("All", null),
    PENDING("Pending", ReportStatus.PENDING),
    IN_REVIEW("In Review", ReportStatus.IN_REVIEW),
    RESOLVED("Resolved", ReportStatus.RESOLVED),
    REJECTED("Rejected", ReportStatus.REJECTED)
}

data class MyReportsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val reports: List<ReportDto> = emptyList(),
    val selectedFilter: MyReportsFilter = MyReportsFilter.ALL,
    val errorMessage: String? = null
) {
    val filteredReports: List<ReportDto>
        get() = selectedFilter.status?.let { target ->
            reports.filter { it.currentStatus == target }
        } ?: reports
}

class MyReportsViewModel(
    private val reportRepository: ReportRepository,
    private val sessionManager: SessionManager? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyReportsUiState())
    val uiState: StateFlow<MyReportsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        initializeWithCache()
        viewModelScope.launch {
            ApiConfig.baseUrlVersion.drop(1).collect {
                loadMyReports(isRefresh = true)
            }
        }
    }

    private fun initializeWithCache() {
        viewModelScope.launch {
            val cached = sessionManager?.loadCachedMyReports().orEmpty()
            if (cached.isNotEmpty()) {
                _uiState.update { state ->
                    if (state.reports.isEmpty()) {
                        state.copy(isLoading = false, reports = cached)
                    } else {
                        state
                    }
                }
            }
            loadMyReports()
        }
    }

    fun loadMyReports(isRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !isRefresh && it.reports.isEmpty(),
                    isRefreshing = isRefresh,
                    errorMessage = null
                )
            }
            when (val res = reportRepository.getReports(mine = true)) {
                is ApiResult.Success -> {
                    sessionManager?.saveCachedMyReports(res.data.reports)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            reports = res.data.reports,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = if (it.reports.isEmpty()) res.message else null
                        )
                    }
                }
            }
        }
    }

    fun selectFilter(filter: MyReportsFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val sessionManager: SessionManager? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MyReportsViewModel(reportRepository, sessionManager) as T
        }
    }
}

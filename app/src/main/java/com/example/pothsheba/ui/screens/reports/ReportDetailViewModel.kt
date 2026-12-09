package com.example.pothsheba.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportDetailUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val report: ReportDto? = null,
    val errorMessage: String? = null
)

class ReportDetailViewModel(
    private val reportRepository: ReportRepository,
    private val reportId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadDetail()
    }

    fun loadDetail() = fetch(isRefresh = false)

    /** Pull-to-refresh: the current report stays on screen while the new one loads. */
    fun refresh() = fetch(isRefresh = true)

    private fun fetch(isRefresh: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = !isRefresh, isRefreshing = isRefresh, errorMessage = null)
            }
            when (val res = reportRepository.getReportDetail(reportId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, isRefreshing = false, report = res.data, errorMessage = null)
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        // A failed refresh keeps the report already shown
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = if (it.report == null) res.message else null
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val reportId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportDetailViewModel(reportRepository, reportId) as T
        }
    }
}

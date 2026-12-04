package com.example.pothsheba.data.repository

import com.example.pothsheba.core.network.ApiResponseHandler
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.network.PothShebaApi
import com.example.pothsheba.core.storage.SessionManager
import com.example.pothsheba.data.model.AnalyzeImageRequest
import com.example.pothsheba.data.model.AnalyzeImageResponse
import com.example.pothsheba.data.model.CreateReportRequest
import com.example.pothsheba.data.model.CreateReportResponse
import com.example.pothsheba.data.model.ReportDto
import com.example.pothsheba.data.model.ReportsListResponse
import com.example.pothsheba.data.model.StatsResponse

class ReportRepository(
    private val api: PothShebaApi,
    private val sessionManager: SessionManager
) {
    suspend fun analyzeIssueImage(
        imageBase64: String,
        descriptionHint: String? = null
    ): ApiResult<AnalyzeImageResponse> {
        return ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.analyzeImage(
                AnalyzeImageRequest(
                    imageBase64 = imageBase64,
                    description = descriptionHint?.trim()?.takeIf { it.isNotEmpty() }
                )
            )
        }
    }

    suspend fun getReports(
        mine: Boolean = false,
        status: String? = null,
        severity: String? = null,
        reportType: String? = null,
        category: String? = null,
        areaId: Int? = null,
        search: String? = null
    ): ApiResult<ReportsListResponse> {
        return ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.getReports(
                mine = if (mine) "true" else null,
                status = status,
                severity = severity,
                reportType = reportType,
                category = category,
                areaId = areaId,
                search = search
            )
        }
    }

    suspend fun getReportDetail(idOrTrackingCode: String): ApiResult<ReportDto> {
        val result = ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.getReportDetail(idOrTrackingCode)
        }
        return when (result) {
            is ApiResult.Success -> ApiResult.Success(result.data.report)
            is ApiResult.Error -> result
        }
    }

    suspend fun createReport(request: CreateReportRequest): ApiResult<CreateReportResponse> {
        return ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.createReport(request)
        }
    }

    suspend fun getStats(areaId: Int? = null): ApiResult<StatsResponse> {
        return ApiResponseHandler.safeCall(
            onUnauthorized = { sessionManager.clearSession() }
        ) {
            api.getStats(areaId)
        }
    }
}

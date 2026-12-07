package com.example.pothsheba.data.repository

import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.network.ApiResponseHandler
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.network.PothShebaApi
import com.example.pothsheba.data.model.AlertsResponse
import com.example.pothsheba.data.model.AreaDto

class AreaAlertRepository(
    private val api: PothShebaApi
) {
    companion object {
        private const val AREAS_CACHE_TTL_MS = 10 * 60 * 1000L
    }

    @Volatile
    private var cachedAreas: List<AreaDto>? = null

    @Volatile
    private var cachedAreasBaseUrl: String? = null

    @Volatile
    private var cachedAreasAtMs: Long = 0L

    suspend fun getAreas(forceRefresh: Boolean = false): ApiResult<List<AreaDto>> {
        val currentBase = ApiConfig.currentBaseUrl
        val now = System.currentTimeMillis()
        val cached = cachedAreas
        if (
            !forceRefresh &&
            cached != null &&
            cachedAreasBaseUrl == currentBase &&
            (now - cachedAreasAtMs) < AREAS_CACHE_TTL_MS
        ) {
            return ApiResult.Success(cached)
        }

        return when (val result = ApiResponseHandler.safeCall { api.getAreas() }) {
            is ApiResult.Success -> {
                cachedAreas = result.data.areas
                cachedAreasBaseUrl = currentBase
                cachedAreasAtMs = System.currentTimeMillis()
                ApiResult.Success(result.data.areas)
            }
            is ApiResult.Error -> {
                if (cached != null && cachedAreasBaseUrl == currentBase) {
                    ApiResult.Success(cached)
                } else {
                    result
                }
            }
        }
    }

    suspend fun getAlertsAndWeather(
        areaId: Int? = null,
        alertType: String? = null
    ): ApiResult<AlertsResponse> {
        return ApiResponseHandler.safeCall {
            api.getAlerts(areaId = areaId, alertType = alertType)
        }
    }
}

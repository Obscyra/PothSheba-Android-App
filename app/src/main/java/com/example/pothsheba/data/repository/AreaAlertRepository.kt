package com.example.pothsheba.data.repository

import com.example.pothsheba.core.network.ApiResponseHandler
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.network.PothShebaApi
import com.example.pothsheba.data.model.AlertsResponse
import com.example.pothsheba.data.model.AreaDto

class AreaAlertRepository(
    private val api: PothShebaApi
) {
    suspend fun getAreas(): ApiResult<List<AreaDto>> {
        return when (val result = ApiResponseHandler.safeCall { api.getAreas() }) {
            is ApiResult.Success -> ApiResult.Success(result.data.areas)
            is ApiResult.Error -> result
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

package com.example.pothsheba.core.network

import com.example.pothsheba.data.model.AlertsResponse
import com.example.pothsheba.data.model.AnalyzeImageRequest
import com.example.pothsheba.data.model.AnalyzeImageResponse
import com.example.pothsheba.data.model.AreasResponse
import com.example.pothsheba.data.model.AuthResponse
import com.example.pothsheba.data.model.CreateReportRequest
import com.example.pothsheba.data.model.CreateReportResponse
import com.example.pothsheba.data.model.LoginRequest
import com.example.pothsheba.data.model.LogoutResponse
import com.example.pothsheba.data.model.MeResponse
import com.example.pothsheba.data.model.RegisterRequest
import com.example.pothsheba.data.model.ReportDetailResponse
import com.example.pothsheba.data.model.ReportsListResponse
import com.example.pothsheba.data.model.StatsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface PothShebaApi {

    @GET("api/auth/login")
    suspend fun warmupAuth(): Response<Map<String, Boolean>>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<LogoutResponse>

    @GET("api/auth/me")
    suspend fun getMe(): Response<MeResponse>

    @GET("api/areas")
    suspend fun getAreas(): Response<AreasResponse>

    @POST("api/ai/analyze")
    suspend fun analyzeImage(@Body request: AnalyzeImageRequest): Response<AnalyzeImageResponse>

    @GET("api/reports")
    suspend fun getReports(
        @Query("mine") mine: String? = null,
        @Query("status") status: String? = null,
        @Query("severity") severity: String? = null,
        @Query("reportType") reportType: String? = null,
        @Query("category") category: String? = null,
        @Query("areaId") areaId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ReportsListResponse>

    @POST("api/reports")
    suspend fun createReport(@Body request: CreateReportRequest): Response<CreateReportResponse>

    @GET("api/reports/{id}")
    suspend fun getReportDetail(@Path("id") idOrTrackingCode: String): Response<ReportDetailResponse>

    @GET("api/alerts")
    suspend fun getAlerts(
        @Query("areaId") areaId: Int? = null,
        @Query("alertType") alertType: String? = null
    ): Response<AlertsResponse>

    @GET("api/stats")
    suspend fun getStats(@Query("areaId") areaId: Int? = null): Response<StatsResponse>
}

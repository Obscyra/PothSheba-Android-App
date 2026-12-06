package com.example.pothsheba.data.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

enum class UserRole(val apiValue: String) {
    @SerializedName("citizen")
    CITIZEN("citizen"),

    @SerializedName("admin")
    ADMIN("admin"),

    @SerializedName("supervisor")
    SUPERVISOR("supervisor")
}

enum class ReportType(val apiValue: String, val label: String) {
    @SerializedName("civic_issue")
    CIVIC_ISSUE("civic_issue", "Civic Issue"),

    @SerializedName("accident")
    ACCIDENT("accident", "Accident"),

    @SerializedName("hazard")
    HAZARD("hazard", "Hazard")
}

enum class Severity(val apiValue: String, val label: String) {
    @SerializedName("low")
    LOW("low", "Low"),

    @SerializedName("medium")
    MEDIUM("medium", "Medium"),

    @SerializedName("high")
    HIGH("high", "High"),

    @SerializedName("critical")
    CRITICAL("critical", "Critical")
}

enum class ReportStatus(val apiValue: String, val label: String) {
    @SerializedName("pending")
    PENDING("pending", "Pending"),

    @SerializedName("in_review")
    IN_REVIEW("in_review", "In Review"),

    @SerializedName("resolved")
    RESOLVED("resolved", "Resolved"),

    @SerializedName("rejected")
    REJECTED("rejected", "Rejected")
}

enum class MediaType(val apiValue: String) {
    @SerializedName("image")
    IMAGE("image"),

    @SerializedName("video")
    VIDEO("video"),

    @SerializedName("audio")
    AUDIO("audio")
}

enum class AlertType(val apiValue: String, val label: String) {
    @SerializedName("accident")
    ACCIDENT("accident", "Accident"),

    @SerializedName("hazard")
    HAZARD("hazard", "Hazard"),

    @SerializedName("weather")
    WEATHER("weather", "Weather")
}

enum class AdvisoryLevel(val apiValue: String, val label: String) {
    @SerializedName("normal")
    NORMAL("normal", "Normal"),

    @SerializedName("caution")
    CAUTION("caution", "Caution"),

    @SerializedName("warning")
    WARNING("warning", "Warning")
}

data class AreaSummaryDto(
    val id: Int,
    val areaName: String,
    val boundaryReference: String,
    val centerLat: Double? = null,
    val centerLng: Double? = null
)

data class SupervisorDto(
    val id: Int,
    val name: String,
    val loginIdentifier: String,
    val phone: String? = null,
    val role: UserRole = UserRole.SUPERVISOR,
    val adminLevel: String? = null
)

data class AreaStatsDto(
    val totalReports: Int = 0,
    val pendingCount: Int = 0,
    val inReviewCount: Int = 0,
    val resolvedCount: Int = 0,
    val rejectedCount: Int = 0,
    val criticalCount: Int = 0,
    val highCount: Int = 0,
    val resolutionRate: Int = 0
)

data class AreaDto(
    val id: Int,
    val areaName: String,
    val boundaryReference: String,
    val centerLat: Double,
    val centerLng: Double,
    val supervisors: List<SupervisorDto> = emptyList(),
    val stats: AreaStatsDto? = null
)

data class AreasResponse(
    val areas: List<AreaDto>
)

data class UserDto(
    val id: Int,
    val name: String,
    val loginIdentifier: String,
    val phone: String? = null,
    val role: UserRole = UserRole.CITIZEN,
    val adminLevel: String? = null,
    val assignedAreaId: Int? = null,
    val assignedArea: AreaSummaryDto? = null,
    val createdAt: String? = null
)

data class LoginRequest(
    val loginIdentifier: String,
    val password: String,
    val portal: String = "mobile"
)

data class RegisterRequest(
    val name: String,
    val loginIdentifier: String,
    val phone: String? = null,
    val password: String,
    val assignedAreaId: Int? = null
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class MeResponse(
    val user: UserDto
)

data class LogoutResponse(
    val success: Boolean,
    val message: String? = null
)

data class ReporterSummaryDto(
    val id: Int,
    val name: String,
    val loginIdentifier: String,
    val phone: String? = null,
    val role: UserRole = UserRole.CITIZEN
)

data class MediaDto(
    val id: Int,
    val reportId: Int,
    val imageReference: String,
    val mediaType: MediaType = MediaType.IMAGE,
    val capturedAt: String
)

data class AiAssessmentDto(
    val id: Int,
    val reportId: Int,
    val predictedCategory: String,
    val estimatedSeverity: Severity? = null,
    val confidence: Double,
    val modelResult: String,
    val reviewedByAdmin: Boolean,
    val adminOverrideNote: String? = null,
    val assessedAt: String
)

data class AiModelResultPayload(
    val predictedCategory: String? = null,
    val estimatedSeverity: String? = null,
    val confidence: Double? = null,
    val reasoning: String? = null,
    val mode: String? = null,
    val model: String? = null
)

fun AiAssessmentDto.parseModelResult(gson: Gson = Gson()): AiModelResultPayload? {
    return try {
        gson.fromJson(modelResult, AiModelResultPayload::class.java)
    } catch (_: Exception) {
        null
    }
}

data class StatusHistoryUserDto(
    val id: Int,
    val name: String,
    val loginIdentifier: String? = null,
    val role: UserRole = UserRole.CITIZEN,
    val adminLevel: String? = null
)

data class StatusHistoryDto(
    val id: Int,
    val reportId: Int,
    val changedByUserId: Int,
    val status: ReportStatus,
    val note: String,
    val changedAt: String,
    val changedBy: StatusHistoryUserDto? = null
)

data class ReportCountDto(
    val statusHistory: Int = 0
)

data class AlertAreaSummaryDto(
    val id: Int,
    val areaName: String
)

data class RelatedReportSummaryDto(
    val id: Int,
    val trackingCode: String,
    val category: String,
    val severity: Severity
)

data class AlertDto(
    val id: Int,
    val alertType: AlertType,
    val title: String,
    val message: String,
    val weatherInfo: String? = null,
    val areaId: Int? = null,
    val relatedReportId: Int? = null,
    val sentAt: String,
    val area: AlertAreaSummaryDto? = null,
    val relatedReport: RelatedReportSummaryDto? = null
)

data class ReportDto(
    val id: Int,
    val trackingCode: String,
    val reporterUserId: Int,
    val areaId: Int,
    val reportType: ReportType,
    val category: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val severity: Severity,
    val currentStatus: ReportStatus,
    val submittedAt: String,
    val area: AreaSummaryDto? = null,
    val reporter: ReporterSummaryDto? = null,
    val media: List<MediaDto> = emptyList(),
    val aiAssessments: List<AiAssessmentDto> = emptyList(),
    val statusHistory: List<StatusHistoryDto>? = null,
    val alerts: List<AlertDto>? = null,
    @SerializedName("_count")
    val count: ReportCountDto? = null
)

data class ReportsListResponse(
    val reports: List<ReportDto>,
    val total: Int
)

data class ReportDetailResponse(
    val report: ReportDto
)

data class CreateReportRequest(
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val areaId: Int? = null,
    val reportType: String? = null,
    val category: String? = "auto",
    val severity: String? = "auto",
    val mediaType: String = "image",
    val imageBase64: String,
    val analysisToken: String? = null
)

data class CreateReportResponse(
    val report: ReportDto,
    val trackingCode: String,
    val aiAssessment: AiAssessmentDto? = null
)

data class AnalyzeImageRequest(
    val imageBase64: String,
    val description: String? = null
)

data class AnalyzeImageResponse(
    val isValidIssue: Boolean = true,
    val declined: Boolean = false,
    val warning: String? = null,
    val rejectionReason: String? = null,
    val predictedCategory: String = "None",
    val estimatedSeverity: Severity? = null,
    val confidence: Double = 0.0,
    val reasoning: String = "",
    val mode: String? = null,
    val model: String? = null,
    val analysisToken: String? = null
)

data class WeatherDto(
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val precipitationMm: Double,
    val windSpeedKmh: Double,
    val weatherCode: Int,
    val conditionLabel: String,
    val conditionLabelBn: String? = null,
    val roadAdvisory: String,
    val roadAdvisoryBn: String? = null,
    val advisoryLevel: AdvisoryLevel,
    val fetchedAt: String,
    val source: String
)

data class AlertsResponse(
    val alerts: List<AlertDto>,
    val weather: WeatherDto
)

data class StatsKpisDto(
    val total: Int = 0,
    val pending: Int = 0,
    val inReview: Int = 0,
    val resolved: Int = 0,
    val rejected: Int = 0,
    val criticalCount: Int = 0,
    val highCount: Int = 0,
    val aiReviewedCount: Int = 0,
    val avgAiConfidence: Double = 0.0
)

data class StatsResponse(
    val kpis: StatsKpisDto
)

data class ApiErrorResponse(
    val error: String? = null,
    val fieldErrors: Map<String, String>? = null
)

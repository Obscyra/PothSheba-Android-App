package com.example.pothsheba.ui.screens.submit

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pothsheba.core.config.ApiConfig
import com.example.pothsheba.core.location.LocationHelper
import com.example.pothsheba.core.network.ApiResult
import com.example.pothsheba.core.util.ImageUtils
import com.example.pothsheba.data.model.AnalyzeImageResponse
import com.example.pothsheba.data.model.CreateReportRequest
import com.example.pothsheba.data.model.CreateReportResponse
import com.example.pothsheba.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SubmitReportUiState(
    val description: String = "",
    val aiPreview: AnalyzeImageResponse? = null,
    val isAnalyzingAi: Boolean = false,
    val aiDraftText: String? = null,
    val aiDeclinedMessage: String? = null,
    val aiErrorMessage: String? = null,
    val hasUserEditedDescription: Boolean = false,
    val selectedImageUri: Uri? = null,
    val pendingCameraUriString: String? = null,
    val compressedBase64: String? = null,
    val isCompressingImage: Boolean = false,
    val latitude: Double = ApiConfig.DHAKA_DEFAULT_LAT,
    val longitude: Double = ApiConfig.DHAKA_DEFAULT_LNG,
    val isGpsFallback: Boolean = true,
    val isDetectingLocation: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val submitError: String? = null,
    val isSubmitting: Boolean = false,
    val confirmation: CreateReportResponse? = null
)

class SubmitReportViewModel(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitReportUiState())
    val uiState: StateFlow<SubmitReportUiState> = _uiState.asStateFlow()

    private var imageProcessingJob: Job? = null
    private var aiAnalysisJob: Job? = null

    fun setDescription(text: String) {
        _uiState.update { state ->
            val updatedErrors = state.fieldErrors.toMutableMap().apply { remove("description") }
            state.copy(
                description = text,
                hasUserEditedDescription = text.isNotBlank() && text != state.aiDraftText,
                fieldErrors = updatedErrors,
                submitError = null
            )
        }
    }

    fun applyAiDraft() {
        _uiState.update { state ->
            val draft = state.aiDraftText ?: return@update state
            val updatedErrors = state.fieldErrors.toMutableMap().apply { remove("description") }
            state.copy(
                description = draft,
                hasUserEditedDescription = false,
                fieldErrors = updatedErrors,
                submitError = null
            )
        }
    }

    fun setPinLocation(lat: Double, lng: Double) {
        _uiState.update { state ->
            val updatedErrors = state.fieldErrors.toMutableMap().apply { remove("location") }
            state.copy(
                latitude = lat,
                longitude = lng,
                isGpsFallback = false,
                fieldErrors = updatedErrors
            )
        }
    }

    fun detectLocation(context: Context, hasPermission: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingLocation = true) }
            val point = LocationHelper.getCurrentOrFallbackLocation(context, hasPermission)
            _uiState.update {
                it.copy(
                    latitude = point.latitude,
                    longitude = point.longitude,
                    isGpsFallback = point.isFallback,
                    isDetectingLocation = false
                )
            }
        }
    }

    fun setPendingCameraUri(uri: Uri?) {
        _uiState.update { it.copy(pendingCameraUriString = uri?.toString()) }
    }

    fun setImageError(message: String) {
        _uiState.update { state ->
            val errors = state.fieldErrors.toMutableMap().apply { put("image", message) }
            state.copy(
                isCompressingImage = false,
                fieldErrors = errors
            )
        }
    }

    fun onImageSelected(context: Context, uri: Uri) {
        imageProcessingJob?.cancel()
        aiAnalysisJob?.cancel()
        imageProcessingJob = viewModelScope.launch {
            _uiState.update { state ->
                val updatedErrors = state.fieldErrors.toMutableMap().apply { remove("image") }
                state.copy(
                    selectedImageUri = uri,
                    pendingCameraUriString = null,
                    isCompressingImage = true,
                    compressedBase64 = null,
                    aiPreview = null,
                    aiDraftText = null,
                    aiDeclinedMessage = null,
                    aiErrorMessage = null,
                    isAnalyzingAi = false,
                    fieldErrors = updatedErrors,
                    submitError = null
                )
            }

            val result = ImageUtils.compressUriToBase64DataUri(context, uri)
            result.fold(
                onSuccess = { base64 ->
                    _uiState.update {
                        it.copy(
                            isCompressingImage = false,
                            compressedBase64 = base64
                        )
                    }
                    aiAnalysisJob?.cancel()
                    aiAnalysisJob = viewModelScope.launch {
                        runAiAnalysis(base64)
                    }
                },
                onFailure = { err ->
                    _uiState.update { state ->
                        val errors = state.fieldErrors.toMutableMap()
                        errors["image"] = err.message ?: "Failed to process selected photo."
                        state.copy(
                            isCompressingImage = false,
                            selectedImageUri = null,
                            compressedBase64 = null,
                            fieldErrors = errors
                        )
                    }
                }
            )
        }
    }

    fun reanalyzePhoto() {
        val state = _uiState.value
        val base64 = state.compressedBase64 ?: return
        val hint = state.description.takeIf { state.hasUserEditedDescription && it.isNotBlank() }
        aiAnalysisJob?.cancel()
        aiAnalysisJob = viewModelScope.launch {
            runAiAnalysis(base64, descriptionHint = hint)
        }
    }

    private suspend fun runAiAnalysis(
        base64: String,
        descriptionHint: String? = null
    ) {
        _uiState.update {
            it.copy(
                isAnalyzingAi = true,
                aiDeclinedMessage = null,
                aiErrorMessage = null
            )
        }

        when (val res = reportRepository.analyzeIssueImage(base64, descriptionHint)) {
            is ApiResult.Success -> {
                val isDeclined = res.data.declined ||
                    !res.data.isValidIssue ||
                    res.data.estimatedSeverity == null ||
                    res.data.predictedCategory.equals("None", ignoreCase = true)

                if (isDeclined) {
                    val declinedMsg = res.data.warning?.takeIf { it.isNotBlank() }
                        ?: res.data.rejectionReason?.takeIf { it.isNotBlank() }
                        ?: res.data.reasoning.takeIf { it.isNotBlank() }
                        ?: "No road or civic issue was detected in this photo."
                    _uiState.update { state ->
                        if (state.compressedBase64 != base64) return@update state
                        state.copy(
                            isAnalyzingAi = false,
                            aiPreview = null,
                            aiDraftText = null,
                            aiDeclinedMessage = declinedMsg,
                            aiErrorMessage = null,
                            description = if (state.hasUserEditedDescription) state.description else ""
                        )
                    }
                    return
                }

                val cleanedDraft = cleanAiReasoning(
                    reasoning = res.data.reasoning,
                    category = res.data.predictedCategory
                )
                _uiState.update { state ->
                    if (state.compressedBase64 != base64) return@update state
                    val shouldAutoFill = !state.hasUserEditedDescription || state.description.isBlank()
                    val updatedErrors = if (shouldAutoFill) {
                        state.fieldErrors.toMutableMap().apply { remove("description") }
                    } else {
                        state.fieldErrors
                    }
                    state.copy(
                        isAnalyzingAi = false,
                        aiPreview = res.data,
                        aiDraftText = cleanedDraft,
                        aiDeclinedMessage = null,
                        aiErrorMessage = null,
                        description = if (shouldAutoFill) cleanedDraft else state.description,
                        hasUserEditedDescription = !shouldAutoFill,
                        fieldErrors = updatedErrors
                    )
                }
            }
            is ApiResult.Error -> {
                _uiState.update { state ->
                    if (state.compressedBase64 != base64) return@update state
                    state.copy(
                        isAnalyzingAi = false,
                        aiErrorMessage = res.message
                    )
                }
            }
        }
    }

    private fun cleanAiReasoning(reasoning: String, category: String): String {
        val stripped = reasoning
            .replace(Regex("""\s*\(Fallback Vision Analyzer[^)]*\)\s*$"""), "")
            .trim()
        return stripped.ifBlank {
            "Detected $category from road evidence photo."
        }
    }

    fun clearImage() {
        imageProcessingJob?.cancel()
        aiAnalysisJob?.cancel()
        _uiState.update { state ->
            state.copy(
                selectedImageUri = null,
                compressedBase64 = null,
                pendingCameraUriString = null,
                isCompressingImage = false,
                isAnalyzingAi = false,
                aiPreview = null,
                aiDraftText = null,
                aiDeclinedMessage = null,
                aiErrorMessage = null,
                description = if (state.hasUserEditedDescription) state.description else ""
            )
        }
    }

    fun submitReport() {
        val state = _uiState.value
        if (state.isSubmitting || state.isCompressingImage) return

        val errors = mutableMapOf<String, String>()

        if (state.compressedBase64.isNullOrBlank()) {
            errors["image"] = "Please capture or select an evidence photo."
        }
        if (state.description.trim().length < 5) {
            errors["description"] = "Please enter at least 5 characters describing the issue."
        }
        if (!state.latitude.isFinite() || state.latitude !in -90.0..90.0 ||
            !state.longitude.isFinite() || state.longitude !in -180.0..180.0
        ) {
            errors["location"] = "Valid map coordinates are required."
        }

        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, submitError = null) }
            return
        }

        val hadPendingAnalysis = state.isAnalyzingAi
        if (hadPendingAnalysis) {
            aiAnalysisJob?.cancel()
        }
        val verifiedAnalysisToken = if (!hadPendingAnalysis) {
            state.aiPreview?.analysisToken
        } else {
            null
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    isAnalyzingAi = false,
                    aiPreview = if (hadPendingAnalysis) null else it.aiPreview,
                    submitError = null,
                    fieldErrors = emptyMap()
                )
            }

            val request = CreateReportRequest(
                description = state.description.trim(),
                latitude = state.latitude,
                longitude = state.longitude,
                areaId = null,
                reportType = null,
                category = "auto",
                severity = "auto",
                mediaType = "image",
                imageBase64 = state.compressedBase64!!,
                analysisToken = verifiedAnalysisToken
            )

            when (val res = reportRepository.createReport(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            confirmation = res.data
                        )
                    }
                }
                is ApiResult.Error -> {
                    val isAiDeclined422 = res.statusCode == 422 && res.fieldErrors.containsKey("image")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = res.message,
                            fieldErrors = res.fieldErrors,
                            aiPreview = if (isAiDeclined422) null else it.aiPreview,
                            aiDraftText = if (isAiDeclined422) null else it.aiDraftText,
                            aiDeclinedMessage = if (isAiDeclined422) {
                                res.fieldErrors["image"] ?: res.message
                            } else {
                                it.aiDeclinedMessage
                            }
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val reportRepository: ReportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SubmitReportViewModel(reportRepository) as T
        }
    }
}

package com.example.pothsheba.core.config

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URI

object ApiConfig {
    const val DEFAULT_BASE_URL = "https://pothsheba.vercel.app/"

    const val DHAKA_DEFAULT_LAT = 23.8103
    const val DHAKA_DEFAULT_LNG = 90.4125

    val ALLOWED_CATEGORIES = listOf(
        "Pothole",
        "Damaged Road",
        "Garbage",
        "Illegal Dumping",
        "Road Accident",
        "Waterlogging",
        "Road Hazard"
    )

    @Volatile
    var currentBaseUrl: String = DEFAULT_BASE_URL
        private set

    private val _baseUrlVersion = MutableStateFlow(0)
    val baseUrlVersion: StateFlow<Int> = _baseUrlVersion.asStateFlow()

    fun updateBaseUrl(rawUrl: String) {
        val normalized = normalizeBaseUrl(rawUrl)
        val changed = normalized != currentBaseUrl
        currentBaseUrl = normalized
        if (changed) {
            _baseUrlVersion.update { it + 1 }
        }
    }

    fun notifyBaseUrlApplied() {
        _baseUrlVersion.update { it + 1 }
    }

    fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return DEFAULT_BASE_URL

        val withScheme = if (
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            trimmed
        } else {
            val hostPart = trimmed.substringBefore('/').substringBefore(':').lowercase()
            val isLocalOrLan = isLocalOrLanHost(hostPart)
            if (isLocalOrLan) "http://$trimmed" else "https://$trimmed"
        }

        // Strip trailing /api if user pasted an API root path
        val cleaned = withScheme.trimEnd('/').let { url ->
            if (url.endsWith("/api", ignoreCase = true)) {
                url.dropLast(4)
            } else {
                url
            }
        }

        val validated = runCatching { URI(cleaned) }.getOrNull()
        if (validated == null || validated.host.isNullOrBlank()) {
            return DEFAULT_BASE_URL
        }

        return "$cleaned/"
    }

    private fun isLocalOrLanHost(host: String): Boolean {
        if (host.isBlank()) return false
        if (host == "localhost" || host == "127.0.0.1" || host == "10.0.2.2" || host == "10.0.3.2") {
            return true
        }
        if (host.endsWith(".local") || host.endsWith(".internal")) {
            return true
        }
        if (host.startsWith("192.168.") || host.startsWith("10.")) {
            return true
        }
        if (host.startsWith("172.")) {
            val secondOctet = host.removePrefix("172.").substringBefore('.').toIntOrNull()
            if (secondOctet != null && secondOctet in 16..31) return true
        }
        return false
    }
}

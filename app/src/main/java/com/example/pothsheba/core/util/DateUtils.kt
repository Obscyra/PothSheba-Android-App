package com.example.pothsheba.core.util

import com.example.pothsheba.core.storage.AppLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {

    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX"
    )

    private val threadIsoParsers = object : ThreadLocal<List<SimpleDateFormat>>() {
        override fun initialValue(): List<SimpleDateFormat> {
            val utc = TimeZone.getTimeZone("UTC")
            return isoFormats.map { pattern ->
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = utc
                }
            }
        }
    }

    private val threadDateEn = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d, yyyy", Locale.US)
    }

    private val threadDateBn = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d, yyyy", Locale.forLanguageTag("bn"))
    }

    private val threadDateTimeEn = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.US)
    }

    private val threadDateTimeBn = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.forLanguageTag("bn"))
    }

    fun parseIsoUtc(isoString: String?): Date? {
        if (isoString.isNullOrBlank()) return null
        val parsers = threadIsoParsers.get() ?: return null
        for (sdf in parsers) {
            try {
                val parsed = sdf.parse(isoString)
                if (parsed != null) return parsed
            } catch (_: Exception) {
            }
        }
        return null
    }

    fun formatRelativeTime(isoString: String?, language: AppLanguage = AppLanguage.ENGLISH): String {
        val date = parseIsoUtc(isoString) ?: return when (language) {
            AppLanguage.ENGLISH -> "Recently"
            AppLanguage.BENGALI -> "সম্প্রতি"
        }
        val nowMs = System.currentTimeMillis()
        val diffMs = (nowMs - date.time).coerceAtLeast(0L)
        val diffMins = diffMs / 60_000L
        if (diffMins < 1L) {
            return when (language) {
                AppLanguage.ENGLISH -> "Just now"
                AppLanguage.BENGALI -> "এইমাত্র"
            }
        }
        if (diffMins < 60L) {
            return when (language) {
                AppLanguage.ENGLISH -> "${diffMins}m ago"
                AppLanguage.BENGALI -> "${diffMins} মি. আগে"
            }
        }
        val diffHours = diffMins / 60L
        if (diffHours < 24L) {
            return when (language) {
                AppLanguage.ENGLISH -> "${diffHours}h ago"
                AppLanguage.BENGALI -> "${diffHours} ঘ. আগে"
            }
        }
        val diffDays = diffHours / 24L
        if (diffDays < 7L) {
            return when (language) {
                AppLanguage.ENGLISH -> "${diffDays}d ago"
                AppLanguage.BENGALI -> "${diffDays} দিন আগে"
            }
        }
        val formatter = if (language == AppLanguage.BENGALI) threadDateBn.get() else threadDateEn.get()
        return formatter?.format(date) ?: ""
    }

    fun formatDateTime(isoString: String?, language: AppLanguage = AppLanguage.ENGLISH): String {
        val date = parseIsoUtc(isoString) ?: return isoString ?: "—"
        val formatter = if (language == AppLanguage.BENGALI) threadDateTimeBn.get() else threadDateTimeEn.get()
        return formatter?.format(date) ?: (isoString ?: "—")
    }
}

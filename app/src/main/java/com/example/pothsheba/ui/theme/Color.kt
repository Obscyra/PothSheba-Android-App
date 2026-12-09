package com.example.pothsheba.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Civic Slate & Brand Blue Material 3 Tonal Block System (Borderless)
val CivicNavy = Color(0xFF0F172A)
val BrandBlueDeep = Color(0xFF142766)
val BrandBlue = Color(0xFF2F54EB)
val BrandBlueDark = Color(0xFF2442C4)
val BrandBlueContainer = Color(0xFFDCE4FF)

val CanvasBackground = Color(0xFFEAF0F6)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceBlock = Color(0xFFDCE5EF)
val SurfaceSubtle = Color(0xFFF1F5F9)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF526277)
val TextMuted = Color(0xFF8393A7)

// Severity Semantic Colors
val SeverityLow = Color(0xFF059669)
val SeverityLowContainer = Color(0xFFD1FAE5)

val SeverityMedium = Color(0xFFD97706)
val SeverityMediumContainer = Color(0xFFFEF3C7)

val SeverityHigh = Color(0xFFEA580C)
val SeverityHighContainer = Color(0xFFFFEDD5)

val SeverityCritical = Color(0xFFDC2626)
val SeverityCriticalContainer = Color(0xFFFEE2E2)

// Status Badges
val StatusPending = Color(0xFFD97706)
val StatusPendingContainer = Color(0xFFFEF3C7)

val StatusInReview = Color(0xFF2563EB)
val StatusInReviewContainer = Color(0xFFDBEAFE)

val StatusResolved = Color(0xFF059669)
val StatusResolvedContainer = Color(0xFFD1FAE5)

val StatusRejected = Color(0xFFDC2626)
val StatusRejectedContainer = Color(0xFFFEE2E2)

@Immutable
data class PothShebaColors(
    val isDark: Boolean,
    val canvasBackground: Color,
    val surfaceCard: Color,
    val surfaceBlock: Color,
    val surfaceSubtle: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentPrimary: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val headerAccent: Color,
    val severityLow: Color,
    val severityLowContainer: Color,
    val severityMedium: Color,
    val severityMediumContainer: Color,
    val severityHigh: Color,
    val severityHighContainer: Color,
    val severityCritical: Color,
    val severityCriticalContainer: Color,
    val statusPending: Color,
    val statusPendingContainer: Color,
    val statusInReview: Color,
    val statusInReviewContainer: Color,
    val statusResolved: Color,
    val statusResolvedContainer: Color,
    val statusRejected: Color,
    val statusRejectedContainer: Color,
    val weatherCardBackground: Color,
    val weatherCardSubtle: Color
)

val LightPothShebaColors = PothShebaColors(
    isDark = false,
    canvasBackground = CanvasBackground,
    surfaceCard = SurfaceWhite,
    surfaceBlock = SurfaceBlock,
    surfaceSubtle = SurfaceSubtle,
    textPrimary = TextPrimary,
    textSecondary = TextSecondary,
    textMuted = TextMuted,
    accentPrimary = BrandBlue,
    accentContainer = BrandBlueContainer,
    onAccentContainer = BrandBlueDeep,
    headerAccent = CivicNavy,
    severityLow = SeverityLow,
    severityLowContainer = SeverityLowContainer,
    severityMedium = SeverityMedium,
    severityMediumContainer = SeverityMediumContainer,
    severityHigh = SeverityHigh,
    severityHighContainer = SeverityHighContainer,
    severityCritical = SeverityCritical,
    severityCriticalContainer = SeverityCriticalContainer,
    statusPending = StatusPending,
    statusPendingContainer = StatusPendingContainer,
    statusInReview = StatusInReview,
    statusInReviewContainer = StatusInReviewContainer,
    statusResolved = StatusResolved,
    statusResolvedContainer = StatusResolvedContainer,
    statusRejected = StatusRejected,
    statusRejectedContainer = StatusRejectedContainer,
    weatherCardBackground = CivicNavy,
    weatherCardSubtle = Color(0xFF1E293B)
)

val DarkPothShebaColors = PothShebaColors(
    isDark = true,
    canvasBackground = Color(0xFF0B1433),
    surfaceCard = Color(0xFF16224A),
    surfaceBlock = Color(0xFF1F2E5E),
    surfaceSubtle = Color(0xFF253668),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFFAAB8E0),
    textMuted = Color(0xFF7F8FBC),
    accentPrimary = Color(0xFF5B82FF),
    accentContainer = Color(0xFF2A4396),
    onAccentContainer = Color(0xFFDCE4FF),
    headerAccent = Color(0xFFE2E8F0),
    severityLow = Color(0xFF34D399),
    severityLowContainer = Color(0xFF064E3B),
    severityMedium = Color(0xFFFBBF24),
    severityMediumContainer = Color(0xFF451A03),
    severityHigh = Color(0xFFFB923C),
    severityHighContainer = Color(0xFF431407),
    severityCritical = Color(0xFFF87171),
    severityCriticalContainer = Color(0xFF450A0A),
    statusPending = Color(0xFFFBBF24),
    statusPendingContainer = Color(0xFF451A03),
    statusInReview = Color(0xFF60A5FA),
    statusInReviewContainer = Color(0xFF172554),
    statusResolved = Color(0xFF34D399),
    statusResolvedContainer = Color(0xFF064E3B),
    statusRejected = Color(0xFFF87171),
    statusRejectedContainer = Color(0xFF450A0A),
    weatherCardBackground = Color(0xFF121D42),
    weatherCardSubtle = Color(0xFF1F2E5E)
)

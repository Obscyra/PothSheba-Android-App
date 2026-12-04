package com.example.pothsheba.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Civic Slate & Emerald Material 3 Tonal Block System (Borderless)
val CivicNavy = Color(0xFF0F172A)
val CivicSlateEmerald = Color(0xFF0A362A)
val SignalEmerald = Color(0xFF059669)
val SignalEmeraldDark = Color(0xFF047857)
val SignalEmeraldContainer = Color(0xFFC6F6DF)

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
    accentPrimary = SignalEmerald,
    accentContainer = SignalEmeraldContainer,
    onAccentContainer = CivicSlateEmerald,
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
    canvasBackground = Color(0xFF070B14),
    surfaceCard = Color(0xFF131D31),
    surfaceBlock = Color(0xFF1B2842),
    surfaceSubtle = Color(0xFF1F2E4A),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF9FB0C7),
    textMuted = Color(0xFF6B7D96),
    accentPrimary = Color(0xFF10B981),
    accentContainer = Color(0xFF064E3B),
    onAccentContainer = Color(0xFFA7F3D0),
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
    weatherCardBackground = Color(0xFF10192B),
    weatherCardSubtle = Color(0xFF1A2742)
)

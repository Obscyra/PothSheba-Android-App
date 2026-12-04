package com.example.pothsheba.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.pothsheba.core.storage.AppLanguage
import com.example.pothsheba.core.storage.ThemeMode

private val PothShebaLightColorScheme = lightColorScheme(
    primary = SignalEmerald,
    onPrimary = Color.White,
    primaryContainer = SignalEmeraldContainer,
    onPrimaryContainer = CivicSlateEmerald,
    secondary = CivicNavy,
    onSecondary = Color.White,
    secondaryContainer = SurfaceBlock,
    onSecondaryContainer = CivicNavy,
    tertiary = StatusInReview,
    onTertiary = Color.White,
    background = CanvasBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = SurfaceSubtle,
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = SurfaceBlock,
    surfaceContainerHighest = SurfaceBlock,
    outline = Color.Transparent,
    outlineVariant = Color.Transparent,
    error = StatusRejected,
    onError = Color.White,
    errorContainer = StatusRejectedContainer,
    onErrorContainer = StatusRejected
)

private val PothShebaDarkColorScheme = darkColorScheme(
    primary = Color(0xFF10B981),
    onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF9FB0C7),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1B2842),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color(0xFF0F172A),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131D31),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1F2E4A),
    onSurfaceVariant = Color(0xFF9FB0C7),
    surfaceContainerLowest = Color(0xFF0E1626),
    surfaceContainerLow = Color(0xFF131D31),
    surfaceContainer = Color(0xFF17233B),
    surfaceContainerHigh = Color(0xFF1B2842),
    surfaceContainerHighest = Color(0xFF233352),
    outline = Color.Transparent,
    outlineVariant = Color.Transparent,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val PothShebaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalPothShebaColors = staticCompositionLocalOf { LightPothShebaColors }

object PothShebaTheme {
    val colors: PothShebaColors
        @Composable get() = LocalPothShebaColors.current

    val strings: AppStrings
        @Composable get() = LocalAppStrings.current
}

@Composable
fun PothShebaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    appLanguage: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) PothShebaDarkColorScheme else PothShebaLightColorScheme
    val extendedColors = if (isDark) DarkPothShebaColors else LightPothShebaColors
    val strings = when (appLanguage) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.BENGALI -> BengaliStrings
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalPothShebaColors provides extendedColors,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PothShebaTypography,
            shapes = PothShebaShapes,
            content = content
        )
    }
}

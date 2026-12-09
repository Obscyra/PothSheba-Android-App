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
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueContainer,
    onPrimaryContainer = BrandBlueDeep,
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
    primary = Color(0xFF5B82FF),
    onPrimary = Color(0xFF07112B),
    primaryContainer = Color(0xFF2A4396),
    onPrimaryContainer = Color(0xFFDCE4FF),
    secondary = Color(0xFFAAB8E0),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1F2E5E),
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFF60A5FA),
    onTertiary = Color(0xFF0F172A),
    background = Color(0xFF0B1433),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF16224A),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF253668),
    onSurfaceVariant = Color(0xFFAAB8E0),
    surfaceContainerLowest = Color(0xFF101A3D),
    surfaceContainerLow = Color(0xFF16224A),
    surfaceContainer = Color(0xFF1A2752),
    surfaceContainerHigh = Color(0xFF1F2E5E),
    surfaceContainerHighest = Color(0xFF2B3D73),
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

package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.AppThemeMode

@Immutable
data class DSExtendedColors(
    val goldAccent: Color,
    val chartBackground: Color,
    val chartBorder: Color,
    val chartHouseNumber: Color,
    val chartPlanetText: Color,
    val chartRetroText: Color,
    val cardBorder: Color,
    val auspicious: Color,
    val auspiciousContainer: Color,
    val challenging: Color,
    val challengingContainer: Color,
    val isDark: Boolean
)

val LocalDSColors = staticCompositionLocalOf {
    DSExtendedColors(
        goldAccent = TempleGold,
        chartBackground = Color(0xFFFFF4E2),
        chartBorder = Color(0xFFB36B1D),
        chartHouseNumber = Color(0xFF9E5A14),
        chartPlanetText = Color(0xFF3E1908),
        chartRetroText = Color(0xFFB42318),
        cardBorder = SaffronOutline,
        auspicious = AuspiciousGreen,
        auspiciousContainer = AuspiciousGreenSoft,
        challenging = ChallengingCrimson,
        challengingContainer = ChallengingCrimsonSoft,
        isDark = false
    )
}

private val SaffronColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = SaffronOnPrimary,
    primaryContainer = SaffronPrimaryContainer,
    onPrimaryContainer = SaffronOnPrimaryContainer,
    secondary = SaffronSecondary,
    onSecondary = SaffronOnSecondary,
    secondaryContainer = SaffronSecondaryContainer,
    onSecondaryContainer = SaffronOnSecondaryContainer,
    tertiary = SaffronTertiary,
    background = SaffronBackground,
    onBackground = SaffronOnSurface,
    surface = SaffronSurface,
    onSurface = SaffronOnSurface,
    surfaceVariant = SaffronSurfaceVariant,
    onSurfaceVariant = SaffronOnSurfaceVariant,
    outline = SaffronOutline
)

private val ModernColorScheme = lightColorScheme(
    primary = ModernPrimary,
    onPrimary = ModernOnPrimary,
    primaryContainer = ModernPrimaryContainer,
    onPrimaryContainer = ModernOnPrimaryContainer,
    secondary = ModernSecondary,
    onSecondary = ModernOnSecondary,
    secondaryContainer = ModernSecondaryContainer,
    onSecondaryContainer = ModernOnSecondaryContainer,
    tertiary = TempleGold,
    background = ModernBackground,
    onBackground = ModernOnSurface,
    surface = ModernSurface,
    onSurface = ModernOnSurface,
    surfaceVariant = ModernSurfaceVariant,
    onSurfaceVariant = ModernOnSurfaceVariant,
    outline = ModernOutline
)

private val MidnightColorScheme = darkColorScheme(
    primary = MidnightPrimary,
    onPrimary = MidnightOnPrimary,
    primaryContainer = MidnightPrimaryContainer,
    onPrimaryContainer = MidnightOnPrimaryContainer,
    secondary = MidnightSecondary,
    onSecondary = MidnightOnSecondary,
    secondaryContainer = MidnightSecondaryContainer,
    onSecondaryContainer = MidnightOnSecondaryContainer,
    tertiary = TempleGold,
    background = MidnightBackground,
    onBackground = MidnightOnSurface,
    surface = MidnightSurface,
    onSurface = MidnightOnSurface,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MidnightOnSurfaceVariant,
    outline = MidnightOutline
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DSKundliTheme(
    themeMode: AppThemeMode = AppThemeMode.SAFFRON_LIGHT,
    largeFontMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.SAFFRON_LIGHT -> SaffronColorScheme
        AppThemeMode.CLEAN_LIGHT -> ModernColorScheme
        AppThemeMode.MIDNIGHT_DARK -> MidnightColorScheme
    }

    val extended = when (themeMode) {
        AppThemeMode.SAFFRON_LIGHT -> DSExtendedColors(
            goldAccent = Color(0xFFC48A18),
            chartBackground = Color(0xFFFFF3DE),
            chartBorder = Color(0xFFB8621B),
            chartHouseNumber = Color(0xFFA05212),
            chartPlanetText = Color(0xFF3E1807),
            chartRetroText = Color(0xFFB42318),
            cardBorder = SaffronOutline,
            auspicious = AuspiciousGreen,
            auspiciousContainer = AuspiciousGreenSoft,
            challenging = ChallengingCrimson,
            challengingContainer = ChallengingCrimsonSoft,
            isDark = false
        )
        AppThemeMode.CLEAN_LIGHT -> DSExtendedColors(
            goldAccent = Color(0xFFD48814),
            chartBackground = Color(0xFFFAFBFD),
            chartBorder = Color(0xFF2D4B7A),
            chartHouseNumber = Color(0xFF5C6F8C),
            chartPlanetText = Color(0xFF102038),
            chartRetroText = Color(0xFFC4320A),
            cardBorder = ModernOutline,
            auspicious = AuspiciousGreen,
            auspiciousContainer = AuspiciousGreenSoft,
            challenging = ChallengingCrimson,
            challengingContainer = ChallengingCrimsonSoft,
            isDark = false
        )
        AppThemeMode.MIDNIGHT_DARK -> DSExtendedColors(
            goldAccent = Color(0xFFF0B44C),
            chartBackground = Color(0xFF111827),
            chartBorder = Color(0xFFD69F3E),
            chartHouseNumber = Color(0xFF9EA6B8),
            chartPlanetText = Color(0xFFF7EEDB),
            chartRetroText = Color(0xFFFF8A65),
            cardBorder = MidnightOutline,
            auspicious = Color(0xFF4ADE80),
            auspiciousContainer = Color(0xFF0F2D1E),
            challenging = Color(0xFFF97066),
            challengingContainer = Color(0xFF381614),
            isDark = true
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !extended.isDark
                isAppearanceLightNavigationBars = !extended.isDark
            }
        }
    }

    val scaledTypography = if (largeFontMode) {
        val f = 1.15f
        Typography.copy(
            displayLarge = Typography.displayLarge.copy(fontSize = Typography.displayLarge.fontSize * f, lineHeight = Typography.displayLarge.lineHeight * f),
            headlineLarge = Typography.headlineLarge.copy(fontSize = Typography.headlineLarge.fontSize * f, lineHeight = Typography.headlineLarge.lineHeight * f),
            headlineMedium = Typography.headlineMedium.copy(fontSize = Typography.headlineMedium.fontSize * f, lineHeight = Typography.headlineMedium.lineHeight * f),
            titleLarge = Typography.titleLarge.copy(fontSize = Typography.titleLarge.fontSize * f, lineHeight = Typography.titleLarge.lineHeight * f),
            titleMedium = Typography.titleMedium.copy(fontSize = Typography.titleMedium.fontSize * f, lineHeight = Typography.titleMedium.lineHeight * f),
            titleSmall = Typography.titleSmall.copy(fontSize = Typography.titleSmall.fontSize * f, lineHeight = Typography.titleSmall.lineHeight * f),
            bodyLarge = Typography.bodyLarge.copy(fontSize = Typography.bodyLarge.fontSize * f, lineHeight = Typography.bodyLarge.lineHeight * f),
            bodyMedium = Typography.bodyMedium.copy(fontSize = Typography.bodyMedium.fontSize * f, lineHeight = Typography.bodyMedium.lineHeight * f),
            bodySmall = Typography.bodySmall.copy(fontSize = Typography.bodySmall.fontSize * f, lineHeight = Typography.bodySmall.lineHeight * f),
            labelLarge = Typography.labelLarge.copy(fontSize = Typography.labelLarge.fontSize * f, lineHeight = Typography.labelLarge.lineHeight * f),
            labelMedium = Typography.labelMedium.copy(fontSize = Typography.labelMedium.fontSize * f, lineHeight = Typography.labelMedium.lineHeight * f),
            labelSmall = Typography.labelSmall.copy(fontSize = Typography.labelSmall.fontSize * f, lineHeight = Typography.labelSmall.lineHeight * f)
        )
    } else Typography

    CompositionLocalProvider(LocalDSColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

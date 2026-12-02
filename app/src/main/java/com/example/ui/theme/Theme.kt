package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.ThemeMode

private val NoorLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = WarmGold,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = SageTeal,
    onTertiary = Color.White,
    tertiaryContainer = SageContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = IvoryBackground,
    onBackground = InkDark,
    surface = IvorySurface,
    onSurface = InkDark,
    surfaceVariant = IvorySurfaceLow,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurfaceLow,
    surfaceContainerHigh = IvorySurfaceHigh,
    outline = OutlineLight,
    outlineVariant = OutlineLight.copy(alpha = 0.6f),
    error = ErrorLight
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = SoftMint,
    onPrimary = OnSoftMint,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = MutedGold,
    onSecondary = OnMutedGold,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = SoftTealDark,
    onTertiary = OnSoftMint,
    tertiaryContainer = MidnightSurfaceHigh,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = MidnightSlate,
    onBackground = InkLight,
    surface = MidnightSurface,
    onSurface = InkLight,
    surfaceVariant = MidnightSurfaceLow,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = MidnightSlate,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceLow,
    surfaceContainerHigh = MidnightSurfaceHigh,
    outline = OutlineDark,
    outlineVariant = OutlineDark.copy(alpha = 0.6f),
    error = ErrorDark
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

data class NoorExtendedColors(
    val goldAccent: Color,
    val goldSubtleBg: Color,
    val emeraldBannerStart: Color,
    val emeraldBannerEnd: Color,
    val isDark: Boolean
)

val LocalNoorColors = staticCompositionLocalOf {
    NoorExtendedColors(
        goldAccent = WarmGold,
        goldSubtleBg = GoldContainerLight,
        emeraldBannerStart = DeepEmerald,
        emeraldBannerEnd = Color(0xFF0A3822),
        isDark = false
    )
}

@Composable
fun NoorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.AR,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (useDark) NoorDarkColorScheme else NoorLightColorScheme
    val extended = if (useDark) {
        NoorExtendedColors(
            goldAccent = MutedGold,
            goldSubtleBg = GoldContainerDark,
            emeraldBannerStart = Color(0xFF133A29),
            emeraldBannerEnd = Color(0xFF0B1F16),
            isDark = true
        )
    } else {
        NoorExtendedColors(
            goldAccent = WarmGold,
            goldSubtleBg = GoldContainerLight,
            emeraldBannerStart = DeepEmerald,
            emeraldBannerEnd = Color(0xFF093621),
            isDark = false
        )
    }

    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings: AppStrings = stringsFor(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppStrings provides strings,
        LocalNoorColors provides extended
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isArabic = language == AppLanguage.AR),
            shapes = NoorShapes,
            content = content
        )
    }
}

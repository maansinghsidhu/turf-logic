package com.northfield.turflogic.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.northfield.turflogic.data.local.ThemePreference

data class TurfExtendedPalette(
    val harvestBrass: Color,
    val onHarvestBrass: Color,
    val soilPrimeTeal: Color,
    val warningAmber: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val dangerRed: Color,
    val dialTrack: Color,
)

val LocalTurfPalette = staticCompositionLocalOf {
    TurfExtendedPalette(
        harvestBrass = Color(0xFFC68B2C),
        onHarvestBrass = Color(0xFF1A1405),
        soilPrimeTeal = Color(0xFF2D6A74),
        warningAmber = Color(0xFF9A5B00),
        warningContainer = Color(0xFFF6E3BA),
        onWarningContainer = Color(0xFF362100),
        dangerRed = Color(0xFFB3261E),
        dialTrack = Color(0xFFD5E2D0),
    )
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF2B7A3E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC7ECD0),
    onPrimaryContainer = Color(0xFF0D3318),
    secondary = Color(0xFF8A5A09),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF6E3BA),
    onSecondaryContainer = Color(0xFF321E00),
    tertiary = Color(0xFF2D6A74),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC7EAEF),
    onTertiaryContainer = Color(0xFF092F35),
    background = Color(0xFFF4F7F2),
    onBackground = Color(0xFF142117),
    surface = Color(0xFFF4F7F2),
    onSurface = Color(0xFF142117),
    surfaceVariant = Color(0xFFE3ECE0),
    onSurfaceVariant = Color(0xFF3B5140),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF2E9),
    surfaceContainer = Color(0xFFE3ECE0),
    surfaceContainerHigh = Color(0xFFD7E4D3),
    outline = Color(0xFF6B806E),
    outlineVariant = Color(0xFFC0D0C1),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFCE8E6),
    onErrorContainer = Color(0xFF5F110B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6FD185),
    onPrimary = Color(0xFF072B12),
    primaryContainer = Color(0xFF164A25),
    onPrimaryContainer = Color(0xFFC7ECD0),
    secondary = Color(0xFFE3AD4F),
    onSecondary = Color(0xFF2D1B00),
    secondaryContainer = Color(0xFF4E3509),
    onSecondaryContainer = Color(0xFFFBE7C2),
    tertiary = Color(0xFF74C9D6),
    onTertiary = Color(0xFF062C32),
    tertiaryContainer = Color(0xFF16464F),
    onTertiaryContainer = Color(0xFFC7EAEF),
    background = Color(0xFF101913),
    onBackground = Color(0xFFE7F2E9),
    surface = Color(0xFF101913),
    onSurface = Color(0xFFE7F2E9),
    surfaceVariant = Color(0xFF1B2820),
    onSurfaceVariant = Color(0xFFAEC3B3),
    surfaceContainerLowest = Color(0xFF0B120E),
    surfaceContainerLow = Color(0xFF152019),
    surfaceContainer = Color(0xFF1B2820),
    surfaceContainerHigh = Color(0xFF233329),
    outline = Color(0xFF7C9281),
    outlineVariant = Color(0xFF2E4234),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF6B1E1A),
    onErrorContainer = Color(0xFFF9DEDC),
)

val TurfMonoStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontFeatureSettings = "tnum",
)

private val TurfTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
fun TurfLogicTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val extended = if (darkTheme) {
        TurfExtendedPalette(
            harvestBrass = Color(0xFFE3AD4F),
            onHarvestBrass = Color(0xFF2B1A00),
            soilPrimeTeal = Color(0xFF74C9D6),
            warningAmber = Color(0xFFE3AD4F),
            warningContainer = Color(0xFF4E3509),
            onWarningContainer = Color(0xFFFBE7C2),
            dangerRed = Color(0xFFF2B8B5),
            dialTrack = Color(0xFF283A2F),
        )
    } else {
        TurfExtendedPalette(
            harvestBrass = Color(0xFFC68B2C),
            onHarvestBrass = Color(0xFF1A1405),
            soilPrimeTeal = Color(0xFF2D6A74),
            warningAmber = Color(0xFF9A5B00),
            warningContainer = Color(0xFFF6E3BA),
            onWarningContainer = Color(0xFF362100),
            dangerRed = Color(0xFFB3261E),
            dialTrack = Color(0xFFD5E2D0),
        )
    }

    CompositionLocalProvider(LocalTurfPalette provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TurfTypography,
            content = content,
        )
    }
}

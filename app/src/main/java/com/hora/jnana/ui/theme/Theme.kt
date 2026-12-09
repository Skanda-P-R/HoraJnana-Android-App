package com.hora.jnana.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppTheme(val colorName: String, val mainColor: Color) {
    GREEN("green", Green40),
    PURPLE("purple", Purple40),
    YELLOW("yellow", Yellow40),
    BLUE("blue", Blue40),
    RED("red", Red40)
}

@Immutable
data class CelestialColors(
    val isDark: Boolean,
    val border: Color,
    val borderStrong: Color,
    val auspicious: Color,
    val auspiciousBg: Color,
    val warning: Color,
    val warningBg: Color,
    val dangerSoft: Color
)

val LocalCelestialColors = staticCompositionLocalOf {
    CelestialColors(
        isDark = false,
        border = LightBorder,
        borderStrong = LightBorderStrong,
        auspicious = AuspiciousLight,
        auspiciousBg = AuspiciousBgLight,
        warning = WarningLight,
        warningBg = WarningBgLight,
        dangerSoft = DangerSoftLight
    )
}

val HoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

// --- Light Color Schemes (Celestial Observatory UI) ---

private val GreenLightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCF2DE),
    onPrimaryContainer = Color(0xFF0B3B10),
    secondary = GreenGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5F3E6),
    onSecondaryContainer = Color(0xFF134418),
    tertiary = GreenPink40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC8E6C9),
    onTertiaryContainer = Color(0xFF00390A),
    background = Color(0xFFF4F7F4),
    onBackground = Color(0xFF141915),
    surface = Color.White,
    onSurface = Color(0xFF141915),
    surfaceVariant = Color(0xFFEAF0EA),
    onSurfaceVariant = Color(0xFF465248),
    outline = Color(0xFF727D73),
    outlineVariant = LightBorder,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val PurpleLightColorScheme = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECE4FF),
    onPrimaryContainer = Color(0xFF2A175E),
    secondary = PurpleGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEFEAF7),
    onSecondaryContainer = Color(0xFF352F44),
    tertiary = Pink40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    background = Color(0xFFF7F5FA),
    onBackground = Color(0xFF1B1820),
    surface = Color.White,
    onSurface = Color(0xFF1B1820),
    surfaceVariant = Color(0xFFEFEBF5),
    onSurfaceVariant = Color(0xFF4E4959),
    outline = Color(0xFF79747E),
    outlineVariant = LightBorder,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val YellowLightColorScheme = lightColorScheme(
    primary = Yellow40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF5C3400),
    secondary = YellowGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF6D8),
    onSecondaryContainer = Color(0xFF5C3400),
    tertiary = YellowPink40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFDE68A),
    onTertiaryContainer = Color(0xFF451A03),
    background = Color(0xFFFAF8F2),
    onBackground = Color(0xFF1D1A13),
    surface = Color.White,
    onSurface = Color(0xFF1D1A13),
    surfaceVariant = Color(0xFFF4EFE3),
    onSurfaceVariant = Color(0xFF5B5342),
    outline = Color(0xFF7B7669),
    outlineVariant = LightBorder,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val BlueLightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEFF),
    onPrimaryContainer = Color(0xFF003258),
    secondary = BlueGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6F2FD),
    onSecondaryContainer = Color(0xFF003258),
    tertiary = BluePink40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBBDEFB),
    onTertiaryContainer = Color(0xFF003258),
    background = Color(0xFFF4F7FA),
    onBackground = Color(0xFF15191E),
    surface = Color.White,
    onSurface = Color(0xFF15191E),
    surfaceVariant = Color(0xFFE9EFF6),
    onSurfaceVariant = Color(0xFF46515E),
    outline = Color(0xFF72777F),
    outlineVariant = LightBorder,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val RedLightColorScheme = lightColorScheme(
    primary = Red40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E1),
    onPrimaryContainer = Color(0xFF410002),
    secondary = RedGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF9E9E7),
    onSecondaryContainer = Color(0xFF410002),
    tertiary = RedPink40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDAD6),
    onTertiaryContainer = Color(0xFF410002),
    background = Color(0xFFFAF5F5),
    onBackground = Color(0xFF201818),
    surface = Color.White,
    onSurface = Color(0xFF201818),
    surfaceVariant = Color(0xFFF4EAE9),
    onSurfaceVariant = Color(0xFF5C4947),
    outline = Color(0xFF857371),
    outlineVariant = LightBorder,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

// --- Dark Color Schemes (Celestial Observatory UI) ---

private val GreenDarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF263628),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = GreenGrey80,
    onSecondary = Color(0xFF00390A),
    secondaryContainer = Color(0xFF1E2D20),
    onSecondaryContainer = Color(0xFFA5D6A7),
    tertiary = GreenPink80,
    onTertiary = Color(0xFF00390A),
    tertiaryContainer = Color(0xFF005313),
    onTertiaryContainer = Color(0xFFC8E6C9),
    background = Color(0xFF0D110E),
    onBackground = Color(0xFFE6ECE7),
    surface = Color(0xFF151A16),
    onSurface = Color(0xFFE6ECE7),
    surfaceVariant = Color(0xFF1E2520),
    onSurfaceVariant = Color(0xFFB3BEB5),
    outline = Color(0xFF647066),
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val PurpleDarkColorScheme = darkColorScheme(
    primary = Purple80,
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF353041),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = PurpleGrey80,
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF2C2935),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Pink80,
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF0F0E13),
    onBackground = Color(0xFFEAE6F0),
    surface = Color(0xFF17151D),
    onSurface = Color(0xFFEAE6F0),
    surfaceVariant = Color(0xFF221F2B),
    onSurfaceVariant = Color(0xFFBEB7CA),
    outline = Color(0xFF706B7A),
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val YellowDarkColorScheme = darkColorScheme(
    primary = Yellow80,
    onPrimary = Color(0xFF422C00),
    primaryContainer = Color(0xFF3E3315),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = YellowGrey80,
    onSecondary = Color(0xFF422C00),
    secondaryContainer = Color(0xFF353018),
    onSecondaryContainer = Color(0xFFFEF08A),
    tertiary = YellowPink80,
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = Color(0xFF5F4300),
    onTertiaryContainer = Color(0xFFFFE082),
    background = Color(0xFF11100C),
    onBackground = Color(0xFFEDE8DC),
    surface = Color(0xFF1A1812),
    onSurface = Color(0xFFEDE8DC),
    surfaceVariant = Color(0xFF252219),
    onSurfaceVariant = Color(0xFFC6BEAB),
    outline = Color(0xFF756E5E),
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Color(0xFF003258),
    primaryContainer = Color(0xFF283543),
    onPrimaryContainer = Color(0xFFD1E9FF),
    secondary = BlueGrey80,
    onSecondary = Color(0xFF003258),
    secondaryContainer = Color(0xFF1D2B3A),
    onSecondaryContainer = Color(0xFFBBDEFB),
    tertiary = BluePink80,
    onTertiary = Color(0xFF003258),
    tertiaryContainer = Color(0xFF00497D),
    onTertiaryContainer = Color(0xFFBBDEFB),
    background = Color(0xFF0C1014),
    onBackground = Color(0xFFE4EAF0),
    surface = Color(0xFF141920),
    onSurface = Color(0xFFE4EAF0),
    surfaceVariant = Color(0xFF1D242E),
    onSurfaceVariant = Color(0xFFB3BECB),
    outline = Color(0xFF646E7A),
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val RedDarkColorScheme = darkColorScheme(
    primary = Red80,
    onPrimary = Color(0xFF5D0004),
    primaryContainer = Color(0xFF402624),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = RedGrey80,
    onSecondary = Color(0xFF442926),
    secondaryContainer = Color(0xFF342725),
    onSecondaryContainer = Color(0xFFFFDAD6),
    tertiary = RedPink80,
    onTertiary = Color(0xFF690005),
    tertiaryContainer = Color(0xFF5D1212),
    onTertiaryContainer = Color(0xFFFFDAD6),
    background = Color(0xFF120C0C),
    onBackground = Color(0xFFF0E4E3),
    surface = Color(0xFF1C1313),
    onSurface = Color(0xFFF0E4E3),
    surfaceVariant = Color(0xFF281B1B),
    onSurfaceVariant = Color(0xFFCFB9B7),
    outline = Color(0xFF7D6866),
    outlineVariant = DarkBorder,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun HoraJnanaTheme(
    themeName: String = "green",
    themeMode: String = "light",
    customColor: Color? = null,
    lang: String = "en",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "system" -> isSystemInDarkTheme()
        else -> false
    }

    val baseColorScheme = if (darkTheme) {
        when (themeName) {
            "yellow" -> YellowDarkColorScheme
            "green" -> GreenDarkColorScheme
            "blue" -> BlueDarkColorScheme
            "red" -> RedDarkColorScheme
            else -> PurpleDarkColorScheme
        }
    } else {
        when (themeName) {
            "yellow" -> YellowLightColorScheme
            "green" -> GreenLightColorScheme
            "blue" -> BlueLightColorScheme
            "red" -> RedLightColorScheme
            else -> PurpleLightColorScheme
        }
    }

    val colorScheme = if (themeName == "custom" && customColor != null) {
        val luminance = 0.299f * customColor.red + 0.587f * customColor.green + 0.114f * customColor.blue
        if (darkTheme) {
            val baseDarkBg = Color(0xFF0D100E)
            val baseDarkSurface = Color(0xFF151917)
            val primaryDark = if (luminance < 0.28f) lerp(customColor, Color.White, 0.35f) else customColor
            val onPrimaryDark = if (luminance > 0.45f || luminance < 0.28f) Color(0xFF0D100E) else Color.White
            baseColorScheme.copy(
                primary = primaryDark,
                onPrimary = onPrimaryDark,
                primaryContainer = lerp(baseDarkSurface, customColor, 0.24f),
                onPrimaryContainer = lerp(customColor, Color.White, 0.82f),
                secondary = lerp(customColor, Color.White, 0.45f),
                onSecondary = Color(0xFF0D100E),
                secondaryContainer = lerp(baseDarkSurface, customColor, 0.16f),
                onSecondaryContainer = lerp(customColor, Color.White, 0.78f),
                background = baseDarkBg,
                onBackground = Color(0xFFE6EAE7),
                surface = baseDarkSurface,
                onSurface = Color(0xFFE6EAE7),
                surfaceVariant = lerp(Color(0xFF1A1D1B), customColor, 0.08f),
                onSurfaceVariant = lerp(Color(0xFFC8CEC9), customColor, 0.12f),
                outline = Color(0xFF677069),
                outlineVariant = DarkBorder
            )
        } else {
            val baseLightBg = Color(0xFFF5F6F5)
            val primaryLight = if (luminance > 0.78f) lerp(customColor, Color.Black, 0.32f) else customColor
            val onPrimaryLight = when {
                luminance > 0.72f -> Color.White
                luminance > 0.62f -> Color(0xFF111311)
                else -> Color.White
            }
            baseColorScheme.copy(
                primary = primaryLight,
                onPrimary = onPrimaryLight,
                primaryContainer = lerp(Color.White, customColor, 0.14f),
                onPrimaryContainer = lerp(customColor, Color.Black, 0.48f),
                secondary = lerp(customColor, Color.Black, 0.15f),
                onSecondary = Color.White,
                secondaryContainer = lerp(Color.White, customColor, 0.10f),
                onSecondaryContainer = lerp(customColor, Color.Black, 0.45f),
                background = baseLightBg,
                onBackground = Color(0xFF151816),
                surface = Color.White,
                onSurface = Color(0xFF151816),
                surfaceVariant = lerp(Color(0xFFF4F6F4), customColor, 0.07f),
                onSurfaceVariant = lerp(Color(0xFF414843), customColor, 0.15f),
                outline = Color(0xFF737A74),
                outlineVariant = LightBorder
            )
        }
    } else {
        baseColorScheme
    }

    val celestialColors = if (darkTheme) {
        CelestialColors(
            isDark = true,
            border = DarkBorder,
            borderStrong = DarkBorderStrong,
            auspicious = AuspiciousDark,
            auspiciousBg = AuspiciousBgDark,
            warning = WarningDark,
            warningBg = WarningBgDark,
            dangerSoft = DangerSoftDark
        )
    } else {
        CelestialColors(
            isDark = false,
            border = LightBorder,
            borderStrong = LightBorderStrong,
            auspicious = AuspiciousLight,
            auspiciousBg = AuspiciousBgLight,
            warning = WarningLight,
            warningBg = WarningBgLight,
            dangerSoft = DangerSoftLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.surface.toArgb()
            window.navigationBarColor = colorScheme.surface.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalCelestialColors provides celestialColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildHoraTypography(lang),
            shapes = HoraShapes,
            content = content
        )
    }
}

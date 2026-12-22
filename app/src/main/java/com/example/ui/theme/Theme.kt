package com.example.ui.theme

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
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class FolioExtendedColors(
    val hairline: Color,
    val surfaceMuted: Color,
    val inkTertiary: Color,
    val accentWriting: Color,
    val accentMarketing: Color,
    val accentScience: Color,
    val accentTech: Color,
    val accentDocs: Color,
    val codeBackground: Color,
    val codeText: Color,
    val isDark: Boolean
)

private val LightExtendedColors = FolioExtendedColors(
    hairline = HairlineLight,
    surfaceMuted = PaperSurfaceMuted,
    inkTertiary = InkTertiary,
    accentWriting = AccentWritingLight,
    accentMarketing = AccentMarketingLight,
    accentScience = AccentScienceLight,
    accentTech = AccentTechLight,
    accentDocs = AccentDocsLight,
    codeBackground = CodeBgLight,
    codeText = CodeTextLight,
    isDark = false
)

private val DarkExtendedColors = FolioExtendedColors(
    hairline = HairlineDark,
    surfaceMuted = SlateSurfaceMuted,
    inkTertiary = CreamTertiary,
    accentWriting = AccentWritingDark,
    accentMarketing = AccentMarketingDark,
    accentScience = AccentScienceDark,
    accentTech = AccentTechDark,
    accentDocs = AccentDocsDark,
    codeBackground = CodeBgDark,
    codeText = CodeTextDark,
    isDark = true
)

val LocalFolioColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = InkPrimary,
    onPrimary = PaperBackground,
    primaryContainer = PaperSurfaceVariant,
    onPrimaryContainer = InkPrimary,
    secondary = AccentWritingLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6E6E2),
    onSecondaryContainer = Color(0xFF5D2118),
    tertiary = AccentScienceLight,
    onTertiary = Color.White,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = PaperSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = HairlineLight,
    outlineVariant = Color(0xFFEBE7DF)
)

private val DarkColorScheme = darkColorScheme(
    primary = CreamPrimary,
    onPrimary = SlateBackground,
    primaryContainer = SlateSurfaceVariant,
    onPrimaryContainer = CreamPrimary,
    secondary = AccentWritingDark,
    onSecondary = Color(0xFF2B110D),
    secondaryContainer = Color(0xFF3B211E),
    onSecondaryContainer = Color(0xFFFAD3CB),
    tertiary = AccentScienceDark,
    onTertiary = Color(0xFF0A2A24),
    background = SlateBackground,
    onBackground = CreamPrimary,
    surface = SlateSurface,
    onSurface = CreamPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = CreamSecondary,
    outline = HairlineDark,
    outlineVariant = Color(0xFF222732)
)

val FolioShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.find { it.key == key } ?: SYSTEM
    }
}

@Composable
fun FolioTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalFolioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FolioTypography,
            shapes = FolioShapes,
            content = content
        )
    }
}

object FolioThemeExtras {
    val colors: FolioExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFolioColors.current
}

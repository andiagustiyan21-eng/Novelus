package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.ColorUtils
import androidx.core.view.WindowCompat
import com.example.data.local.AppThemeMode
import com.example.data.local.ImportedFont
import com.example.data.local.ThemeAccentPreset

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val SepiaColorScheme = lightColorScheme(
    primary = SepiaPrimary,
    onPrimary = SepiaOnPrimary,
    primaryContainer = SepiaPrimaryContainer,
    onPrimaryContainer = SepiaOnPrimaryContainer,
    secondary = SepiaSecondary,
    onSecondary = SepiaOnSecondary,
    secondaryContainer = SepiaSecondaryContainer,
    onSecondaryContainer = SepiaOnSecondaryContainer,
    tertiary = SepiaTertiary,
    background = SepiaBackground,
    onBackground = SepiaOnBackground,
    surface = SepiaSurface,
    onSurface = SepiaOnSurface,
    surfaceVariant = SepiaSurfaceVariant,
    onSurfaceVariant = SepiaOnSurfaceVariant,
    outline = SepiaOutline,
    outlineVariant = SepiaOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private fun deriveHslColor(baseArgb: Int, hueShift: Float, saturation: Float, lightness: Float): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(baseArgb, hsl)
    hsl[0] = (hsl[0] + hueShift + 360f) % 360f
    hsl[1] = saturation.coerceIn(0f, 1f)
    hsl[2] = lightness.coerceIn(0f, 1f)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun contrastingOnColor(bg: Color, preferCream: Boolean = false): Color {
    val lum = ColorUtils.calculateLuminance(bg.toArgb())
    return if (lum < 0.48) {
        if (preferCream) Color(0xFFFFFBF2) else Color.White
    } else {
        Color(0xFF1A1614)
    }
}

fun buildAdaptiveColorScheme(
    themeMode: AppThemeMode,
    systemDark: Boolean,
    accentPreset: ThemeAccentPreset,
    customAccentHex: Long?
): ColorScheme {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }
    val base = when (themeMode) {
        AppThemeMode.LIGHT -> LightColorScheme
        AppThemeMode.SEPIA -> SepiaColorScheme
        AppThemeMode.DARK -> DarkColorScheme
        AppThemeMode.SYSTEM -> if (systemDark) DarkColorScheme else LightColorScheme
    }

    // Preserve handcrafted default Terracotta palette when no custom color is active
    if (customAccentHex == null && accentPreset == ThemeAccentPreset.TERRACOTTA) {
        return base
    }

    val rawSeed = if (customAccentHex != null) {
        Color(customAccentHex or 0xFF000000L).toArgb()
    } else {
        Color(if (isDark) accentPreset.darkSeedHex else accentPreset.lightSeedHex).toArgb()
    }

    val seedHsl = FloatArray(3)
    ColorUtils.colorToHSL(rawSeed, seedHsl)
    val baseSat = seedHsl[1].coerceIn(0.24f, 0.78f)

    return if (isDark) {
        val primary = deriveHslColor(rawSeed, 0f, (baseSat * 0.92f).coerceIn(0.28f, 0.72f), seedHsl[2].coerceIn(0.68f, 0.78f))
        val onPrimary = Color(0xFF1A1410).let { if (ColorUtils.calculateLuminance(primary.toArgb()) > 0.36) it else Color.White }
        val primaryContainer = deriveHslColor(rawSeed, 0f, (baseSat * 0.65f).coerceIn(0.18f, 0.52f), 0.24f)
        val onPrimaryContainer = deriveHslColor(rawSeed, 0f, (baseSat * 0.55f).coerceIn(0.14f, 0.55f), 0.90f)
        val secondary = deriveHslColor(rawSeed, 28f, (baseSat * 0.6f).coerceIn(0.20f, 0.52f), 0.68f)
        val secondaryContainer = deriveHslColor(rawSeed, 28f, (baseSat * 0.42f).coerceIn(0.15f, 0.38f), 0.23f)
        val onSecondaryContainer = deriveHslColor(rawSeed, 28f, (baseSat * 0.4f).coerceIn(0.12f, 0.45f), 0.88f)
        val tertiary = deriveHslColor(rawSeed, -28f, (baseSat * 0.65f).coerceIn(0.22f, 0.58f), 0.72f)

        base.copy(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = contrastingOnColor(secondary),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary
        )
    } else {
        val isSepia = themeMode == AppThemeMode.SEPIA
        val primarySat = if (isSepia) (baseSat * 0.86f).coerceIn(0.24f, 0.68f) else baseSat.coerceIn(0.28f, 0.78f)
        val primary = deriveHslColor(rawSeed, 0f, primarySat, seedHsl[2].coerceIn(0.30f, 0.43f))
        val onPrimary = contrastingOnColor(primary, preferCream = isSepia)
        val containerL = if (isSepia) 0.85f else 0.91f
        val primaryContainer = deriveHslColor(rawSeed, 0f, (primarySat * 0.68f).coerceIn(0.16f, 0.56f), containerL)
        val onPrimaryContainer = deriveHslColor(rawSeed, 0f, (primarySat * 0.78f).coerceIn(0.20f, 0.65f), 0.16f)
        val secondary = deriveHslColor(rawSeed, 32f, (primarySat * 0.62f).coerceIn(0.18f, 0.50f), 0.38f)
        val secondaryContainer = deriveHslColor(rawSeed, 32f, (primarySat * 0.44f).coerceIn(0.14f, 0.42f), if (isSepia) 0.84f else 0.90f)
        val onSecondaryContainer = deriveHslColor(rawSeed, 32f, (primarySat * 0.56f).coerceIn(0.16f, 0.52f), 0.18f)
        val tertiary = deriveHslColor(rawSeed, -28f, (primarySat * 0.72f).coerceIn(0.22f, 0.60f), 0.42f)

        base.copy(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = contrastingOnColor(secondary, preferCream = isSepia),
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary
        )
    }
}

@Composable
fun NaskahKuTheme(
    themeMode: AppThemeMode = AppThemeMode.SEPIA,
    accentPreset: ThemeAccentPreset = ThemeAccentPreset.TERRACOTTA,
    customAccentHex: Long? = null,
    uiFontSelection: String = com.example.data.local.EditorFontOption.DM_SANS.toSelectionKey(),
    importedFonts: List<ImportedFont> = emptyList(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = remember(themeMode, systemDark, accentPreset, customAccentHex) {
        buildAdaptiveColorScheme(themeMode, systemDark, accentPreset, customAccentHex)
    }
    val uiFontFamily = remember(uiFontSelection, importedFonts) {
        resolveFontFamily(uiFontSelection, importedFonts, DmSansFontFamily)
    }
    val typography = remember(uiFontFamily) {
        buildAppTypography(uiFontFamily)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
            content()
        }
    }
}

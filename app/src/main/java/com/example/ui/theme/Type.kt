package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.EditorFontOption
import com.example.data.local.ImportedFont
import java.io.File
import java.util.concurrent.ConcurrentHashMap

val LiterataFontFamily = FontFamily(Font(R.font.literata, FontWeight.Normal))
val LoraFontFamily = FontFamily(Font(R.font.lora, FontWeight.Normal))
val MerriweatherFontFamily = FontFamily(Font(R.font.merriweather, FontWeight.Normal))
val PlayfairFontFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val DmSansFontFamily = FontFamily(Font(R.font.dm_sans, FontWeight.Normal))
val PlusJakartaFontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val OutfitFontFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val JetBrainsMonoFontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

private val customFontCache = ConcurrentHashMap<String, FontFamily>()

fun EditorFontOption.toComposeFontFamily(): FontFamily = when (this) {
    EditorFontOption.LITERATA -> LiterataFontFamily
    EditorFontOption.LORA -> LoraFontFamily
    EditorFontOption.MERRIWEATHER -> MerriweatherFontFamily
    EditorFontOption.PLAYFAIR -> PlayfairFontFamily
    EditorFontOption.DM_SANS -> DmSansFontFamily
    EditorFontOption.PLUS_JAKARTA -> PlusJakartaFontFamily
    EditorFontOption.OUTFIT -> OutfitFontFamily
    EditorFontOption.JETBRAINS_MONO -> JetBrainsMonoFontFamily
}

fun ImportedFont.toComposeFontFamilyOrNull(): FontFamily? {
    customFontCache[filePath]?.let { return it }
    val file = File(filePath)
    if (!file.exists()) return null
    return try {
        val typeface = Typeface.createFromFile(file)
        FontFamily(typeface).also { customFontCache[filePath] = it }
    } catch (_: Exception) {
        null
    }
}

fun resolveFontFamily(
    selectionKey: String,
    importedFonts: List<ImportedFont>,
    fallback: FontFamily
): FontFamily {
    if (selectionKey.startsWith(EditorFontOption.CUSTOM_PREFIX)) {
        val id = selectionKey.removePrefix(EditorFontOption.CUSTOM_PREFIX)
        val matched = importedFonts.firstOrNull { it.id == id }
        return matched?.toComposeFontFamilyOrNull() ?: fallback
    }
    val builtin = EditorFontOption.fromSelectionKey(selectionKey)
    return builtin?.toComposeFontFamily() ?: fallback
}

fun evictCachedFont(filePath: String) {
    customFontCache.remove(filePath)
}

fun TextStyle.tabularNums(): TextStyle = copy(fontFeatureSettings = "tnum")

fun buildAppTypography(uiFontFamily: FontFamily): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 42.sp,
            lineHeight = 48.sp,
            letterSpacing = (-0.8).sp
        ),
        displayMedium = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = (-0.5).sp
        ),
        displaySmall = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.4).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = (-0.3).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = (-0.2).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            lineHeight = 25.sp,
            letterSpacing = (-0.15).sp
        ),
        titleLarge = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.1).sp
        ),
        titleMedium = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        titleSmall = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            lineHeight = 19.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 23.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp
        ),
        labelLarge = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.15.sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.2.sp
        )
    )
}

val AppTypography = buildAppTypography(DmSansFontFamily)

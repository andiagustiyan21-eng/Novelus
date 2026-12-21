package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.naskahPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "naskahku_settings"
)

enum class AppThemeMode(val label: String, val subtitle: String) {
    LIGHT("Mode Terang", "Kertas gading bersih untuk siang hari"),
    SEPIA("Mode Sepia", "Kertas perkamen hangat ramah mata"),
    DARK("Mode Gelap", "Tinta malam nyaman di ruang redup"),
    SYSTEM("Ikuti Sistem", "Otomatis mengikuti tema perangkat");

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: SEPIA
    }
}

enum class WallpaperOption(val label: String, val description: String) {
    NONE("Polos", "Latar solid sesuai mode tampilan"),
    PARCHMENT("Perkamen", "Tekstur kertas klasik & sketsa botani"),
    TWILIGHT("Malam Tenang", "Langit malam cat air dengan bintang halus"),
    BOTANICAL("Linen Botani", "Kertas linen lembut berbingkai daun"),
    CUSTOM("Foto Kustom", "Gunakan gambar pilihan dari galeri");

    companion object {
        fun fromName(name: String?): WallpaperOption =
            entries.firstOrNull { it.name == name } ?: PARCHMENT
    }
}

enum class EditorFontOption(val label: String, val sample: String, val categoryLabel: String) {
    LITERATA("Literata", "Klasik seperti buku cetak", "Serif"),
    LORA("Lora", "Novel puitis & seimbang", "Serif"),
    MERRIWEATHER("Merriweather", "Nyaman baca panjang", "Serif"),
    PLAYFAIR("Playfair", "Tajuk editorial elegan", "Serif"),
    DM_SANS("DM Sans", "Geometris ringan & ramah", "Sans"),
    PLUS_JAKARTA("Jakarta Sans", "Modern bersih & rapi", "Sans"),
    OUTFIT("Outfit", "Tegas modern minimalis", "Sans"),
    JETBRAINS_MONO("Mono Ketik", "Gaya mesin ketik naskah", "Mono");

    fun toSelectionKey(): String = "$BUILTIN_PREFIX$name"

    companion object {
        const val BUILTIN_PREFIX = "builtin:"
        const val CUSTOM_PREFIX = "custom:"

        fun fromName(name: String?): EditorFontOption =
            entries.firstOrNull { it.name == name } ?: LITERATA

        fun fromSelectionKey(key: String?): EditorFontOption? {
            if (key == null || !key.startsWith(BUILTIN_PREFIX)) return null
            val raw = key.removePrefix(BUILTIN_PREFIX)
            return entries.firstOrNull { it.name == raw }
        }
    }
}

enum class ThemeAccentPreset(
    val label: String,
    val subtitle: String,
    val lightSeedHex: Long,
    val darkSeedHex: Long
) {
    TERRACOTTA("Terracotta", "Tinta hangat klasik", 0xFF7C3A2DL, 0xFFE3B26BL),
    INDIGO("Indigo Laut", "Biru tenang fokus", 0xFF2B4C7EL, 0xFF8AB4F8L),
    EMERALD("Zamrud Hutan", "Hijau botani segar", 0xFF2E6F5BL, 0xFF79C7AAL),
    PLUM("Plum Senja", "Ungu anggun sastra", 0xFF6B3E62L, 0xFFD9A2CCL),
    AMBER("Amber Madu", "Emas antik hangat", 0xFF9A6324L, 0xFFEBC074L),
    SLATE("Batu Sabak", "Abu biru minimalis", 0xFF3E5463L, 0xFF9FC1D6L);

    companion object {
        fun fromName(name: String?): ThemeAccentPreset =
            entries.firstOrNull { it.name == name } ?: TERRACOTTA
    }
}

data class ImportedFont(
    val id: String,
    val displayName: String,
    val filePath: String
) {
    fun toSelectionKey(): String = "${EditorFontOption.CUSTOM_PREFIX}$id"
}

data class UserEditorSettings(
    val themeMode: AppThemeMode = AppThemeMode.SEPIA,
    val accentPreset: ThemeAccentPreset = ThemeAccentPreset.TERRACOTTA,
    val customAccentColorHex: Long? = null,
    val wallpaperOption: WallpaperOption = WallpaperOption.PARCHMENT,
    val customWallpaperPath: String = "",
    val wallpaperOverlayAlpha: Float = 0.72f,
    val uiFontSelection: String = EditorFontOption.DM_SANS.toSelectionKey(),
    val editorFontSelection: String = EditorFontOption.LITERATA.toSelectionKey(),
    val importedFonts: List<ImportedFont> = emptyList(),
    val fontSizeSp: Float = 17f,
    val lineHeightMultiplier: Float = 1.6f,
    val dailyWordGoal: Int = 1000,
    val showWordCountInEditor: Boolean = true
) {
    val editorFont: EditorFontOption
        get() = EditorFontOption.fromSelectionKey(editorFontSelection) ?: EditorFontOption.LITERATA

    val uiFont: EditorFontOption
        get() = EditorFontOption.fromSelectionKey(uiFontSelection) ?: EditorFontOption.DM_SANS

    val activeAccentSeedHex: Long
        get() = customAccentColorHex ?: accentPreset.lightSeedHex
}

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val USE_CUSTOM_ACCENT = booleanPreferencesKey("use_custom_accent")
        val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WALLPAPER_OVERLAY_ALPHA = floatPreferencesKey("wallpaper_overlay_alpha")
        val EDITOR_FONT = stringPreferencesKey("editor_font")
        val UI_FONT_SELECTION = stringPreferencesKey("ui_font_selection")
        val EDITOR_FONT_SELECTION = stringPreferencesKey("editor_font_selection")
        val IMPORTED_FONTS_JSON = stringPreferencesKey("imported_fonts_json")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val LINE_HEIGHT_MULT = floatPreferencesKey("line_height_mult")
        val DAILY_WORD_GOAL = intPreferencesKey("daily_word_goal")
        val SHOW_WORD_COUNT = booleanPreferencesKey("show_word_count")
    }

    val settingsFlow: Flow<UserEditorSettings> = context.naskahPrefsDataStore.data.map { prefs ->
        val importedFonts = decodeImportedFonts(prefs[Keys.IMPORTED_FONTS_JSON])
        val legacyEditorFont = prefs[Keys.EDITOR_FONT]
        val editorSel = prefs[Keys.EDITOR_FONT_SELECTION]
            ?: legacyEditorFont?.let { "${EditorFontOption.BUILTIN_PREFIX}${EditorFontOption.fromName(it).name}" }
            ?: EditorFontOption.LITERATA.toSelectionKey()
        val uiSel = prefs[Keys.UI_FONT_SELECTION]
            ?: EditorFontOption.DM_SANS.toSelectionKey()

        val useCustom = prefs[Keys.USE_CUSTOM_ACCENT] ?: false
        val customHex = if (useCustom) prefs[Keys.CUSTOM_ACCENT_HEX] else null

        UserEditorSettings(
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE]),
            accentPreset = ThemeAccentPreset.fromName(prefs[Keys.ACCENT_PRESET]),
            customAccentColorHex = customHex,
            wallpaperOption = WallpaperOption.fromName(prefs[Keys.WALLPAPER_OPTION]),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH].orEmpty(),
            wallpaperOverlayAlpha = (prefs[Keys.WALLPAPER_OVERLAY_ALPHA] ?: 0.72f).coerceIn(0.25f, 0.95f),
            uiFontSelection = sanitizeSelection(uiSel, importedFonts, EditorFontOption.DM_SANS.toSelectionKey()),
            editorFontSelection = sanitizeSelection(editorSel, importedFonts, EditorFontOption.LITERATA.toSelectionKey()),
            importedFonts = importedFonts,
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 17f).coerceIn(14f, 26f),
            lineHeightMultiplier = (prefs[Keys.LINE_HEIGHT_MULT] ?: 1.6f).coerceIn(1.25f, 2.1f),
            dailyWordGoal = (prefs[Keys.DAILY_WORD_GOAL] ?: 1000).coerceIn(100, 20000),
            showWordCountInEditor = prefs[Keys.SHOW_WORD_COUNT] ?: true
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.naskahPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: ThemeAccentPreset) {
        context.naskahPrefsDataStore.edit {
            it[Keys.ACCENT_PRESET] = preset.name
            it[Keys.USE_CUSTOM_ACCENT] = false
        }
    }

    suspend fun setCustomAccentColor(argbHex: Long) {
        context.naskahPrefsDataStore.edit {
            it[Keys.CUSTOM_ACCENT_HEX] = argbHex or 0xFF000000L
            it[Keys.USE_CUSTOM_ACCENT] = true
        }
    }

    suspend fun setWallpaperOption(option: WallpaperOption) {
        context.naskahPrefsDataStore.edit { it[Keys.WALLPAPER_OPTION] = option.name }
    }

    suspend fun setCustomWallpaperPath(path: String) {
        context.naskahPrefsDataStore.edit {
            it[Keys.CUSTOM_WALLPAPER_PATH] = path
            it[Keys.WALLPAPER_OPTION] = WallpaperOption.CUSTOM.name
        }
    }

    suspend fun setWallpaperOverlayAlpha(alpha: Float) {
        context.naskahPrefsDataStore.edit {
            it[Keys.WALLPAPER_OVERLAY_ALPHA] = alpha.coerceIn(0.25f, 0.95f)
        }
    }

    suspend fun setUiFontSelection(selectionKey: String) {
        context.naskahPrefsDataStore.edit { it[Keys.UI_FONT_SELECTION] = selectionKey }
    }

    suspend fun setEditorFontSelection(selectionKey: String) {
        context.naskahPrefsDataStore.edit { prefs ->
            prefs[Keys.EDITOR_FONT_SELECTION] = selectionKey
            EditorFontOption.fromSelectionKey(selectionKey)?.let { builtin ->
                prefs[Keys.EDITOR_FONT] = builtin.name
            }
        }
    }

    suspend fun setEditorFont(font: EditorFontOption) {
        setEditorFontSelection(font.toSelectionKey())
    }

    suspend fun addImportedFont(font: ImportedFont) {
        context.naskahPrefsDataStore.edit { prefs ->
            val current = decodeImportedFonts(prefs[Keys.IMPORTED_FONTS_JSON]).toMutableList()
            current.removeAll { it.id == font.id }
            current.add(0, font)
            prefs[Keys.IMPORTED_FONTS_JSON] = encodeImportedFonts(current)
        }
    }

    suspend fun removeImportedFont(fontId: String) {
        context.naskahPrefsDataStore.edit { prefs ->
            val current = decodeImportedFonts(prefs[Keys.IMPORTED_FONTS_JSON]).toMutableList()
            current.removeAll { it.id == fontId }
            prefs[Keys.IMPORTED_FONTS_JSON] = encodeImportedFonts(current)

            val customKey = "${EditorFontOption.CUSTOM_PREFIX}$fontId"
            if (prefs[Keys.UI_FONT_SELECTION] == customKey) {
                prefs[Keys.UI_FONT_SELECTION] = EditorFontOption.DM_SANS.toSelectionKey()
            }
            if (prefs[Keys.EDITOR_FONT_SELECTION] == customKey) {
                prefs[Keys.EDITOR_FONT_SELECTION] = EditorFontOption.LITERATA.toSelectionKey()
                prefs[Keys.EDITOR_FONT] = EditorFontOption.LITERATA.name
            }
        }
    }

    suspend fun setFontSizeSp(size: Float) {
        context.naskahPrefsDataStore.edit { it[Keys.FONT_SIZE_SP] = size.coerceIn(14f, 26f) }
    }

    suspend fun setLineHeightMultiplier(multiplier: Float) {
        context.naskahPrefsDataStore.edit { it[Keys.LINE_HEIGHT_MULT] = multiplier.coerceIn(1.25f, 2.1f) }
    }

    suspend fun setDailyWordGoal(goal: Int) {
        context.naskahPrefsDataStore.edit { it[Keys.DAILY_WORD_GOAL] = goal.coerceIn(100, 20000) }
    }

    suspend fun setShowWordCount(show: Boolean) {
        context.naskahPrefsDataStore.edit { it[Keys.SHOW_WORD_COUNT] = show }
    }

    private fun sanitizeSelection(
        key: String,
        importedFonts: List<ImportedFont>,
        fallback: String
    ): String {
        return if (key.startsWith(EditorFontOption.CUSTOM_PREFIX)) {
            val id = key.removePrefix(EditorFontOption.CUSTOM_PREFIX)
            if (importedFonts.any { it.id == id }) key else fallback
        } else {
            val builtin = EditorFontOption.fromSelectionKey(key)
            builtin?.toSelectionKey() ?: fallback
        }
    }

    private fun encodeImportedFonts(list: List<ImportedFont>): String {
        val array = JSONArray()
        list.forEach { font ->
            val obj = JSONObject().apply {
                put("id", font.id)
                put("displayName", font.displayName)
                put("filePath", font.filePath)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeImportedFonts(raw: String?): List<ImportedFont> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("displayName").trim()
                    val path = obj.optString("filePath").trim()
                    if (id.isNotEmpty() && name.isNotEmpty() && path.isNotEmpty()) {
                        add(ImportedFont(id = id, displayName = name, filePath = path))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

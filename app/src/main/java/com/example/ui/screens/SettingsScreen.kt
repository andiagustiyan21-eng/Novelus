package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppThemeMode
import com.example.data.local.ChapterEntity
import com.example.data.local.EditorFontOption
import com.example.data.local.ImportedFont
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.NovelWithStats
import com.example.data.local.StoryNoteEntity
import com.example.data.local.ThemeAccentPreset
import com.example.data.local.UserEditorSettings
import com.example.data.local.WallpaperOption
import com.example.ui.components.AccentColorPickerContent
import com.example.ui.components.CardOverflowMenu
import com.example.ui.components.ChapterFormDialog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.NoteFormDialog
import com.example.ui.components.NovelFormDialog
import com.example.ui.components.OverflowAction
import com.example.ui.components.PreviewDetailDialog
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.hairlineBorder
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.resolveFontFamily
import com.example.ui.theme.tabularNums
import com.example.ui.theme.toComposeFontFamily
import com.example.ui.theme.toComposeFontFamilyOrNull
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserEditorSettings,
    fontImportMessage: String?,
    novels: List<NovelWithStats>,
    allChapters: List<ChapterEntity>,
    allNotes: List<StoryNoteEntity>,
    onBack: () -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetAccentPreset: (ThemeAccentPreset) -> Unit,
    onSetCustomAccentColor: (Long) -> Unit,
    onSetWallpaperOption: (WallpaperOption) -> Unit,
    onPickCustomWallpaperUri: (Uri) -> Unit,
    onSetWallpaperAlpha: (Float) -> Unit,
    onSetUiFontSelection: (String) -> Unit,
    onSetEditorFontSelection: (String) -> Unit,
    onImportFontUri: (Uri, Boolean) -> Unit,
    onDeleteImportedFont: (ImportedFont) -> Unit,
    onClearFontImportMessage: () -> Unit,
    onSetFontSizeSp: (Float) -> Unit,
    onSetLineHeightMult: (Float) -> Unit,
    onSetDailyWordGoal: (Int) -> Unit,
    onSetShowWordCount: (Boolean) -> Unit,
    onUpdateNovel: (NovelEntity) -> Unit,
    onDeleteNovel: (Long) -> Unit,
    onUpdateChapter: (ChapterEntity) -> Unit,
    onOpenChapterEditor: (Long, Long) -> Unit,
    onDeleteChapter: (Long) -> Unit,
    onUpdateNote: (StoryNoteEntity) -> Unit,
    onOpenNoteEditor: (Long, Long) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var importTargetIsEditor by remember { mutableStateOf(true) }

    LaunchedEffect(fontImportMessage) {
        if (!fontImportMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(fontImportMessage)
            onClearFontImportMessage()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomWallpaperUri(uri)
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportFontUri(uri, importTargetIsEditor)
        }
    }

    var dataManagerTab by remember { mutableIntStateOf(0) } // 0=Novel, 1=Bab, 2=Catatan
    var previewTitle by remember { mutableStateOf("") }
    var previewSub by remember { mutableStateOf("") }
    var previewBody by remember { mutableStateOf("") }
    var previewEditAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showPreviewDialog by remember { mutableStateOf(false) }

    var editingNovel by remember { mutableStateOf<NovelEntity?>(null) }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var editingNote by remember { mutableStateOf<StoryNoteEntity?>(null) }

    var deleteTitle by remember { mutableStateOf("") }
    var deleteMessage by remember { mutableStateOf("") }
    var deleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val resolvedEditorFont = remember(settings.editorFontSelection, settings.importedFonts) {
        resolveFontFamily(settings.editorFontSelection, settings.importedFonts, LiterataFontFamily)
    }
    val resolvedUiFont = remember(settings.uiFontSelection, settings.importedFonts) {
        resolveFontFamily(settings.uiFontSelection, settings.importedFonts, DmSansFontFamily)
    }

    WallpaperBackground(settings = settings) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    title = {
                        Text("Pengaturan", style = MaterialTheme.typography.titleLarge)
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Mode Tampilan
                    item {
                        SettingsSectionCard(
                            icon = Icons.Default.Palette,
                            title = "Mode Tampilan"
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    val selected = settings.themeMode == mode
                                    Surface(
                                        onClick = { onSetThemeMode(mode) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                        },
                                        contentColor = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        border = if (selected) {
                                            androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                        } else {
                                            hairlineBorder()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth(0.48f)
                                            .testTag("mode_option_${mode.name}")
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(mode.label, style = MaterialTheme.typography.labelLarge)
                                                if (selected) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                mode.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Warna Tema Aplikasi (Palet Kurasi + Warna Bebas)
                    item {
                        SettingsSectionCard(
                            icon = Icons.Default.ColorLens,
                            title = "Warna Aksen"
                        ) {
                            AccentColorPickerContent(
                                accentPreset = settings.accentPreset,
                                customAccentHex = settings.customAccentColorHex,
                                onSelectPreset = onSetAccentPreset,
                                onApplyCustomColor = onSetCustomAccentColor
                            )
                        }
                    }

                    // 3. Wallpaper Latar
                    item {
                        SettingsSectionCard(
                            icon = Icons.Default.Wallpaper,
                            title = "Wallpaper Latar"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                WallpaperOption.entries.forEach { option ->
                                    val selected = settings.wallpaperOption == option
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(92.dp)
                                            .clickable {
                                                if (option == WallpaperOption.CUSTOM) {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                } else {
                                                    onSetWallpaperOption(option)
                                                }
                                            }
                                            .testTag("wallpaper_option_${option.name}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 92.dp, height = 112.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                    shape = RoundedCornerShape(14.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            when (option) {
                                                WallpaperOption.NONE -> {
                                                    Text("Polos", style = MaterialTheme.typography.labelMedium)
                                                }
                                                WallpaperOption.PARCHMENT -> {
                                                    Image(
                                                        painter = painterResource(R.drawable.img_wallpaper_parchment_1797575153990),
                                                        contentDescription = option.label,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                WallpaperOption.TWILIGHT -> {
                                                    Image(
                                                        painter = painterResource(R.drawable.img_wallpaper_twilight_1797575155558),
                                                        contentDescription = option.label,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                WallpaperOption.BOTANICAL -> {
                                                    Image(
                                                        painter = painterResource(R.drawable.img_wallpaper_botanical_1797575155329),
                                                        contentDescription = option.label,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                WallpaperOption.CUSTOM -> {
                                                    val customFile = File(settings.customWallpaperPath)
                                                    if (settings.customWallpaperPath.isNotBlank() && customFile.exists()) {
                                                        AsyncImage(
                                                            model = customFile,
                                                            contentDescription = option.label,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Icon(
                                                            Icons.Default.AddPhotoAlternate,
                                                            contentDescription = "Pilih Foto",
                                                            tint = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (settings.wallpaperOption != WallpaperOption.NONE) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Lapisan Keterbacaan Teks: ${(settings.wallpaperOverlayAlpha * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Slider(
                                    value = settings.wallpaperOverlayAlpha,
                                    onValueChange = onSetWallpaperAlpha,
                                    valueRange = 0.25f..0.95f
                                )
                                val isDarkNow = MaterialTheme.colorScheme.background.luminance() < 0.5f
                                val isBrightWallpaper = settings.wallpaperOption == WallpaperOption.PARCHMENT ||
                                    settings.wallpaperOption == WallpaperOption.BOTANICAL ||
                                    settings.wallpaperOption == WallpaperOption.CUSTOM
                                if (isDarkNow && isBrightWallpaper) {
                                    Text(
                                        text = "Mode Gelap aktif: wallpaper terang otomatis digelapkan agar teks tetap nyaman dibaca.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // 4. Tipografi Terpisah (Font Menu & Font Editor) + Impor Font (.ttf/.otf)
                    item {
                        SettingsSectionCard(
                            icon = Icons.Default.TextFields,
                            title = "Tipografi & Ruang Tulis"
                        ) {
                            // Font Menu / Sistem (UI)
                            Text("Font Menu & Antarmuka (Sistem)", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Mengubah huruf pada judul, tombol, daftar, dan navigasi aplikasi.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                EditorFontOption.entries.forEach { font ->
                                    val key = font.toSelectionKey()
                                    FilterChip(
                                        selected = settings.uiFontSelection == key,
                                        onClick = { onSetUiFontSelection(key) },
                                        label = {
                                            Text(
                                                text = font.label,
                                                fontFamily = font.toComposeFontFamily()
                                            )
                                        }
                                    )
                                }
                                settings.importedFonts.forEach { custom ->
                                    val key = custom.toSelectionKey()
                                    FilterChip(
                                        selected = settings.uiFontSelection == key,
                                        onClick = { onSetUiFontSelection(key) },
                                        label = {
                                            Text(
                                                text = custom.displayName,
                                                fontFamily = custom.toComposeFontFamilyOrNull() ?: DmSansFontFamily
                                            )
                                        }
                                    )
                                }
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = hairlineBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Pratinjau Menu: NaskahKu • Bab Baru • Pengaturan",
                                    fontFamily = resolvedUiFont,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Font Editor Naskah
                            Text("Font Editor Naskah", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Khusus untuk teks cerita di halaman editor & pratinjau naskah.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                EditorFontOption.entries.forEach { font ->
                                    val key = font.toSelectionKey()
                                    FilterChip(
                                        selected = settings.editorFontSelection == key,
                                        onClick = { onSetEditorFontSelection(key) },
                                        label = {
                                            Text(
                                                text = font.label,
                                                fontFamily = font.toComposeFontFamily()
                                            )
                                        }
                                    )
                                }
                                settings.importedFonts.forEach { custom ->
                                    val key = custom.toSelectionKey()
                                    FilterChip(
                                        selected = settings.editorFontSelection == key,
                                        onClick = { onSetEditorFontSelection(key) },
                                        label = {
                                            Text(
                                                text = custom.displayName,
                                                fontFamily = custom.toComposeFontFamilyOrNull() ?: LiterataFontFamily
                                            )
                                        }
                                    )
                                }
                            }

                            Text(
                                text = "Ukuran Huruf Naskah: ${settings.fontSizeSp.toInt()} sp",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = settings.fontSizeSp,
                                onValueChange = onSetFontSizeSp,
                                valueRange = 14f..24f
                            )

                            Text("Spasi Baris", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1.35f to "Rapat", 1.6f to "Nyaman", 1.85f to "Lega").forEach { (mult, label) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(settings.lineHeightMultiplier - mult) < 0.08f,
                                        onClick = { onSetLineHeightMult(mult) },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            // Live Editor Typography Preview
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = hairlineBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Pratinjau Naskah: Angin senja membawa aroma laut ke beranda mercusuar, tempat kata-kata bermula.",
                                    fontFamily = resolvedEditorFont,
                                    fontSize = settings.fontSizeSp.sp,
                                    lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Impor Font Kustom (.ttf / .otf)
                            Text("Impor Font Pribadi (.ttf / .otf)", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        importTargetIsEditor = false
                                        fontPickerLauncher.launch(
                                            arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream")
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("import_ui_font_button")
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Untuk Menu", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = {
                                        importTargetIsEditor = true
                                        fontPickerLauncher.launch(
                                            arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream")
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("import_editor_font_button")
                                ) {
                                    Icon(Icons.Default.FontDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Untuk Editor", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            if (settings.importedFonts.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "Font Impor Anda (${settings.importedFonts.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    settings.importedFonts.forEach { custom ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                            shape = RoundedCornerShape(12.dp),
                                            border = hairlineBorder(),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = custom.displayName,
                                                        fontFamily = custom.toComposeFontFamilyOrNull() ?: DmSansFontFamily,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    val usedFor = buildList {
                                                        if (settings.uiFontSelection == custom.toSelectionKey()) add("Menu")
                                                        if (settings.editorFontSelection == custom.toSelectionKey()) add("Editor")
                                                    }.joinToString(" & ").ifBlank { "Siap digunakan" }
                                                    Text(
                                                        text = usedFor,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onDeleteImportedFont(custom) },
                                                    modifier = Modifier.testTag("delete_font_${custom.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = "Hapus Font ${custom.displayName}",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            Text("Target Kata Harian", style = MaterialTheme.typography.labelLarge)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(300, 500, 1000, 1500, 2000, 3000).forEach { goal ->
                                    FilterChip(
                                        selected = settings.dailyWordGoal == goal,
                                        onClick = { onSetDailyWordGoal(goal) },
                                        label = { Text("$goal") }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tampilkan hitung kata di editor", style = MaterialTheme.typography.bodyMedium)
                                Switch(
                                    checked = settings.showWordCountInEditor,
                                    onCheckedChange = onSetShowWordCount
                                )
                            }
                        }
                    }

                    // 5. Arsip & Kelola Naskah
                    item {
                        SettingsSectionCard(
                            icon = Icons.Default.Storage,
                            title = "Arsip & Kelola Naskah"
                        ) {
                            Text(
                                text = "Tersimpan: ${novels.size} Novel • ${allChapters.size} Bab • ${allNotes.size} Catatan",
                                style = MaterialTheme.typography.bodyMedium.tabularNums(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = dataManagerTab == 0,
                                    onClick = { dataManagerTab = 0 },
                                    shape = SegmentedButtonDefaults.itemShape(0, 3)
                                ) { Text("Novel (${novels.size})") }
                                SegmentedButton(
                                    selected = dataManagerTab == 1,
                                    onClick = { dataManagerTab = 1 },
                                    shape = SegmentedButtonDefaults.itemShape(1, 3)
                                ) { Text("Bab (${allChapters.size})") }
                                SegmentedButton(
                                    selected = dataManagerTab == 2,
                                    onClick = { dataManagerTab = 2 },
                                    shape = SegmentedButtonDefaults.itemShape(2, 3)
                                ) { Text("Catatan (${allNotes.size})") }
                            }
                        }
                    }

                    when (dataManagerTab) {
                        0 -> {
                            if (novels.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Default.Storage,
                                        title = "Arsip novel masih kosong",
                                        subtitle = "Novel yang kamu buat di Rak Buku akan muncul di sini."
                                    )
                                }
                            } else {
                                items(novels, key = { "mgr_novel_${it.novel.id}" }) { item ->
                                    DataManagerRowCard(
                                        title = item.novel.title,
                                        subtitle = "${item.novel.genre} • ${item.chapterCount} bab • ${item.totalWords} kata",
                                        onView = {
                                            previewTitle = item.novel.title
                                            previewSub = "${item.novel.genre} • ${item.novel.status}"
                                            previewBody = item.novel.synopsis
                                            previewEditAction = { editingNovel = item.novel }
                                            showPreviewDialog = true
                                        },
                                        onEdit = { editingNovel = item.novel },
                                        onDelete = {
                                            deleteTitle = "Hapus Novel?"
                                            deleteMessage = "Novel \"${item.novel.title}\" beserta semua bab dan catatannya akan dihapus permanen dari perangkat."
                                            deleteAction = { onDeleteNovel(item.novel.id) }
                                            showDeleteConfirm = true
                                        }
                                    )
                                }
                            }
                        }
                        1 -> {
                            if (allChapters.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Default.Storage,
                                        title = "Belum ada bab tersimpan",
                                        subtitle = "Bab yang kamu tulis di dalam novel akan tampil di sini."
                                    )
                                }
                            } else {
                                items(allChapters, key = { "mgr_ch_${it.id}" }) { ch ->
                                    DataManagerRowCard(
                                        title = "Bab ${ch.chapterNumber}: ${ch.title}",
                                        subtitle = "${ch.status} • ${ch.wordCount} kata",
                                        onView = {
                                            previewTitle = "Bab ${ch.chapterNumber}: ${ch.title}"
                                            previewSub = "${ch.status} • ${ch.wordCount} kata"
                                            previewBody = ch.contentText
                                            previewEditAction = { onOpenChapterEditor(ch.novelId, ch.id) }
                                            showPreviewDialog = true
                                        },
                                        onEdit = { editingChapter = ch },
                                        onDelete = {
                                            deleteTitle = "Hapus Bab?"
                                            deleteMessage = "Bab \"${ch.title}\" akan dihapus permanen dari perangkat."
                                            deleteAction = { onDeleteChapter(ch.id) }
                                            showDeleteConfirm = true
                                        }
                                    )
                                }
                            }
                        }
                        else -> {
                            if (allNotes.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Default.Storage,
                                        title = "Belum ada catatan tersimpan",
                                        subtitle = "Catatan karakter, dunia, atau alur cerita akan tampil di sini."
                                    )
                                }
                            } else {
                                items(allNotes, key = { "mgr_note_${it.id}" }) { note ->
                                    val catLabel = NoteCategory.fromName(note.category).label
                                    DataManagerRowCard(
                                        title = note.title,
                                        subtitle = "$catLabel${if (note.subtitle.isNotBlank()) " • ${note.subtitle}" else ""}",
                                        onView = {
                                            previewTitle = note.title
                                            previewSub = "$catLabel • ${note.subtitle}"
                                            previewBody = note.contentText
                                            previewEditAction = { onOpenNoteEditor(note.novelId, note.id) }
                                            showPreviewDialog = true
                                        },
                                        onEdit = { editingNote = note },
                                        onDelete = {
                                            deleteTitle = "Hapus Catatan?"
                                            deleteMessage = "Catatan \"${note.title}\" akan dihapus permanen dari perangkat."
                                            deleteAction = { onDeleteNote(note.id) }
                                            showDeleteConfirm = true
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (showPreviewDialog) {
        PreviewDetailDialog(
            title = previewTitle,
            subtitle = previewSub,
            bodyText = previewBody,
            onDismiss = { showPreviewDialog = false },
            onEditClick = {
                showPreviewDialog = false
                previewEditAction?.invoke()
            }
        )
    }

    editingNovel?.let { novel ->
        NovelFormDialog(
            initialNovel = novel,
            onDismiss = { editingNovel = null },
            onConfirm = { title, author, genre, synopsis, target, status, colorHex ->
                onUpdateNovel(
                    novel.copy(
                        title = title,
                        author = author,
                        genre = genre,
                        synopsis = synopsis,
                        targetWords = target,
                        status = status,
                        coverColorHex = colorHex
                    )
                )
                editingNovel = null
            }
        )
    }

    editingChapter?.let { ch ->
        ChapterFormDialog(
            initialChapter = ch,
            onDismiss = { editingChapter = null },
            onConfirm = { title, summary, status ->
                onUpdateChapter(ch.copy(title = title, summary = summary, status = status))
                editingChapter = null
            }
        )
    }

    editingNote?.let { note ->
        NoteFormDialog(
            initialNote = note,
            onDismiss = { editingNote = null },
            onConfirm = { cat, title, sub, content, tags ->
                onUpdateNote(
                    note.copy(
                        category = cat.name,
                        title = title,
                        subtitle = sub,
                        contentText = content,
                        tags = tags
                    )
                )
                editingNote = null
            }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = deleteTitle,
            message = deleteMessage,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                showDeleteConfirm = false
                deleteAction?.invoke()
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = hairlineBorder(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

@Composable
private fun DataManagerRowCard(
    title: String,
    subtitle: String,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = hairlineBorder(),
        onClick = onView,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CardOverflowMenu(
                contentDescription = "Menu aksi untuk $title",
                actions = listOf(
                    OverflowAction("Pratinjau", Icons.Outlined.Visibility, onClick = onView),
                    OverflowAction("Sunting", Icons.Outlined.Edit, onClick = onEdit),
                    OverflowAction(
                        label = "Hapus",
                        icon = Icons.Outlined.DeleteOutline,
                        onClick = onDelete,
                        isDestructive = true,
                        showDividerBefore = true
                    )
                )
            )
        }
    }
}

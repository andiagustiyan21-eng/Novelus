package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.NovelAiAction
import com.example.data.local.ChapterEntity
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.StoryNoteEntity
import com.example.data.local.UserEditorSettings
import com.example.editor.EditorSnapshot
import com.example.editor.FormatSpan
import com.example.editor.FormatType
import com.example.editor.RichTextCodec
import com.example.editor.RichTextVisualTransformation
import com.example.editor.TextAlignmentMode
import androidx.compose.ui.draw.clip
import com.example.ui.components.EditorAiBottomSheet
import com.example.ui.components.RichFormattingToolbar
import com.example.ui.components.WallpaperBackground
import com.example.ui.components.hairlineBorder
import com.example.ui.theme.LiterataFontFamily
import com.example.ui.theme.resolveFontFamily
import com.example.ui.theme.tabularNums
import com.example.ui.viewmodel.AiUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    isChapter: Boolean,
    novel: NovelEntity?,
    chapter: ChapterEntity?,
    note: StoryNoteEntity?,
    settings: UserEditorSettings,
    aiState: AiUiState,
    onSaveChapter: (
        chapterId: Long,
        title: String,
        summary: String,
        status: String,
        contentText: String,
        spans: List<FormatSpan>,
        alignment: String
    ) -> Unit,
    onSaveNote: (
        noteId: Long,
        category: NoteCategory,
        title: String,
        subtitle: String,
        contentText: String,
        spans: List<FormatSpan>,
        tags: String,
        isPinned: Boolean
    ) -> Unit,
    onRunAiAction: (NovelAiAction, String) -> Unit,
    onResetAi: () -> Unit,
    onShareText: (title: String, body: String) -> Unit,
    onBack: () -> Unit
) {
    val docId = if (isChapter) chapter?.id else note?.id
    val initialText = if (isChapter) chapter?.contentText.orEmpty() else note?.contentText.orEmpty()
    val initialSpansJson = if (isChapter) chapter?.spansJson.orEmpty() else note?.spansJson.orEmpty()
    val initialTitle = if (isChapter) chapter?.title.orEmpty() else note?.title.orEmpty()
    val initialSubtitle = if (isChapter) chapter?.summary.orEmpty() else note?.subtitle.orEmpty()
    val initialAlignment = if (isChapter) TextAlignmentMode.fromName(chapter?.alignment ?: "LEFT") else TextAlignmentMode.LEFT

    var initializedForId by remember { mutableStateOf<Long?>(null) }
    var docTitle by remember { mutableStateOf(initialTitle) }
    var docSubtitle by remember { mutableStateOf(initialSubtitle) }
    var textValue by remember { mutableStateOf(TextFieldValue(initialText)) }
    var spans by remember { mutableStateOf(RichTextCodec.deserializeSpans(initialSpansJson)) }
    var alignment by remember { mutableStateOf(initialAlignment) }
    var activeTypingFormats by remember { mutableStateOf<Set<FormatType>>(emptySet()) }

    var isReadMode by remember { mutableStateOf(false) }
    var isFocusMode by remember { mutableStateOf(false) }
    var showFindBar by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }
    var showAiSheet by remember { mutableStateOf(false) }
    var isDirty by remember { mutableStateOf(false) }
    var lastSavedTime by remember { mutableStateOf("Tersimpan") }

    val undoStack = remember { mutableStateListOf<EditorSnapshot>() }
    val redoStack = remember { mutableStateListOf<EditorSnapshot>() }
    val clipboard = LocalClipboardManager.current

    // Sync initial DB payload once loaded
    LaunchedEffect(docId, chapter?.id, note?.id) {
        if (docId != null && initializedForId != docId) {
            initializedForId = docId
            docTitle = initialTitle
            docSubtitle = initialSubtitle
            textValue = TextFieldValue(initialText)
            spans = RichTextCodec.deserializeSpans(initialSpansJson)
            alignment = initialAlignment
            undoStack.clear()
            redoStack.clear()
            isDirty = false
        }
    }

    fun persistNow() {
        if (isChapter && chapter != null) {
            onSaveChapter(
                chapter.id,
                docTitle,
                docSubtitle,
                chapter.status,
                textValue.text,
                spans,
                alignment.name
            )
            isDirty = false
            lastSavedTime = "Tersimpan"
        } else if (!isChapter && note != null) {
            onSaveNote(
                note.id,
                NoteCategory.fromName(note.category),
                docTitle,
                docSubtitle,
                textValue.text,
                spans,
                note.tags,
                note.isPinned
            )
            isDirty = false
            lastSavedTime = "Tersimpan"
        }
    }

    // Auto-save debounce
    LaunchedEffect(isDirty, textValue.text, docTitle, docSubtitle, spans, alignment) {
        if (isDirty) {
            delay(800L)
            persistNow()
        }
    }

    BackHandler {
        persistNow()
        onBack()
    }

    fun pushUndoSnapshot() {
        if (undoStack.lastOrNull()?.text != textValue.text || undoStack.lastOrNull()?.spans != spans) {
            undoStack.add(EditorSnapshot(textValue.text, spans))
            if (undoStack.size > 40) undoStack.removeAt(0)
            redoStack.clear()
        }
    }

    fun insertTextAtCursor(snippet: String) {
        pushUndoSnapshot()
        val selStart = minOf(textValue.selection.start, textValue.selection.end).coerceIn(0, textValue.text.length)
        val selEnd = maxOf(textValue.selection.start, textValue.selection.end).coerceIn(0, textValue.text.length)
        val newText = textValue.text.substring(0, selStart) + snippet + textValue.text.substring(selEnd)
        val updatedSpans = RichTextCodec.adjustSpansOnEdit(textValue.text, newText, spans, activeTypingFormats)
        val newCursor = selStart + snippet.length
        textValue = TextFieldValue(newText, TextRange(newCursor))
        spans = updatedSpans
        isDirty = true
    }

    val wordCount = remember(textValue.text) { RichTextCodec.countWords(textValue.text) }
    val readingMins = remember(wordCount) { RichTextCodec.estimateReadingMinutes(wordCount) }
    val editorFontFamily = remember(settings.editorFontSelection, settings.importedFonts) {
        resolveFontFamily(settings.editorFontSelection, settings.importedFonts, LiterataFontFamily)
    }
    val baseFontSize = settings.fontSizeSp.sp
    val lineHeightSp = (settings.fontSizeSp * settings.lineHeightMultiplier).sp

    val primaryAccent = MaterialTheme.colorScheme.primary
    val quoteHighlight = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)

    val visualTransformation = remember(spans, settings.fontSizeSp, findQuery, primaryAccent, quoteHighlight) {
        RichTextVisualTransformation(
            spans = spans,
            baseFontSize = baseFontSize,
            accentColor = primaryAccent,
            quoteBgColor = quoteHighlight,
            highlightQuery = if (showFindBar) findQuery else ""
        )
    }

    WallpaperBackground(settings = settings) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                if (!isFocusMode) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    persistNow()
                                    onBack()
                                },
                                modifier = Modifier.testTag("editor_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Simpan & Kembali")
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = if (isChapter) "Bab ${chapter?.chapterNumber ?: 1}: $docTitle" else docTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (settings.showWordCountInEditor) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isDirty) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.secondary
                                                )
                                        )
                                        Text(
                                            text = "$wordCount kata • ~${readingMins} mnt • ${if (isDirty) "Menyimpan..." else lastSavedTime}",
                                            style = MaterialTheme.typography.labelSmall.tabularNums(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { isReadMode = !isReadMode },
                                modifier = Modifier.testTag("editor_read_mode_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isReadMode) Icons.Default.Edit else Icons.Default.Visibility,
                                    contentDescription = if (isReadMode) "Mode Tulis" else "Mode Baca"
                                )
                            }
                            IconButton(
                                onClick = { isFocusMode = true },
                                modifier = Modifier.testTag("editor_focus_mode_toggle")
                            ) {
                                Icon(Icons.Default.CenterFocusStrong, contentDescription = "Mode Fokus Zen")
                            }
                            IconButton(onClick = { onShareText(docTitle, textValue.text) }) {
                                Icon(Icons.Default.Share, contentDescription = "Bagikan")
                            }
                            IconButton(onClick = { persistNow() }) {
                                Icon(Icons.Default.Check, contentDescription = "Simpan Manual")
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (!isReadMode) {
                    RichFormattingToolbar(
                        activeFormats = activeTypingFormats,
                        alignment = alignment,
                        canUndo = undoStack.isNotEmpty(),
                        canRedo = redoStack.isNotEmpty(),
                        onToggleFormat = { formatType ->
                            val start = minOf(textValue.selection.start, textValue.selection.end)
                            val end = maxOf(textValue.selection.start, textValue.selection.end)
                            if (start < end) {
                                pushUndoSnapshot()
                                spans = RichTextCodec.toggleFormatOnSelection(
                                    spans = spans,
                                    selStart = start,
                                    selEnd = end,
                                    type = formatType,
                                    textLength = textValue.text.length
                                )
                                activeTypingFormats = RichTextCodec.activeFormatsAtSelection(spans, start, end)
                                isDirty = true
                            } else {
                                activeTypingFormats = if (formatType in activeTypingFormats) {
                                    activeTypingFormats - formatType
                                } else {
                                    activeTypingFormats + formatType
                                }
                            }
                        },
                        onCycleAlignment = {
                            alignment = when (alignment) {
                                TextAlignmentMode.LEFT -> TextAlignmentMode.CENTER
                                TextAlignmentMode.CENTER -> TextAlignmentMode.JUSTIFY
                                TextAlignmentMode.JUSTIFY -> TextAlignmentMode.LEFT
                            }
                            isDirty = true
                        },
                        onInsertBullet = { insertTextAtCursor("\n• ") },
                        onInsertSceneBreak = { insertTextAtCursor("\n\n* * *\n\n") },
                        onInsertDialogueTemplate = { insertTextAtCursor("“”") },
                        onUndo = {
                            val prev = undoStack.removeLastOrNull()
                            if (prev != null) {
                                redoStack.add(EditorSnapshot(textValue.text, spans))
                                textValue = TextFieldValue(prev.text, TextRange(prev.text.length))
                                spans = prev.spans
                                isDirty = true
                            }
                        },
                        onRedo = {
                            val next = redoStack.removeLastOrNull()
                            if (next != null) {
                                undoStack.add(EditorSnapshot(textValue.text, spans))
                                textValue = TextFieldValue(next.text, TextRange(next.text.length))
                                spans = next.spans
                                isDirty = true
                            }
                        },
                        onToggleSearch = { showFindBar = !showFindBar },
                        onOpenAiAssist = {
                            onResetAi()
                            showAiSheet = true
                        },
                        modifier = Modifier
                            .navigationBarsPadding()
                            .imePadding()
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (isFocusMode) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                ) {
                    AnimatedVisibility(visible = showFindBar && !isReadMode && !isFocusMode) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = hairlineBorder(),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = findQuery,
                                        onValueChange = { findQuery = it },
                                        placeholder = { Text("Cari kata...") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = replaceQuery,
                                        onValueChange = { replaceQuery = it },
                                        placeholder = { Text("Ganti jadi...") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { showFindBar = false }) {
                                        Icon(Icons.Default.Close, contentDescription = "Tutup Pencarian")
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (findQuery.isNotBlank()) {
                                                pushUndoSnapshot()
                                                val updated = textValue.text.replace(findQuery, replaceQuery, ignoreCase = true)
                                                spans = RichTextCodec.adjustSpansOnEdit(textValue.text, updated, spans, emptySet())
                                                textValue = TextFieldValue(updated, TextRange(updated.length))
                                                isDirty = true
                                            }
                                        },
                                        enabled = findQuery.isNotBlank()
                                    ) {
                                        Text("Ganti Semua")
                                    }
                                    TextButton(onClick = { findQuery = ""; replaceQuery = "" }) {
                                        Text("Bersihkan")
                                    }
                                }
                            }
                        }
                    }

                    // Document Paper Surface
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isReadMode) {
                            Text(
                                text = docTitle.ifBlank { "Tanpa Judul" },
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = editorFontFamily,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (docSubtitle.isNotBlank()) {
                                Text(
                                    text = docSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val annotated = RichTextCodec.buildStyledAnnotatedString(
                                text = textValue.text.ifBlank { "(Naskah masih kosong)" },
                                spans = spans,
                                baseFontSize = baseFontSize,
                                accentColor = MaterialTheme.colorScheme.primary,
                                quoteBgColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            )
                            Text(
                                text = annotated,
                                style = TextStyle(
                                    fontFamily = editorFontFamily,
                                    fontSize = baseFontSize,
                                    lineHeight = lineHeightSp,
                                    textAlign = alignment.toTextAlign(),
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            // Editable Document Title
                            BasicTextField(
                                value = docTitle,
                                onValueChange = {
                                    docTitle = it
                                    isDirty = true
                                },
                                textStyle = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = editorFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box {
                                        if (docTitle.isEmpty()) {
                                            Text(
                                                text = if (isChapter) "Judul Bab..." else "Judul Catatan...",
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = editorFontFamily,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("editor_title_field")
                            )

                            BasicTextField(
                                value = docSubtitle,
                                onValueChange = {
                                    docSubtitle = it
                                    isDirty = true
                                },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box {
                                        if (docSubtitle.isEmpty()) {
                                            Text(
                                                text = if (isChapter) "Ringkasan adegan bab (opsional)..." else "Subjudul / peran tokoh...",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(4.dp))

                            // Main Word-style Rich Text Canvas
                            BasicTextField(
                                value = textValue,
                                onValueChange = { newVal ->
                                    if (newVal.text != textValue.text) {
                                        pushUndoSnapshot()
                                        spans = RichTextCodec.adjustSpansOnEdit(
                                            oldText = textValue.text,
                                            newText = newVal.text,
                                            oldSpans = spans,
                                            activeTypingFormats = activeTypingFormats
                                        )
                                        isDirty = true
                                    } else if (newVal.selection != textValue.selection) {
                                        activeTypingFormats = RichTextCodec.activeFormatsAtSelection(
                                            spans = spans,
                                            selStart = newVal.selection.start,
                                            selEnd = newVal.selection.end
                                        )
                                    }
                                    textValue = newVal
                                },
                                visualTransformation = visualTransformation,
                                textStyle = TextStyle(
                                    fontFamily = editorFontFamily,
                                    fontSize = baseFontSize,
                                    lineHeight = lineHeightSp,
                                    textAlign = alignment.toTextAlign(),
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 180.dp)) {
                                        if (textValue.text.isEmpty()) {
                                            Text(
                                                text = "Mulai mengetik ceritamu di sini...\nGunakan bilah alat di bawah untuk Tebal, Miring, Judul, Kutipan, atau bantuan Gemini AI.",
                                                style = TextStyle(
                                                    fontFamily = editorFontFamily,
                                                    fontSize = baseFontSize,
                                                    lineHeight = lineHeightSp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                                                )
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_body_field")
                            )
                        }
                    }
                }

                if (isFocusMode) {
                    Surface(
                        onClick = { isFocusMode = false },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = hairlineBorder(),
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.CenterFocusWeak, contentDescription = "Keluar Mode Fokus", modifier = Modifier.size(18.dp))
                            Text(
                                text = "$wordCount kata • Keluar Fokus",
                                style = MaterialTheme.typography.labelMedium.tabularNums()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiSheet) {
        EditorAiBottomSheet(
            aiState = aiState,
            novel = novel,
            currentChapterText = textValue.text,
            onRunAction = onRunAiAction,
            onInsertIntoEditor = { generated ->
                insertTextAtCursor("\n\n$generated")
                showAiSheet = false
            },
            onCopyText = { text ->
                clipboard.setText(AnnotatedString(text))
            },
            onDismiss = { showAiSheet = false }
        )
    }
}

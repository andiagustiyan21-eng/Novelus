package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.NovelAiAction
import com.example.data.local.ChapterEntity
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.StoryNoteEntity
import com.example.data.local.UserEditorSettings
import com.example.editor.RichTextCodec
import com.example.ui.components.ChapterFormDialog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.NoteFormDialog
import com.example.ui.components.PreviewDetailDialog
import com.example.ui.components.WallpaperBackground
import com.example.ui.viewmodel.AiUiState
import com.example.ui.viewmodel.ChatBubble

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    novel: NovelEntity?,
    chapters: List<ChapterEntity>,
    notes: List<StoryNoteEntity>,
    settings: UserEditorSettings,
    aiState: AiUiState,
    chatMessages: List<ChatBubble>,
    sprintMinutes: Int,
    sprintSecondsLeft: Int,
    isSprintRunning: Boolean,
    onBackToLibrary: () -> Unit,
    onOpenChapterEditor: (Long) -> Unit,
    onOpenNoteEditor: (Long) -> Unit,
    onCreateChapter: (title: String, summary: String, status: String, initialText: String) -> Unit,
    onMoveChapter: (chapterId: Long, moveUp: Boolean) -> Unit,
    onDeleteChapter: (Long) -> Unit,
    onCreateNote: (NoteCategory, String, String, String, String) -> Unit,
    onTogglePinNote: (StoryNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onUpdateChapterMetadata: (ChapterEntity) -> Unit,
    onRunAiAction: (NovelAiAction, String) -> Unit,
    onSendChatMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onSetSprintDuration: (Int) -> Unit,
    onToggleSprintTimer: () -> Unit,
    onResetSprintTimer: () -> Unit,
    onShareNovel: () -> Unit,
    onCycleThemeMode: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewChapterDialog by remember { mutableStateOf(false) }
    var showNewNoteDialog by remember { mutableStateOf(false) }
    var activeNoteCategory by remember { mutableStateOf<NoteCategory?>(null) }

    var editingChapterInfo by remember { mutableStateOf<ChapterEntity?>(null) }
    var previewChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var deletingChapter by remember { mutableStateOf<ChapterEntity?>(null) }

    var previewNote by remember { mutableStateOf<StoryNoteEntity?>(null) }
    var deletingNote by remember { mutableStateOf<StoryNoteEntity?>(null) }

    val totalWords = remember(chapters) { chapters.sumOf { it.wordCount } }

    WallpaperBackground(settings = settings) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBackToLibrary,
                            modifier = Modifier.testTag("workspace_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali ke Rak")
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = novel?.title ?: "Naskah Novel",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${chapters.size} Bab • $totalWords kata",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onShareNovel) {
                            Icon(Icons.Default.Share, contentDescription = "Bagikan Naskah")
                        }
                        IconButton(onClick = onCycleThemeMode) {
                            Icon(Icons.Default.Brightness6, contentDescription = "Ganti Mode")
                        }
                        IconButton(onClick = onOpenSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Pengaturan")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                        label = { Text("Naskah") },
                        modifier = Modifier.testTag("nav_tab_chapters")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.AutoStories, contentDescription = null) },
                        label = { Text("Catatan") },
                        modifier = Modifier.testTag("nav_tab_notes")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                        label = { Text("AI Gemini") },
                        modifier = Modifier.testTag("nav_tab_ai")
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Insights, contentDescription = null) },
                        label = { Text("Progres") },
                        modifier = Modifier.testTag("nav_tab_stats")
                    )
                }
            },
            floatingActionButton = {
                when (selectedTab) {
                    0 -> ExtendedFloatingActionButton(
                        onClick = { showNewChapterDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Bab Baru") },
                        modifier = Modifier.testTag("fab_new_chapter")
                    )
                    1 -> ExtendedFloatingActionButton(
                        onClick = { showNewNoteDialog = true },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Catatan Baru") },
                        modifier = Modifier.testTag("fab_new_note")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                when (selectedTab) {
                    0 -> ChaptersTabContent(
                        chapters = chapters,
                        onOpenEditor = onOpenChapterEditor,
                        onPreview = { previewChapter = it },
                        onEditInfo = { editingChapterInfo = it },
                        onMove = onMoveChapter,
                        onDelete = { deletingChapter = it }
                    )
                    1 -> NotesTabContent(
                        notes = notes,
                        selectedCategory = activeNoteCategory,
                        onSelectCategory = { activeNoteCategory = it },
                        onOpenEditor = onOpenNoteEditor,
                        onPreview = { previewNote = it },
                        onTogglePin = onTogglePinNote,
                        onDelete = { deletingNote = it }
                    )
                    2 -> AiStudioTabContent(
                        novel = novel,
                        chapters = chapters,
                        aiState = aiState,
                        chatMessages = chatMessages,
                        onRunAiAction = onRunAiAction,
                        onSaveAsNote = { category, title, content ->
                            onCreateNote(category, title, "Dihasilkan Gemini AI", content, "ai-gemini")
                        },
                        onCreateChapterFromAi = { title, content ->
                            onCreateChapter(title, "Dibuat dengan bantuan Gemini AI", "Draf", content)
                        },
                        onSendChatMessage = onSendChatMessage,
                        onClearChat = onClearChat
                    )
                    3 -> ProgressAndSprintTabContent(
                        novel = novel,
                        chapters = chapters,
                        notes = notes,
                        settings = settings,
                        sprintMinutes = sprintMinutes,
                        sprintSecondsLeft = sprintSecondsLeft,
                        isSprintRunning = isSprintRunning,
                        onSetSprintDuration = onSetSprintDuration,
                        onToggleSprintTimer = onToggleSprintTimer,
                        onResetSprintTimer = onResetSprintTimer
                    )
                }
            }
        }
    }

    if (showNewChapterDialog) {
        ChapterFormDialog(
            onDismiss = { showNewChapterDialog = false },
            onConfirm = { title, summary, status ->
                showNewChapterDialog = false
                onCreateChapter(title, summary, status, "")
            }
        )
    }

    editingChapterInfo?.let { ch ->
        ChapterFormDialog(
            initialChapter = ch,
            onDismiss = { editingChapterInfo = null },
            onConfirm = { title, summary, status ->
                onUpdateChapterMetadata(ch.copy(title = title, summary = summary, status = status))
                editingChapterInfo = null
            }
        )
    }

    previewChapter?.let { ch ->
        PreviewDetailDialog(
            title = "Bab ${ch.chapterNumber}: ${ch.title}",
            subtitle = "${ch.status} • ${ch.wordCount} kata • ~${RichTextCodec.estimateReadingMinutes(ch.wordCount)} mnt baca",
            bodyText = ch.contentText,
            onDismiss = { previewChapter = null },
            onEditClick = {
                val id = ch.id
                previewChapter = null
                onOpenChapterEditor(id)
            }
        )
    }

    deletingChapter?.let { ch ->
        ConfirmDeleteDialog(
            title = "Hapus Bab ${ch.chapterNumber}?",
            message = "Bab \"${ch.title}\" (${ch.wordCount} kata) akan dihapus permanen dari SQLite.",
            onDismiss = { deletingChapter = null },
            onConfirm = {
                onDeleteChapter(ch.id)
                deletingChapter = null
            }
        )
    }

    if (showNewNoteDialog) {
        NoteFormDialog(
            defaultCategory = activeNoteCategory ?: NoteCategory.KARAKTER,
            onDismiss = { showNewNoteDialog = false },
            onConfirm = { cat, title, subtitle, content, tags ->
                showNewNoteDialog = false
                onCreateNote(cat, title, subtitle, content, tags)
            }
        )
    }

    previewNote?.let { note ->
        PreviewDetailDialog(
            title = note.title,
            subtitle = "${NoteCategory.fromName(note.category).label}${if (note.subtitle.isNotBlank()) " • ${note.subtitle}" else ""}",
            bodyText = note.contentText,
            onDismiss = { previewNote = null },
            onEditClick = {
                val id = note.id
                previewNote = null
                onOpenNoteEditor(id)
            }
        )
    }

    deletingNote?.let { note ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan?",
            message = "Catatan \"${note.title}\" akan dihapus permanen.",
            onDismiss = { deletingNote = null },
            onConfirm = {
                onDeleteNote(note.id)
                deletingNote = null
            }
        )
    }
}

@Composable
private fun ChaptersTabContent(
    chapters: List<ChapterEntity>,
    onOpenEditor: (Long) -> Unit,
    onPreview: (ChapterEntity) -> Unit,
    onEditInfo: (ChapterEntity) -> Unit,
    onMove: (Long, Boolean) -> Unit,
    onDelete: (ChapterEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (chapters.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Belum ada bab", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tekan \"Bab Baru\" untuk mulai menulis bab pertama novelmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(chapters, key = { it.id }) { chapter ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEditor(chapter.id) }
                        .testTag("chapter_card_${chapter.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Bab ${chapter.chapterNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = chapter.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val snippet = chapter.summary.ifBlank { chapter.contentText }
                        if (snippet.isNotBlank()) {
                            Text(
                                text = snippet,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${chapter.wordCount} kata • ~${RichTextCodec.estimateReadingMinutes(chapter.wordCount)} mnt",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row {
                                IconButton(
                                    onClick = { onMove(chapter.id, true) },
                                    enabled = chapter.chapterNumber > 1
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Naikkan Bab", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onMove(chapter.id, false) },
                                    enabled = chapter.chapterNumber < chapters.size
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Turunkan Bab", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onPreview(chapter) }) {
                                    Icon(Icons.Default.Visibility, contentDescription = "Lihat Bab", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onEditInfo(chapter) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Info Bab", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDelete(chapter) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus Bab",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesTabContent(
    notes: List<StoryNoteEntity>,
    selectedCategory: NoteCategory?,
    onSelectCategory: (NoteCategory?) -> Unit,
    onOpenEditor: (Long) -> Unit,
    onPreview: (StoryNoteEntity) -> Unit,
    onTogglePin: (StoryNoteEntity) -> Unit,
    onDelete: (StoryNoteEntity) -> Unit
) {
    val filtered = remember(notes, selectedCategory) {
        if (selectedCategory == null) notes
        else notes.filter { it.category == selectedCategory.name }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("Semua (${notes.size})") }
                )
                NoteCategory.entries.forEach { cat ->
                    val count = notes.count { it.category == cat.name }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text("${cat.label} ($count)") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Belum ada catatan di kategori ini", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Simpan profil karakter, peta dunia, garis alur, atau ide riset agar novelmu terstruktur.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { note ->
                val cat = NoteCategory.fromName(note.category)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenEditor(note.id) }
                        .testTag("note_card_${note.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Row {
                                IconButton(onClick = { onTogglePin(note) }) {
                                    Icon(
                                        imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Sematkan Catatan",
                                        tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onPreview(note) }) {
                                    Icon(Icons.Default.Visibility, contentDescription = "Lihat Catatan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onOpenEditor(note.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Catatan", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDelete(note) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Hapus Catatan",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        if (note.subtitle.isNotBlank()) {
                            Text(
                                text = note.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (note.contentText.isNotBlank()) {
                            Text(
                                text = note.contentText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiStudioTabContent(
    novel: NovelEntity?,
    chapters: List<ChapterEntity>,
    aiState: AiUiState,
    chatMessages: List<ChatBubble>,
    onRunAiAction: (NovelAiAction, String) -> Unit,
    onSaveAsNote: (NoteCategory, String, String) -> Unit,
    onCreateChapterFromAi: (String, String) -> Unit,
    onSendChatMessage: (String) -> Unit,
    onClearChat: () -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(0) }
    var promptInput by remember { mutableStateOf("") }
    var chatInput by remember { mutableStateOf("") }
    var savedFeedback by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text("Alat Cepat Novel")
                }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text("Chat Editor AI")
                }
            }
        }

        if (modeIndex == 0) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Studio Gemini • ${novel?.title ?: "Novel"}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = promptInput,
                            onValueChange = { promptInput = it },
                            label = { Text("Tulis ide, potongan adegan, atau arahan untuk Gemini") },
                            placeholder = { Text("Misal: Buatkan karakter antagonis seorang pelukis misterius...") },
                            minLines = 3,
                            maxLines = 5,
                            modifier = Modifier.fillMaxWidth().testTag("ai_studio_prompt_input")
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NovelAiAction.entries.forEach { action ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        savedFeedback = null
                                        val fallbackContext = chapters.lastOrNull()?.contentText.orEmpty()
                                        val combined = promptInput.ifBlank { fallbackContext }
                                        onRunAiAction(action, combined)
                                    },
                                    label = { Text(action.title) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                when (aiState) {
                    AiUiState.Idle -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pilih salah satu tombol di atas untuk menghasilkan karakter, ide plot twist, dialog, atau kelanjutan cerita dengan Gemini.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    AiUiState.Loading -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp))
                                Text("Menghubungi Gemini AI...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is AiUiState.Streaming, is AiUiState.Success -> {
                        val text = if (aiState is AiUiState.Streaming) aiState.text else (aiState as AiUiState.Success).text
                        val title = if (aiState is AiUiState.Streaming) aiState.actionTitle else (aiState as AiUiState.Success).actionTitle
                        val canSaveNote = if (aiState is AiUiState.Streaming) aiState.canSaveAsNote else (aiState as AiUiState.Success).canSaveAsNote
                        val isDone = aiState is AiUiState.Success

                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(18.dp),
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(text = text, style = MaterialTheme.typography.bodyLarge)

                                if (savedFeedback != null) {
                                    Text(
                                        text = savedFeedback.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }

                                if (isDone) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(onClick = {
                                            clipboard.setText(AnnotatedString(text))
                                            savedFeedback = "Teks disalin ke papan klip."
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.size(6.dp))
                                            Text("Salin")
                                        }
                                        if (canSaveNote) {
                                            Button(onClick = {
                                                val cat = if (title.contains("Karakter")) NoteCategory.KARAKTER else NoteCategory.DUNIA
                                                onSaveAsNote(cat, "$title (AI)", text)
                                                savedFeedback = "Tersimpan ke Catatan ${cat.label}!"
                                            }) {
                                                Text("Simpan ke Catatan")
                                            }
                                        } else {
                                            Button(onClick = {
                                                onCreateChapterFromAi("Draf AI: $title", text)
                                                savedFeedback = "Disimpan sebagai Bab baru di Naskah!"
                                            }) {
                                                Text("Jadikan Bab Baru")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    is AiUiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Diskusi Kreatif dengan Gemini",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (chatMessages.isNotEmpty()) {
                        OutlinedButton(onClick = onClearChat) {
                            Text("Bersihkan")
                        }
                    }
                }
            }

            if (chatMessages.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Tanyakan apa saja tentang novel \"${novel?.title ?: "kamu"}\":",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val starters = listOf(
                                "Bantu perkuat motivasi tokoh utama",
                                "Berikan ide konflik untuk bab berikutnya",
                                "Kritik dan saran untuk sinopsis novel ini"
                            )
                            starters.forEach { suggestion ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onSendChatMessage(suggestion) },
                                    label = { Text(suggestion) }
                                )
                            }
                        }
                    }
                }
            } else {
                items(chatMessages, key = { it.id }) { msg ->
                    val alignEnd = msg.isUser
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (alignEnd) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                            },
                            contentColor = if (alignEnd) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.widthIn(max = 520.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text.ifBlank { if (msg.isStreaming) "Mengetik..." else "" },
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (!msg.isUser && !msg.isStreaming && msg.text.isNotBlank()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        IconButton(onClick = { clipboard.setText(AnnotatedString(msg.text)) }) {
                                            Icon(
                                                Icons.Default.ContentCopy,
                                                contentDescription = "Salin balasan AI",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Tanya Gemini tentang ceritamu...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                val text = chatInput
                                chatInput = ""
                                onSendChatMessage(text)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim Pesan",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressAndSprintTabContent(
    novel: NovelEntity?,
    chapters: List<ChapterEntity>,
    notes: List<StoryNoteEntity>,
    settings: UserEditorSettings,
    sprintMinutes: Int,
    sprintSecondsLeft: Int,
    isSprintRunning: Boolean,
    onSetSprintDuration: (Int) -> Unit,
    onToggleSprintTimer: () -> Unit,
    onResetSprintTimer: () -> Unit
) {
    val totalWords = chapters.sumOf { it.wordCount }
    val target = novel?.targetWords?.coerceAtLeast(1) ?: 40000
    val progress = (totalWords.toFloat() / target).coerceIn(0f, 1f)
    val percent = (progress * 100).toInt()
    val mins = sprintSecondsLeft / 60
    val secs = sprintSecondsLeft % 60
    val timeText = "%02d:%02d".format(mins, secs)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Progres Naskah Novel", style = MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$totalWords kata tertulis", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text("$percent% dari $target", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = "Estimasi durasi baca: ~${RichTextCodec.estimateReadingMinutes(totalWords)} menit • Target harian: ${settings.dailyWordGoal} kata",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Sprint Menulis Fokus", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(10, 15, 25, 45).forEach { m ->
                            FilterChip(
                                selected = sprintMinutes == m,
                                onClick = { onSetSprintDuration(m) },
                                label = { Text("${m}m") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onToggleSprintTimer, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isSprintRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(if (isSprintRunning) "Jeda" else "Mulai Sprint")
                        }
                        OutlinedButton(onClick = onResetSprintTimer) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Timer", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Ringkasan Catatan Cerita", style = MaterialTheme.typography.titleMedium)
                    NoteCategory.entries.forEach { cat ->
                        val count = notes.count { it.category == cat.name }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat.label, style = MaterialTheme.typography.bodyMedium)
                            Text("$count catatan", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.data.local.AppThemeMode
import com.example.editor.RichTextCodec
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.NaskahKuTheme
import com.example.ui.viewmodel.NaskahViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            NaskahKuApp()
        }
    }
}

@Composable
fun NaskahKuApp(viewModel: NaskahViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val todayWords by viewModel.todayWordsWritten.collectAsStateWithLifecycle()
    val fontImportMessage by viewModel.fontImportMessage.collectAsStateWithLifecycle()
    val novels by viewModel.novels.collectAsStateWithLifecycle()
    val allChapters by viewModel.allChapters.collectAsStateWithLifecycle()
    val allNotes by viewModel.allNotes.collectAsStateWithLifecycle()
    val activeNovel by viewModel.activeNovel.collectAsStateWithLifecycle()
    val activeChapters by viewModel.activeChapters.collectAsStateWithLifecycle()
    val activeNotes by viewModel.activeNotes.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val sprintMinutes by viewModel.sprintMinutes.collectAsStateWithLifecycle()
    val sprintSecondsLeft by viewModel.sprintSecondsLeft.collectAsStateWithLifecycle()
    val isSprintRunning by viewModel.isSprintRunning.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun cycleThemeMode() {
        val next = when (settings.themeMode) {
            AppThemeMode.LIGHT -> AppThemeMode.SEPIA
            AppThemeMode.SEPIA -> AppThemeMode.DARK
            AppThemeMode.DARK -> AppThemeMode.LIGHT
            AppThemeMode.SYSTEM -> AppThemeMode.SEPIA
        }
        viewModel.setThemeMode(next)
    }

    NaskahKuTheme(
        themeMode = settings.themeMode,
        accentPreset = settings.accentPreset,
        customAccentHex = settings.customAccentColorHex,
        uiFontSelection = settings.uiFontSelection,
        importedFonts = settings.importedFonts
    ) {
        NavHost(
            navController = navController,
            startDestination = "library"
        ) {
            composable("library") {
                LaunchedEffect(Unit) {
                    viewModel.refreshTodayDate()
                }
                LibraryScreen(
                    novels = novels,
                    todayWords = todayWords,
                    settings = settings,
                    onOpenNovel = { novelId ->
                        viewModel.selectNovel(novelId)
                        navController.navigate("workspace/$novelId")
                    },
                    onCreateNovel = { title, author, genre, synopsis, target, status, colorHex ->
                        viewModel.createNovel(title, author, genre, synopsis, target, status, colorHex) { newId ->
                            navController.navigate("workspace/$newId")
                        }
                    },
                    onUpdateNovel = { viewModel.updateNovel(it) },
                    onDeleteNovel = { viewModel.deleteNovel(it) },
                    onSetDailyWordGoal = { viewModel.setDailyWordGoal(it) },
                    onCycleThemeMode = { cycleThemeMode() },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable(
                route = "workspace/{novelId}",
                arguments = listOf(navArgument("novelId") { type = NavType.LongType })
            ) { backStackEntry ->
                val novelId = backStackEntry.arguments?.getLong("novelId") ?: return@composable
                LaunchedEffect(novelId) {
                    viewModel.selectNovel(novelId)
                }
                WorkspaceScreen(
                    novel = activeNovel,
                    chapters = activeChapters,
                    notes = activeNotes,
                    settings = settings,
                    aiState = aiState,
                    chatMessages = chatMessages,
                    sprintMinutes = sprintMinutes,
                    sprintSecondsLeft = sprintSecondsLeft,
                    isSprintRunning = isSprintRunning,
                    onBackToLibrary = { navController.popBackStack() },
                    onOpenChapterEditor = { chapterId ->
                        navController.navigate("editor/chapter/$chapterId")
                    },
                    onOpenNoteEditor = { noteId ->
                        navController.navigate("editor/note/$noteId")
                    },
                    onCreateChapter = { title, summary, status, initialText ->
                        viewModel.createChapter(novelId, title, summary, status, initialText) { newChapterId ->
                            navController.navigate("editor/chapter/$newChapterId")
                        }
                    },
                    onMoveChapter = { chapterId, moveUp ->
                        viewModel.moveChapter(novelId, chapterId, moveUp)
                    },
                    onDeleteChapter = { viewModel.deleteChapter(it) },
                    onCreateNote = { category, title, subtitle, content, tags ->
                        viewModel.createNote(novelId, category, title, subtitle, content, tags)
                    },
                    onTogglePinNote = { viewModel.togglePinNote(it) },
                    onDeleteNote = { viewModel.deleteNote(it) },
                    onUpdateChapterMetadata = { ch ->
                        viewModel.saveChapter(
                            chapterId = ch.id,
                            title = ch.title,
                            summary = ch.summary,
                            status = ch.status,
                            contentText = ch.contentText,
                            spans = RichTextCodec.deserializeSpans(ch.spansJson),
                            alignment = ch.alignment
                        )
                    },
                    onRunAiAction = { action, excerpt ->
                        viewModel.runNovelAiAction(action, activeNovel, excerpt)
                    },
                    onSendChatMessage = { msg ->
                        viewModel.sendChatMessage(activeNovel, msg)
                    },
                    onClearChat = { viewModel.clearChatHistory() },
                    onSetSprintDuration = { viewModel.setSprintDuration(it) },
                    onToggleSprintTimer = { viewModel.toggleSprintTimer() },
                    onResetSprintTimer = { viewModel.resetSprintTimer() },
                    onShareNovel = {
                        scope.launch {
                            val exportText = viewModel.getFullNovelExportText(novelId)
                            sharePlainText(context, activeNovel?.title ?: "Naskah Novel", exportText)
                        }
                    },
                    onCycleThemeMode = { cycleThemeMode() },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }

            composable(
                route = "editor/chapter/{chapterId}",
                arguments = listOf(navArgument("chapterId") { type = NavType.LongType })
            ) { backStackEntry ->
                val chapterId = backStackEntry.arguments?.getLong("chapterId") ?: return@composable
                val chapter by viewModel.observeChapter(chapterId).collectAsStateWithLifecycle(initialValue = null)
                LaunchedEffect(chapter?.novelId) {
                    chapter?.novelId?.let { viewModel.selectNovel(it) }
                }
                EditorScreen(
                    isChapter = true,
                    novel = activeNovel,
                    chapter = chapter,
                    note = null,
                    settings = settings,
                    aiState = aiState,
                    onSaveChapter = { id, title, summary, status, content, spans, alignment ->
                        viewModel.saveChapter(id, title, summary, status, content, spans, alignment)
                    },
                    onSaveNote = { _, _, _, _, _, _, _, _ -> },
                    onRunAiAction = { action, excerpt ->
                        viewModel.runNovelAiAction(action, activeNovel, excerpt)
                    },
                    onResetAi = { viewModel.resetAiState() },
                    onShareText = { title, body -> sharePlainText(context, title, body) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = "editor/note/{noteId}",
                arguments = listOf(navArgument("noteId") { type = NavType.LongType })
            ) { backStackEntry ->
                val noteId = backStackEntry.arguments?.getLong("noteId") ?: return@composable
                val note by viewModel.observeNote(noteId).collectAsStateWithLifecycle(initialValue = null)
                LaunchedEffect(note?.novelId) {
                    note?.novelId?.let { viewModel.selectNovel(it) }
                }
                EditorScreen(
                    isChapter = false,
                    novel = activeNovel,
                    chapter = null,
                    note = note,
                    settings = settings,
                    aiState = aiState,
                    onSaveChapter = { _, _, _, _, _, _, _ -> },
                    onSaveNote = { id, category, title, subtitle, content, spans, tags, isPinned ->
                        viewModel.saveNote(id, category, title, subtitle, content, spans, tags, isPinned)
                    },
                    onRunAiAction = { action, excerpt ->
                        viewModel.runNovelAiAction(action, activeNovel, excerpt)
                    },
                    onResetAi = { viewModel.resetAiState() },
                    onShareText = { title, body -> sharePlainText(context, title, body) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable("settings") {
                SettingsScreen(
                    settings = settings,
                    fontImportMessage = fontImportMessage,
                    novels = novels,
                    allChapters = allChapters,
                    allNotes = allNotes,
                    onBack = { navController.popBackStack() },
                    onSetThemeMode = { viewModel.setThemeMode(it) },
                    onSetAccentPreset = { viewModel.setAccentPreset(it) },
                    onSetCustomAccentColor = { viewModel.setCustomAccentColor(it) },
                    onSetWallpaperOption = { viewModel.setWallpaperOption(it) },
                    onPickCustomWallpaperUri = { viewModel.setCustomWallpaper(it) },
                    onSetWallpaperAlpha = { viewModel.setWallpaperOverlayAlpha(it) },
                    onSetUiFontSelection = { viewModel.setUiFontSelection(it) },
                    onSetEditorFontSelection = { viewModel.setEditorFontSelection(it) },
                    onImportFontUri = { uri, applyToEditor -> viewModel.importCustomFont(uri, applyToEditor) },
                    onDeleteImportedFont = { viewModel.deleteImportedFont(it) },
                    onClearFontImportMessage = { viewModel.clearFontImportMessage() },
                    onSetFontSizeSp = { viewModel.setFontSizeSp(it) },
                    onSetLineHeightMult = { viewModel.setLineHeightMultiplier(it) },
                    onSetDailyWordGoal = { viewModel.setDailyWordGoal(it) },
                    onSetShowWordCount = { viewModel.setShowWordCountInEditor(it) },
                    onUpdateNovel = { viewModel.updateNovel(it) },
                    onDeleteNovel = { viewModel.deleteNovel(it) },
                    onUpdateChapter = { ch ->
                        viewModel.saveChapter(
                            chapterId = ch.id,
                            title = ch.title,
                            summary = ch.summary,
                            status = ch.status,
                            contentText = ch.contentText,
                            spans = RichTextCodec.deserializeSpans(ch.spansJson),
                            alignment = ch.alignment
                        )
                    },
                    onOpenChapterEditor = { novelId, chapterId ->
                        viewModel.selectNovel(novelId)
                        navController.navigate("editor/chapter/$chapterId")
                    },
                    onDeleteChapter = { viewModel.deleteChapter(it) },
                    onUpdateNote = { n ->
                        viewModel.saveNote(
                            noteId = n.id,
                            category = com.example.data.local.NoteCategory.fromName(n.category),
                            title = n.title,
                            subtitle = n.subtitle,
                            contentText = n.contentText,
                            spans = RichTextCodec.deserializeSpans(n.spansJson),
                            tags = n.tags,
                            isPinned = n.isPinned
                        )
                    },
                    onOpenNoteEditor = { novelId, noteId ->
                        viewModel.selectNovel(novelId)
                        navController.navigate("editor/note/$noteId")
                    },
                    onDeleteNote = { viewModel.deleteNote(it) }
                )
            }
        }
    }
}

private fun sharePlainText(context: Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Bagikan Naskah"))
}

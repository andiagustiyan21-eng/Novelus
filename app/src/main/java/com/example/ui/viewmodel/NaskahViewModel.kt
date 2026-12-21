package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiWritingService
import com.example.ai.NovelAiAction
import com.example.data.local.AppThemeMode
import com.example.data.local.ChapterEntity
import com.example.data.local.EditorFontOption
import com.example.data.local.ImportedFont
import com.example.data.local.NaskahDatabase
import com.example.data.local.NaskahRepository
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.NovelWithStats
import com.example.data.local.PreferencesManager
import com.example.data.local.StoryNoteEntity
import com.example.data.local.ThemeAccentPreset
import com.example.data.local.UserEditorSettings
import com.example.data.local.WallpaperOption
import com.example.editor.FormatSpan
import com.example.ui.theme.evictCachedFont
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "NaskahViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String, val actionTitle: String, val canSaveAsNote: Boolean) : AiUiState
    data class Success(val text: String, val actionTitle: String, val canSaveAsNote: Boolean) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ChatBubble(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

class NaskahViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NaskahDatabase.getInstance(application)
    private val prefs = PreferencesManager(application)
    private val repository = NaskahRepository(application, database, prefs)
    private val geminiService = GeminiWritingService()

    val settings: StateFlow<UserEditorSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserEditorSettings()
    )

    private val _currentDateIso = MutableStateFlow(NaskahRepository.currentDateIso())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val todayWordsWritten: StateFlow<Int> = _currentDateIso.flatMapLatest { dateIso ->
        repository.observeWordsForDate(dateIso)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    private val _fontImportMessage = MutableStateFlow<String?>(null)
    val fontImportMessage: StateFlow<String?> = _fontImportMessage.asStateFlow()

    val novels: StateFlow<List<NovelWithStats>> = repository.allNovelsWithStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allChapters: StateFlow<List<ChapterEntity>> = repository.allChapters.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allNotes: StateFlow<List<StoryNoteEntity>> = repository.allNotes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _activeNovelId = MutableStateFlow<Long?>(null)
    val activeNovelId: StateFlow<Long?> = _activeNovelId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeNovel: StateFlow<NovelEntity?> = _activeNovelId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.observeNovel(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeChapters: StateFlow<List<ChapterEntity>> = _activeNovelId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeChapters(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeNotes: StateFlow<List<StoryNoteEntity>> = _activeNovelId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.observeNotes(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatBubble>>(emptyList())
    val chatMessages: StateFlow<List<ChatBubble>> = _chatMessages.asStateFlow()
    private val chatHistory = mutableListOf<Content>()
    private var aiJob: Job? = null

    // Writing Sprint Timer
    private val _sprintMinutes = MutableStateFlow(15)
    val sprintMinutes: StateFlow<Int> = _sprintMinutes.asStateFlow()
    private val _sprintSecondsLeft = MutableStateFlow(15 * 60)
    val sprintSecondsLeft: StateFlow<Int> = _sprintSecondsLeft.asStateFlow()
    private val _isSprintRunning = MutableStateFlow(false)
    val isSprintRunning: StateFlow<Boolean> = _isSprintRunning.asStateFlow()
    private var sprintJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        // Automatically roll over daily word log if midnight passes while app stays open
        viewModelScope.launch {
            while (true) {
                delay(60_000L)
                val today = NaskahRepository.currentDateIso()
                if (_currentDateIso.value != today) {
                    _currentDateIso.value = today
                }
            }
        }
    }

    fun refreshTodayDate() {
        val today = NaskahRepository.currentDateIso()
        if (_currentDateIso.value != today) {
            _currentDateIso.value = today
        }
    }

    fun selectNovel(novelId: Long?) {
        _activeNovelId.value = novelId
    }

    fun observeChapter(chapterId: Long) = repository.observeChapter(chapterId)
    fun observeNote(noteId: Long) = repository.observeNote(noteId)

    // --- Novel CRUD ---
    fun createNovel(
        title: String,
        author: String,
        genre: String,
        synopsis: String,
        targetWords: Int,
        status: String,
        coverColorHex: Long,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createNovel(title, author, genre, synopsis, targetWords, status, coverColorHex)
            _activeNovelId.value = id
            onCreated(id)
        }
    }

    fun updateNovel(novel: NovelEntity) {
        viewModelScope.launch { repository.updateNovel(novel) }
    }

    fun deleteNovel(novelId: Long) {
        viewModelScope.launch {
            if (_activeNovelId.value == novelId) {
                _activeNovelId.value = null
            }
            repository.deleteNovel(novelId)
        }
    }

    // --- Chapter CRUD ---
    fun createChapter(
        novelId: Long,
        title: String,
        summary: String,
        status: String = "Draf",
        initialText: String = "",
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            refreshTodayDate()
            val id = repository.createChapter(novelId, title, summary, status, initialText)
            onCreated(id)
        }
    }

    fun saveChapter(
        chapterId: Long,
        title: String,
        summary: String,
        status: String,
        contentText: String,
        spans: List<FormatSpan>,
        alignment: String
    ) {
        viewModelScope.launch {
            refreshTodayDate()
            repository.saveChapterContent(chapterId, title, summary, status, contentText, spans, alignment)
        }
    }

    fun moveChapter(novelId: Long, chapterId: Long, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveChapter(novelId, chapterId, moveUp)
        }
    }

    fun deleteChapter(chapterId: Long) {
        viewModelScope.launch { repository.deleteChapter(chapterId) }
    }

    // --- Story Note CRUD ---
    fun createNote(
        novelId: Long,
        category: NoteCategory,
        title: String,
        subtitle: String,
        contentText: String,
        tags: String,
        isPinned: Boolean = false,
        onCreated: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.createNote(novelId, category, title, subtitle, contentText, tags, isPinned)
            onCreated(id)
        }
    }

    fun saveNote(
        noteId: Long,
        category: NoteCategory,
        title: String,
        subtitle: String,
        contentText: String,
        spans: List<FormatSpan>,
        tags: String,
        isPinned: Boolean
    ) {
        viewModelScope.launch {
            repository.saveNote(noteId, category, title, subtitle, contentText, spans, tags, isPinned)
        }
    }

    fun togglePinNote(note: StoryNoteEntity) {
        viewModelScope.launch { repository.togglePinNote(note) }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch { repository.deleteNote(noteId) }
    }

    suspend fun getFullNovelExportText(novelId: Long): String =
        repository.getFullNovelExportText(novelId)

    // --- Settings & Appearance ---
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setAccentPreset(preset: ThemeAccentPreset) {
        viewModelScope.launch { prefs.setAccentPreset(preset) }
    }

    fun setCustomAccentColor(argbHex: Long) {
        viewModelScope.launch { prefs.setCustomAccentColor(argbHex) }
    }

    fun setWallpaperOption(option: WallpaperOption) {
        viewModelScope.launch { prefs.setWallpaperOption(option) }
    }

    fun setCustomWallpaper(uri: Uri) {
        viewModelScope.launch { repository.saveCustomWallpaperFromUri(uri) }
    }

    fun setWallpaperOverlayAlpha(alpha: Float) {
        viewModelScope.launch { prefs.setWallpaperOverlayAlpha(alpha) }
    }

    fun setUiFontSelection(selectionKey: String) {
        viewModelScope.launch { prefs.setUiFontSelection(selectionKey) }
    }

    fun setEditorFontSelection(selectionKey: String) {
        viewModelScope.launch { prefs.setEditorFontSelection(selectionKey) }
    }

    fun setEditorFont(font: EditorFontOption) {
        viewModelScope.launch { prefs.setEditorFont(font) }
    }

    fun importCustomFont(uri: Uri, applyToEditor: Boolean = true) {
        viewModelScope.launch {
            val result = repository.importCustomFontFromUri(uri)
            result.onSuccess { font ->
                if (applyToEditor) {
                    prefs.setEditorFontSelection(font.toSelectionKey())
                } else {
                    prefs.setUiFontSelection(font.toSelectionKey())
                }
                _fontImportMessage.value = "Font \"${font.displayName}\" berhasil diimpor."
            }.onFailure { err ->
                _fontImportMessage.value = err.message ?: "Gagal mengimpor file font."
            }
        }
    }

    fun deleteImportedFont(font: ImportedFont) {
        viewModelScope.launch {
            evictCachedFont(font.filePath)
            repository.deleteImportedFont(font)
            _fontImportMessage.value = "Font \"${font.displayName}\" dihapus."
        }
    }

    fun clearFontImportMessage() {
        _fontImportMessage.value = null
    }

    fun setFontSizeSp(size: Float) {
        viewModelScope.launch { prefs.setFontSizeSp(size) }
    }

    fun setLineHeightMultiplier(multiplier: Float) {
        viewModelScope.launch { prefs.setLineHeightMultiplier(multiplier) }
    }

    fun setDailyWordGoal(goal: Int) {
        viewModelScope.launch { prefs.setDailyWordGoal(goal) }
    }

    fun setShowWordCountInEditor(show: Boolean) {
        viewModelScope.launch { prefs.setShowWordCount(show) }
    }

    // --- Writing Sprint Timer ---
    fun setSprintDuration(minutes: Int) {
        sprintJob?.cancel()
        _isSprintRunning.value = false
        _sprintMinutes.value = minutes
        _sprintSecondsLeft.value = minutes * 60
    }

    fun toggleSprintTimer() {
        if (_isSprintRunning.value) {
            sprintJob?.cancel()
            _isSprintRunning.value = false
        } else {
            if (_sprintSecondsLeft.value <= 0) {
                _sprintSecondsLeft.value = _sprintMinutes.value * 60
            }
            _isSprintRunning.value = true
            sprintJob = viewModelScope.launch {
                while (_sprintSecondsLeft.value > 0 && _isSprintRunning.value) {
                    delay(1000L)
                    _sprintSecondsLeft.value = (_sprintSecondsLeft.value - 1).coerceAtLeast(0)
                }
                _isSprintRunning.value = false
            }
        }
    }

    fun resetSprintTimer() {
        sprintJob?.cancel()
        _isSprintRunning.value = false
        _sprintSecondsLeft.value = _sprintMinutes.value * 60
    }

    // --- Gemini AI Writing Assistant ---
    fun resetAiState() {
        aiJob?.cancel()
        _aiState.value = AiUiState.Idle
    }

    fun runNovelAiAction(
        action: NovelAiAction,
        novel: NovelEntity?,
        excerptOrInstruction: String
    ) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            val contextHeader = buildString {
                if (novel != null) {
                    appendLine("Judul Novel: ${novel.title}")
                    appendLine("Genre: ${novel.genre}")
                    if (novel.synopsis.isNotBlank()) {
                        appendLine("Sinopsis: ${novel.synopsis}")
                    }
                }
            }
            val snippet = excerptOrInstruction.trim().takeLast(2500)
            val prompt = when (action) {
                NovelAiAction.CONTINUE_SCENE -> """
                    $contextHeader
                    Cuplikan naskah saat ini:
                    "$snippet"
                    
                    Tugas: Lanjutkan adegan atau paragraf di atas dalam 2-3 paragraf novel berbahasa Indonesia yang mengalir mulus, menjaga sudut pandang dan suasana yang sama.
                """.trimIndent()

                NovelAiAction.POLISH_PROSE -> """
                    $contextHeader
                    Teks yang ingin dipoles:
                    "$snippet"
                    
                    Tugas: Poles kembali paragraf di atas agar diksinya lebih puitis namun tetap natural, perbaiki ritme kalimat, dan perkuat efek emosionalnya tanpa mengubah makna inti.
                """.trimIndent()

                NovelAiAction.BRAINSTORM_TWIST -> """
                    $contextHeader
                    Situasi/catatan cerita:
                    "$snippet"
                    
                    Tugas: Berikan 3 ide kelanjutan alur atau plot twist yang segar, logis, dan memicu konflik menarik untuk novel ini.
                """.trimIndent()

                NovelAiAction.CREATE_CHARACTER -> """
                    $contextHeader
                    Arahan tokoh: "${snippet.ifBlank { "Buat tokoh baru yang cocok dengan cerita ini" }}"
                    
                    Tugas: Rancang profil karakter novel lengkap meliputi: Nama Lengkap, Peran, Ciri Fisik & Sifat Utama, Latar Belakang Singkat, Tujuan, dan Konflik/Rahasia Batin.
                """.trimIndent()

                NovelAiAction.WORLDBUILDING -> """
                    $contextHeader
                    Fokus latar/dunia: "${snippet.ifBlank { "Kembangkan salah satu lokasi atau elemen dunia utama novel ini" }}"
                    
                    Tugas: Uraikan deskripsi latar tempat/dunia cerita secara sensoris (visual, suara, aroma, atmosfer) beserta detail sejarah atau aturan uniknya.
                """.trimIndent()

                NovelAiAction.WRITE_DIALOGUE -> """
                    $contextHeader
                    Konteks adegan/konflik:
                    "$snippet"
                    
                    Tugas: Tuliskan dialog yang tajam dan emosional antara para tokoh di adegan ini beserta narasi gerak tubuh singkat di sela dialog.
                """.trimIndent()
            }

            try {
                var latestText = ""
                geminiService.streamActionPrompt(prompt).collect { accumulated ->
                    latestText = accumulated
                    _aiState.value = AiUiState.Streaming(
                        text = accumulated,
                        actionTitle = action.title,
                        canSaveAsNote = action.isNoteSaveable
                    )
                }
                if (latestText.isNotBlank()) {
                    _aiState.value = AiUiState.Success(
                        text = latestText,
                        actionTitle = action.title,
                        canSaveAsNote = action.isNoteSaveable
                    )
                } else {
                    _aiState.value = AiUiState.Error("Gemini tidak mengembalikan teks.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini AI action timed out", e)
                _aiState.value = AiUiState.Error("Waktu permintaan ke Gemini habis. Coba lagi sebentar.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini AI action failed", e)
                _aiState.value = AiUiState.Error(
                    e.localizedMessage ?: "Gagal terhubung ke asisten Gemini."
                )
            }
        }
    }

    fun sendChatMessage(novel: NovelEntity?, userText: String) {
        val clean = userText.trim()
        if (clean.isBlank()) return

        aiJob?.cancel()
        val userBubble = ChatBubble(isUser = true, text = clean)
        val modelBubbleId = System.nanoTime()
        _chatMessages.value = _chatMessages.value + userBubble + ChatBubble(
            id = modelBubbleId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        val contextualPrompt = if (chatHistory.isEmpty() && novel != null) {
            "[Konteks Novel: ${novel.title} (${novel.genre}). Sinopsis: ${novel.synopsis}]\n\n$clean"
        } else {
            clean
        }

        aiJob = viewModelScope.launch {
            try {
                var replyText = ""
                geminiService.streamChatMessage(chatHistory.toList(), contextualPrompt).collect { partial ->
                    replyText = partial
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == modelBubbleId) msg.copy(text = partial, isStreaming = true) else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == modelBubbleId) msg.copy(text = replyText, isStreaming = false) else msg
                }
                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(contextualPrompt) })
                    chatHistory.add(content("model") { text(replyText) })
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == modelBubbleId) {
                        msg.copy(text = "Waktu tunggu habis. Silakan kirim ulang pertanyaanmu.", isStreaming = false)
                    } else msg
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed", e)
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == modelBubbleId) {
                        msg.copy(
                            text = "Gagal terhubung ke Gemini: ${e.localizedMessage ?: "Kesalahan jaringan/App Check"}",
                            isStreaming = false
                        )
                    } else msg
                }
            }
        }
    }

    fun clearChatHistory() {
        chatHistory.clear()
        _chatMessages.value = emptyList()
    }
}

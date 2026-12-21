package com.example.data.local

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import com.example.editor.FormatSpan
import com.example.editor.RichTextCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NaskahRepository(
    private val context: Context,
    private val database: NaskahDatabase,
    val preferences: PreferencesManager
) {
    private val novelDao = database.novelDao()
    private val chapterDao = database.chapterDao()
    private val storyNoteDao = database.storyNoteDao()
    private val dailyLogDao = database.dailyWritingLogDao()

    val allNovelsWithStats: Flow<List<NovelWithStats>> = combine(
        novelDao.observeAllNovels(),
        chapterDao.observeAllChapters(),
        storyNoteDao.observeAllNotes()
    ) { novels, chapters, notes ->
        val chaptersByNovel = chapters.groupBy { it.novelId }
        val notesByNovel = notes.groupBy { it.novelId }
        novels.map { novel ->
            val nChapters = chaptersByNovel[novel.id].orEmpty()
            val nNotes = notesByNovel[novel.id].orEmpty()
            NovelWithStats(
                novel = novel,
                chapterCount = nChapters.size,
                totalWords = nChapters.sumOf { it.wordCount },
                noteCount = nNotes.size
            )
        }
    }

    val allChapters: Flow<List<ChapterEntity>> = chapterDao.observeAllChapters()
    val allNotes: Flow<List<StoryNoteEntity>> = storyNoteDao.observeAllNotes()

    fun observeWordsForDate(dateIso: String): Flow<Int> =
        dailyLogDao.observeWordsForDate(dateIso).map { it ?: 0 }

    fun observeNovel(novelId: Long): Flow<NovelEntity?> = novelDao.observeNovelById(novelId)
    fun observeChapters(novelId: Long): Flow<List<ChapterEntity>> = chapterDao.observeChaptersForNovel(novelId)
    fun observeNotes(novelId: Long): Flow<List<StoryNoteEntity>> = storyNoteDao.observeNotesForNovel(novelId)
    fun observeChapter(chapterId: Long): Flow<ChapterEntity?> = chapterDao.observeChapterById(chapterId)
    fun observeNote(noteId: Long): Flow<StoryNoteEntity?> = storyNoteDao.observeNoteById(noteId)

    suspend fun ensureSeeded() {
        NaskahDatabase.seedStarterNovelIfEmpty(database)
    }

    suspend fun createNovel(
        title: String,
        author: String,
        genre: String,
        synopsis: String,
        targetWords: Int,
        status: String,
        coverColorHex: Long
    ): Long {
        val now = System.currentTimeMillis()
        val id = novelDao.insertNovel(
            NovelEntity(
                title = title.trim(),
                author = author.trim().ifBlank { "Penulis" },
                genre = genre.trim().ifBlank { "Fiksi" },
                synopsis = synopsis.trim(),
                targetWords = targetWords.coerceAtLeast(1000),
                status = status,
                coverColorHex = coverColorHex,
                createdAt = now,
                updatedAt = now
            )
        )
        // Automatically create Chapter 1 so the user can start writing immediately
        chapterDao.insertChapter(
            ChapterEntity(
                novelId = id,
                chapterNumber = 1,
                title = "Bab Pembuka",
                summary = "Awal kisah dimulai.",
                contentText = "",
                spansJson = "[]",
                alignment = "LEFT",
                wordCount = 0,
                status = "Draf",
                updatedAt = now
            )
        )
        return id
    }

    suspend fun updateNovel(novel: NovelEntity) {
        novelDao.updateNovel(novel.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNovel(novelId: Long) {
        novelDao.deleteNovelById(novelId)
    }

    suspend fun createChapter(
        novelId: Long,
        title: String,
        summary: String,
        status: String = "Draf",
        initialText: String = ""
    ): Long {
        val nextNum = chapterDao.getMaxChapterNumber(novelId) + 1
        val now = System.currentTimeMillis()
        val initialWords = RichTextCodec.countWords(initialText)
        val chapterId = chapterDao.insertChapter(
            ChapterEntity(
                novelId = novelId,
                chapterNumber = nextNum,
                title = title.trim().ifBlank { "Bab $nextNum" },
                summary = summary.trim(),
                contentText = initialText,
                spansJson = "[]",
                alignment = "LEFT",
                wordCount = initialWords,
                status = status,
                updatedAt = now
            )
        )
        if (initialWords > 0) {
            recordWordsAdded(initialWords)
        }
        touchNovel(novelId)
        return chapterId
    }

    suspend fun saveChapterContent(
        chapterId: Long,
        title: String,
        summary: String,
        status: String,
        contentText: String,
        spans: List<FormatSpan>,
        alignment: String
    ) {
        val existing = chapterDao.getChapterById(chapterId) ?: return
        val now = System.currentTimeMillis()
        val newWordCount = RichTextCodec.countWords(contentText)
        val addedWords = (newWordCount - existing.wordCount).coerceAtLeast(0)
        chapterDao.updateChapter(
            existing.copy(
                title = title.trim().ifBlank { "Bab ${existing.chapterNumber}" },
                summary = summary.trim(),
                status = status,
                contentText = contentText,
                spansJson = RichTextCodec.serializeSpans(spans),
                alignment = alignment,
                wordCount = newWordCount,
                updatedAt = now
            )
        )
        if (addedWords > 0) {
            recordWordsAdded(addedWords)
        }
        touchNovel(existing.novelId)
    }

    private suspend fun recordWordsAdded(delta: Int) {
        if (delta <= 0) return
        val dateIso = currentDateIso()
        val existing = dailyLogDao.getLogForDate(dateIso)
        val updated = DailyWritingLogEntity(
            dateIso = dateIso,
            wordsWritten = (existing?.wordsWritten ?: 0) + delta,
            updatedAt = System.currentTimeMillis()
        )
        dailyLogDao.upsertLog(updated)
    }

    suspend fun moveChapter(novelId: Long, chapterId: Long, moveUp: Boolean) {
        val list = chapterDao.getChaptersForNovelOnce(novelId).sortedBy { it.chapterNumber }
        val idx = list.indexOfFirst { it.id == chapterId }
        if (idx < 0) return
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in list.indices) return

        val a = list[idx]
        val b = list[targetIdx]
        chapterDao.updateChapter(a.copy(chapterNumber = b.chapterNumber))
        chapterDao.updateChapter(b.copy(chapterNumber = a.chapterNumber))
        touchNovel(novelId)
    }

    suspend fun deleteChapter(chapterId: Long) {
        val existing = chapterDao.getChapterById(chapterId) ?: return
        chapterDao.deleteChapterById(chapterId)
        val remaining = chapterDao.getChaptersForNovelOnce(existing.novelId).sortedBy { it.chapterNumber }
        remaining.forEachIndexed { index, ch ->
            val targetNumber = index + 1
            if (ch.chapterNumber != targetNumber) {
                chapterDao.updateChapter(ch.copy(chapterNumber = targetNumber))
            }
        }
        touchNovel(existing.novelId)
    }

    suspend fun createNote(
        novelId: Long,
        category: NoteCategory,
        title: String,
        subtitle: String,
        contentText: String,
        tags: String,
        isPinned: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val id = storyNoteDao.insertNote(
            StoryNoteEntity(
                novelId = novelId,
                category = category.name,
                title = title.trim(),
                subtitle = subtitle.trim(),
                contentText = contentText,
                spansJson = "[]",
                tags = tags.trim(),
                isPinned = isPinned,
                updatedAt = now
            )
        )
        touchNovel(novelId)
        return id
    }

    suspend fun saveNote(
        noteId: Long,
        category: NoteCategory,
        title: String,
        subtitle: String,
        contentText: String,
        spans: List<FormatSpan>,
        tags: String,
        isPinned: Boolean
    ) {
        val existing = storyNoteDao.getNoteById(noteId) ?: return
        storyNoteDao.updateNote(
            existing.copy(
                category = category.name,
                title = title.trim().ifBlank { existing.title },
                subtitle = subtitle.trim(),
                contentText = contentText,
                spansJson = RichTextCodec.serializeSpans(spans),
                tags = tags.trim(),
                isPinned = isPinned,
                updatedAt = System.currentTimeMillis()
            )
        )
        touchNovel(existing.novelId)
    }

    suspend fun togglePinNote(note: StoryNoteEntity) {
        storyNoteDao.updateNote(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteNote(noteId: Long) {
        storyNoteDao.deleteNoteById(noteId)
    }

    suspend fun getFullNovelExportText(novelId: Long): String {
        val novel = novelDao.getNovelById(novelId) ?: return ""
        val chapters = chapterDao.getChaptersForNovelOnce(novelId).sortedBy { it.chapterNumber }
        return buildString {
            appendLine(novel.title.uppercase())
            appendLine("Oleh: ${novel.author} | Genre: ${novel.genre}")
            if (novel.synopsis.isNotBlank()) {
                appendLine()
                appendLine("Sinopsis:")
                appendLine(novel.synopsis)
            }
            appendLine()
            appendLine("=".repeat(32))
            chapters.forEach { chapter ->
                appendLine()
                appendLine("Bab ${chapter.chapterNumber}: ${chapter.title}")
                appendLine("-".repeat(24))
                appendLine(chapter.contentText)
                appendLine()
            }
        }
    }

    suspend fun saveCustomWallpaperFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, "custom_wallpaper_${System.currentTimeMillis()}.jpg")
            // Clean previous custom wallpapers
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("custom_wallpaper_")
            }?.forEach { it.delete() }

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            preferences.setCustomWallpaperPath(destFile.absolutePath)
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    suspend fun importCustomFontFromUri(uri: Uri): Result<ImportedFont> = withContext(Dispatchers.IO) {
        try {
            val rawName = queryDisplayName(uri) ?: uri.lastPathSegment ?: "font_kustom.ttf"
            val lower = rawName.lowercase(Locale.ROOT)
            val ext = when {
                lower.endsWith(".otf") -> ".otf"
                lower.endsWith(".ttf") -> ".ttf"
                else -> {
                    val mime = context.contentResolver.getType(uri).orEmpty().lowercase(Locale.ROOT)
                    when {
                        mime.contains("otf") || mime.contains("opentype") -> ".otf"
                        mime.contains("ttf") || mime.contains("truetype") -> ".ttf"
                        else -> return@withContext Result.failure(
                            IllegalArgumentException("Format tidak didukung. Pilih file font .ttf atau .otf.")
                        )
                    }
                }
            }

            val baseName = rawName
                .substringBeforeLast('.')
                .replace(Regex("[^a-zA-Z0-9 _-]"), " ")
                .trim()
                .replace(Regex("\\s+"), " ")
                .ifBlank { "Font Kustom" }
                .take(32)

            val id = "f_${System.currentTimeMillis()}"
            val fontsDir = File(context.filesDir, "fonts").apply { mkdirs() }
            val destFile = File(fontsDir, "$id$ext")

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(
                IllegalStateException("File font tidak dapat dibuka.")
            )

            // Validate font file with native Typeface loader before registering
            if (!destFile.exists() || destFile.length() < 128L) {
                destFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("File font kosong atau rusak.")
                )
            }
            val typeface = try {
                Typeface.createFromFile(destFile)
            } catch (_: Exception) {
                null
            }
            if (typeface == null) {
                destFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("File bukan font .ttf/.otf yang valid.")
                )
            }

            val imported = ImportedFont(
                id = id,
                displayName = baseName,
                filePath = destFile.absolutePath
            )
            preferences.addImportedFont(imported)
            Result.success(imported)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(e.localizedMessage ?: "Gagal mengimpor file font.")
            )
        }
    }

    suspend fun deleteImportedFont(font: ImportedFont) = withContext(Dispatchers.IO) {
        preferences.removeImportedFont(font.id)
        try {
            val file = File(font.filePath)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
            // Ignore cleanup failure
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun touchNovel(novelId: Long) {
        val novel = novelDao.getNovelById(novelId) ?: return
        novelDao.updateNovel(novel.copy(updatedAt = System.currentTimeMillis()))
    }

    companion object {
        fun currentDateIso(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}


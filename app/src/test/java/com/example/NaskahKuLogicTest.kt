package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ChapterEntity
import com.example.data.local.NaskahDatabase
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.StoryNoteEntity
import com.example.editor.FormatSpan
import com.example.editor.FormatType
import com.example.editor.RichTextCodec
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NaskahKuLogicTest {

    private lateinit var db: NaskahDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, NaskahDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `rich text spans toggle and adjust offsets accurately`() {
        val text = "Senja di dermaga"
        var spans = RichTextCodec.toggleFormatOnSelection(
            spans = emptyList(),
            selStart = 0,
            selEnd = 5,
            type = FormatType.BOLD,
            textLength = text.length
        )
        assertEquals(1, spans.size)
        assertEquals(FormatSpan(0, 5, FormatType.BOLD), spans.first())

        val newText = "Pagi dan Senja di dermaga"
        val shifted = RichTextCodec.adjustSpansOnEdit(
            oldText = text,
            newText = newText,
            oldSpans = spans,
            activeTypingFormats = emptySet()
        )
        assertEquals(FormatSpan(9, 14, FormatType.BOLD), shifted.first())

        val json = RichTextCodec.serializeSpans(shifted)
        val restored = RichTextCodec.deserializeSpans(json)
        assertEquals(shifted, restored)
    }

    @Test
    fun `sqlite room crud operations for novel chapter and note`() = runBlocking {
        val novelId = db.novelDao().insertNovel(
            NovelEntity(title = "Bintang Utara", genre = "Fantasi", targetWords = 30000)
        )
        val chId = db.chapterDao().insertChapter(
            ChapterEntity(
                novelId = novelId,
                chapterNumber = 1,
                title = "Gerbang Angin",
                contentText = "Satu dua tiga empat lima",
                wordCount = 5
            )
        )
        val noteId = db.storyNoteDao().insertNote(
            StoryNoteEntity(
                novelId = novelId,
                category = NoteCategory.KARAKTER.name,
                title = "Arka",
                contentText = "Penjelajah langit"
            )
        )

        assertEquals(1, db.novelDao().observeAllNovels().first().size)
        assertEquals("Gerbang Angin", db.chapterDao().getChapterById(chId)?.title)
        assertEquals("Arka", db.storyNoteDao().getNoteById(noteId)?.title)

        db.chapterDao().updateChapter(
            db.chapterDao().getChapterById(chId)!!.copy(title = "Gerbang Langit")
        )
        assertEquals("Gerbang Langit", db.chapterDao().getChapterById(chId)?.title)

        db.novelDao().deleteNovelById(novelId)
        assertTrue(db.novelDao().observeAllNovels().first().isEmpty())
        assertTrue(db.chapterDao().observeChaptersForNovel(novelId).first().isEmpty())
        assertTrue(db.storyNoteDao().observeNotesForNovel(novelId).first().isEmpty())
    }
}

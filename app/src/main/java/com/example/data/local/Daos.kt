package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NovelDao {
    @Query("SELECT * FROM novels ORDER BY updatedAt DESC")
    fun observeAllNovels(): Flow<List<NovelEntity>>

    @Query("SELECT * FROM novels WHERE id = :id")
    fun observeNovelById(id: Long): Flow<NovelEntity?>

    @Query("SELECT * FROM novels WHERE id = :id")
    suspend fun getNovelById(id: Long): NovelEntity?

    @Query("SELECT COUNT(*) FROM novels")
    suspend fun countNovels(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNovel(novel: NovelEntity): Long

    @Update
    suspend fun updateNovel(novel: NovelEntity)

    @Delete
    suspend fun deleteNovel(novel: NovelEntity)

    @Query("DELETE FROM novels WHERE id = :id")
    suspend fun deleteNovelById(id: Long)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY novelId ASC, chapterNumber ASC")
    fun observeAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE novelId = :novelId ORDER BY chapterNumber ASC")
    fun observeChaptersForNovel(novelId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE id = :id")
    fun observeChapterById(id: Long): Flow<ChapterEntity?>

    @Query("SELECT * FROM chapters WHERE id = :id")
    suspend fun getChapterById(id: Long): ChapterEntity?

    @Query("SELECT * FROM chapters WHERE novelId = :novelId ORDER BY chapterNumber ASC")
    suspend fun getChaptersForNovelOnce(novelId: Long): List<ChapterEntity>

    @Query("SELECT COALESCE(MAX(chapterNumber), 0) FROM chapters WHERE novelId = :novelId")
    suspend fun getMaxChapterNumber(novelId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Delete
    suspend fun deleteChapter(chapter: ChapterEntity)

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapterById(id: Long)
}

@Dao
interface StoryNoteDao {
    @Query("SELECT * FROM story_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAllNotes(): Flow<List<StoryNoteEntity>>

    @Query("SELECT * FROM story_notes WHERE novelId = :novelId ORDER BY isPinned DESC, updatedAt DESC")
    fun observeNotesForNovel(novelId: Long): Flow<List<StoryNoteEntity>>

    @Query("SELECT * FROM story_notes WHERE id = :id")
    fun observeNoteById(id: Long): Flow<StoryNoteEntity?>

    @Query("SELECT * FROM story_notes WHERE id = :id")
    suspend fun getNoteById(id: Long): StoryNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: StoryNoteEntity): Long

    @Update
    suspend fun updateNote(note: StoryNoteEntity)

    @Delete
    suspend fun deleteNote(note: StoryNoteEntity)

    @Query("DELETE FROM story_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
}

@Dao
interface DailyWritingLogDao {
    @Query("SELECT wordsWritten FROM daily_writing_logs WHERE dateIso = :dateIso")
    fun observeWordsForDate(dateIso: String): Flow<Int?>

    @Query("SELECT * FROM daily_writing_logs WHERE dateIso = :dateIso")
    suspend fun getLogForDate(dateIso: String): DailyWritingLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: DailyWritingLogEntity)
}


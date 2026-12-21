package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "novels")
data class NovelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String = "Penulis",
    val genre: String = "Fiksi",
    val synopsis: String = "",
    val targetWords: Int = 50000,
    val status: String = "Berjalan",
    val coverColorHex: Long = 0xFF7C3A2DL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["novelId"])]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val chapterNumber: Int,
    val title: String,
    val summary: String = "",
    val contentText: String = "",
    val spansJson: String = "[]",
    val alignment: String = "LEFT",
    val wordCount: Int = 0,
    val status: String = "Draf",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "story_notes",
    foreignKeys = [
        ForeignKey(
            entity = NovelEntity::class,
            parentColumns = ["id"],
            childColumns = ["novelId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["novelId"])]
)
data class StoryNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val novelId: Long,
    val category: String = NoteCategory.KARAKTER.name,
    val title: String,
    val subtitle: String = "",
    val contentText: String = "",
    val spansJson: String = "[]",
    val tags: String = "",
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class NoteCategory(val label: String, val hint: String) {
    KARAKTER("Karakter", "Profil tokoh, watak, dan konflik batin"),
    DUNIA("Dunia & Latar", "Lokasi, sejarah, aturan dunia, budaya"),
    ALUR("Alur & Plot", "Garis waktu, babak cerita, plot twist"),
    IDE("Ide & Riset", "Gagasan adegan, dialog, referensi riset");

    companion object {
        fun fromName(name: String): NoteCategory =
            entries.firstOrNull { it.name == name } ?: IDE
    }
}

data class NovelWithStats(
    val novel: NovelEntity,
    val chapterCount: Int,
    val totalWords: Int,
    val noteCount: Int
)

@Entity(tableName = "daily_writing_logs")
data class DailyWritingLogEntity(
    @PrimaryKey val dateIso: String,
    val wordsWritten: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)


package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.editor.FormatSpan
import com.example.editor.FormatType
import com.example.editor.RichTextCodec

@Database(
    entities = [
        NovelEntity::class,
        ChapterEntity::class,
        StoryNoteEntity::class,
        DailyWritingLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NaskahDatabase : RoomDatabase() {
    abstract fun novelDao(): NovelDao
    abstract fun chapterDao(): ChapterDao
    abstract fun storyNoteDao(): StoryNoteDao
    abstract fun dailyWritingLogDao(): DailyWritingLogDao

    companion object {
        @Volatile
        private var INSTANCE: NaskahDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS daily_writing_logs (
                        dateIso TEXT NOT NULL,
                        wordsWritten INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        PRIMARY KEY(dateIso)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): NaskahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NaskahDatabase::class.java,
                    "naskahku_sqlite.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedStarterNovelIfEmpty(db: NaskahDatabase) {
            if (db.novelDao().countNovels() > 0) return

            val now = System.currentTimeMillis()
            val novelId = db.novelDao().insertNovel(
                NovelEntity(
                    title = "Senja di Pelabuhan Kaca",
                    author = "Penulis NaskahKu",
                    genre = "Misteri & Drama",
                    synopsis = "Seorang arsiparis muda menemukan buku catatan tua di mercusuar terbengkalai yang menghubungkan hilangnya kapal ekspedisi dua dekade lalu dengan rahasia keluarganya sendiri.",
                    targetWords = 45000,
                    status = "Berjalan",
                    coverColorHex = 0xFF7C3A2DL,
                    createdAt = now,
                    updatedAt = now
                )
            )

            val ch1Title = "Bab 1: Peluit dari Mercusuar Lama"
            val ch1Text = "Kabut sore turun perlahan menyelimuti dermaga kayu yang berderit setiap kali ombak menyapu tiangnya.\n\nNadia merapatkan mantel wolnya sambil memeluk tas kulit berisi arsip pelabuhan tahun 2004. Dari kejauhan, menara mercusuar tua itu berdiri sunyi, namun secercah cahaya kuning tampak berdenyut di balik kaca retaknya.\n\n\"Tidak mungkin ada yang menjaga menara itu,\" bisiknya pelan, menatap catatan bersampul biru di tangannya."
            val ch1Spans = listOf(
                FormatSpan(0, 10, FormatType.ITALIC),
                FormatSpan(310, 355, FormatType.QUOTE)
            )

            db.chapterDao().insertChapter(
                ChapterEntity(
                    novelId = novelId,
                    chapterNumber = 1,
                    title = "Peluit dari Mercusuar Lama",
                    summary = "Nadia tiba di dermaga lama dan melihat cahaya misterius dari menara mercusuar yang seharusnya kosong.",
                    contentText = ch1Text,
                    spansJson = RichTextCodec.serializeSpans(ch1Spans),
                    alignment = "LEFT",
                    wordCount = RichTextCodec.countWords(ch1Text),
                    status = "Revisi",
                    updatedAt = now
                )
            )

            val ch2Text = "Tangga besi berkarat itu berbunyi nyaring di bawah langkah Nadia. Di lantai teratas, meja kayu bundar masih tersusun rapi seolah penghuninya baru saja pergi beberapa menit lalu.\n\nSebuah kompas kuningan berhenti menunjuk ke arah selatan, tepat di atas peta laut yang dilingkari tinta merah."
            db.chapterDao().insertChapter(
                ChapterEntity(
                    novelId = novelId,
                    chapterNumber = 2,
                    title = "Kompas di Meja Bundar",
                    summary = "Nadia menaiki mercusuar dan menemukan peta laut bertanda tinta merah.",
                    contentText = ch2Text,
                    spansJson = "[]",
                    alignment = "LEFT",
                    wordCount = RichTextCodec.countWords(ch2Text),
                    status = "Draf",
                    updatedAt = now - 60_000L
                )
            )

            db.storyNoteDao().insertNote(
                StoryNoteEntity(
                    novelId = novelId,
                    category = NoteCategory.KARAKTER.name,
                    title = "Nadia Prameswari",
                    subtitle = "Protagonis • 26 Tahun • Arsiparis",
                    contentText = "Teliti, keras kepala, dan punya ingatan fotografis untuk tulisan tangan lama. Ia datang ke Pelabuhan Kaca untuk mencari kebenaran tentang ayahnya yang menjadi navigator di kapal terakhir.",
                    tags = "protagonis, arsiparis, teliti",
                    isPinned = true,
                    updatedAt = now
                )
            )

            db.storyNoteDao().insertNote(
                StoryNoteEntity(
                    novelId = novelId,
                    category = NoteCategory.DUNIA.name,
                    title = "Pelabuhan Kaca",
                    subtitle = "Lokasi Utama • Kota Pesisir",
                    contentText = "Kota pelabuhan kecil yang terkenal dengan pabrik kaca tiup pada tahun 1990-an. Kini sebagian dermaganya sunyi dan diselimuti kabut laut setiap pukul lima sore.",
                    tags = "pesisir, kabut, mercusuar",
                    isPinned = true,
                    updatedAt = now - 30_000L
                )
            )

            db.storyNoteDao().insertNote(
                StoryNoteEntity(
                    novelId = novelId,
                    category = NoteCategory.ALUR.name,
                    title = "Garis Besar Babak I",
                    subtitle = "Misteri Buku Catatan",
                    contentText = "1. Penemuan arsip hilang.\n2. Pertemuan dengan penjaga dermaga tua.\n3. Cahaya di mercusuar sebagai titik balik menuju ruang bawah tanah.",
                    tags = "babak-1, misteri",
                    isPinned = false,
                    updatedAt = now - 90_000L
                )
            )
        }
    }
}

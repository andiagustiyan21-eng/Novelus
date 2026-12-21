package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AppThemeMode
import com.example.data.local.NovelEntity
import com.example.data.local.NovelWithStats
import com.example.data.local.UserEditorSettings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DailyGoalDialog
import com.example.ui.components.DailyGoalProgressRing
import com.example.ui.components.NovelFormDialog
import com.example.ui.components.PreviewDetailDialog
import com.example.ui.components.WallpaperBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    novels: List<NovelWithStats>,
    todayWords: Int,
    settings: UserEditorSettings,
    onOpenNovel: (Long) -> Unit,
    onCreateNovel: (String, String, String, String, Int, String, Long) -> Unit,
    onUpdateNovel: (NovelEntity) -> Unit,
    onDeleteNovel: (Long) -> Unit,
    onSetDailyWordGoal: (Int) -> Unit,
    onCycleThemeMode: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("Semua") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showDailyGoalDialog by remember { mutableStateOf(false) }
    var editingNovel by remember { mutableStateOf<NovelEntity?>(null) }
    var viewingNovel by remember { mutableStateOf<NovelWithStats?>(null) }
    var deletingNovel by remember { mutableStateOf<NovelEntity?>(null) }

    val statusFilters = listOf("Semua", "Berjalan", "Ide", "Revisi", "Selesai")
    val filteredNovels = remember(novels, searchQuery, statusFilter) {
        novels.filter { item ->
            val matchesStatus = statusFilter == "Semua" || item.novel.status.equals(statusFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                item.novel.title.contains(searchQuery, ignoreCase = true) ||
                item.novel.genre.contains(searchQuery, ignoreCase = true) ||
                item.novel.author.contains(searchQuery, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    val totalWordsAll = remember(novels) { novels.sumOf { it.totalWords } }
    val remainingToday = (settings.dailyWordGoal - todayWords).coerceAtLeast(0)

    WallpaperBackground(settings = settings) {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_naskahku_cover),
                                contentDescription = "Logo NaskahKu",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .testTag("app_topbar_logo")
                            )
                            Column {
                                Text(
                                    text = "NaskahKu",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Studio Penulisan Novel & Catatan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onCycleThemeMode,
                            modifier = Modifier.testTag("cycle_theme_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Brightness6,
                                contentDescription = "Ganti Mode (${settings.themeMode.label})"
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Pengaturan, Wallpaper & Kelola Data"
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Novel Baru") },
                    modifier = Modifier.testTag("fab_new_novel")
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
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        // Literary Hero & Daily Writing Goal Ring Card
                        Surface(
                            onClick = { showDailyGoalDialog = true },
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            shape = RoundedCornerShape(22.dp),
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("daily_goal_hero_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Target Menulis Hari Ini",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(
                                        text = "$todayWords / ${settings.dailyWordGoal} kata",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = if (remainingToday == 0) {
                                            "Hebat! Target harian sudah tercapai."
                                        } else {
                                            "Tersisa $remainingToday kata lagi • Ketuk untuk atur"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "${novels.size} Naskah • $totalWordsAll Total Kata",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                DailyGoalProgressRing(
                                    wordsToday = todayWords,
                                    goalWords = settings.dailyWordGoal,
                                    size = 90.dp,
                                    strokeWidth = 9.dp,
                                    modifier = Modifier.testTag("daily_goal_progress_ring")
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari judul novel, genre, atau penulis...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            statusFilters.forEach { st ->
                                FilterChip(
                                    selected = statusFilter == st,
                                    onClick = { statusFilter = st },
                                    label = { Text(st) }
                                )
                            }
                        }
                    }

                    if (filteredNovels.isEmpty()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = "Belum ada naskah yang cocok",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Ketuk tombol \"Novel Baru\" untuk mulai menulis karya pertamamu.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredNovels, key = { it.novel.id }) { item ->
                            NovelBookCard(
                                item = item,
                                onOpen = { onOpenNovel(item.novel.id) },
                                onView = { viewingNovel = item },
                                onEdit = { editingNovel = item.novel },
                                onDelete = { deletingNovel = item.novel }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDailyGoalDialog) {
        DailyGoalDialog(
            currentGoal = settings.dailyWordGoal,
            wordsToday = todayWords,
            onDismiss = { showDailyGoalDialog = false },
            onSave = { newGoal ->
                onSetDailyWordGoal(newGoal)
                showDailyGoalDialog = false
            }
        )
    }

    if (showCreateDialog) {
        NovelFormDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, author, genre, synopsis, targetWords, status, colorHex ->
                showCreateDialog = false
                onCreateNovel(title, author, genre, synopsis, targetWords, status, colorHex)
            }
        )
    }

    editingNovel?.let { novel ->
        NovelFormDialog(
            initialNovel = novel,
            onDismiss = { editingNovel = null },
            onConfirm = { title, author, genre, synopsis, targetWords, status, colorHex ->
                onUpdateNovel(
                    novel.copy(
                        title = title,
                        author = author,
                        genre = genre,
                        synopsis = synopsis,
                        targetWords = targetWords,
                        status = status,
                        coverColorHex = colorHex
                    )
                )
                editingNovel = null
            }
        )
    }

    viewingNovel?.let { stats ->
        PreviewDetailDialog(
            title = stats.novel.title,
            subtitle = "${stats.novel.genre} • ${stats.novel.status} • ${stats.totalWords}/${stats.novel.targetWords} kata",
            bodyText = buildString {
                appendLine("Penulis: ${stats.novel.author}")
                appendLine("Bab: ${stats.chapterCount} | Catatan Cerita: ${stats.noteCount}")
                appendLine()
                append(stats.novel.synopsis.ifBlank { "Belum ada sinopsis." })
            },
            onDismiss = { viewingNovel = null },
            onEditClick = {
                editingNovel = stats.novel
                viewingNovel = null
            }
        )
    }

    deletingNovel?.let { novel ->
        ConfirmDeleteDialog(
            title = "Hapus Novel?",
            message = "Novel \"${novel.title}\" beserta seluruh bab dan catatannya akan dihapus permanen dari SQLite.",
            onDismiss = { deletingNovel = null },
            onConfirm = {
                onDeleteNovel(novel.id)
                deletingNovel = null
            }
        )
    }
}

@Composable
private fun NovelBookCard(
    item: NovelWithStats,
    onOpen: () -> Unit,
    onView: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val novel = item.novel
    val progress = (item.totalWords.toFloat() / novel.targetWords.coerceAtLeast(1)).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("novel_card_${novel.id}")
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Literary Spine Accent
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(168.dp)
                    .background(Color(novel.coverColorHex))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = novel.title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${novel.genre} • Oleh ${novel.author}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = novel.status,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (novel.synopsis.isNotBlank()) {
                    Text(
                        text = novel.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.chapterCount} Bab • ${item.noteCount} Catatan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.totalWords} / ${novel.targetWords} kata",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AssistChip(
                        onClick = onOpen,
                        label = { Text("Buka Naskah") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    Row {
                        IconButton(onClick = onView) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Lihat Detail Novel",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Novel",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Novel",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

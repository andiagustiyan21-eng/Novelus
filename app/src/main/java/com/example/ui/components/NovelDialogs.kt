package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ai.NovelAiAction
import com.example.data.local.ChapterEntity
import com.example.data.local.NoteCategory
import com.example.data.local.NovelEntity
import com.example.data.local.StoryNoteEntity
import com.example.ui.theme.NovelCoverColors
import com.example.ui.viewmodel.AiUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NovelFormDialog(
    initialNovel: NovelEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        author: String,
        genre: String,
        synopsis: String,
        targetWords: Int,
        status: String,
        coverColorHex: Long
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialNovel?.title.orEmpty()) }
    var author by remember { mutableStateOf(initialNovel?.author ?: "Penulis") }
    var genre by remember { mutableStateOf(initialNovel?.genre ?: "Romansa") }
    var synopsis by remember { mutableStateOf(initialNovel?.synopsis.orEmpty()) }
    var targetWordsText by remember { mutableStateOf((initialNovel?.targetWords ?: 40000).toString()) }
    var status by remember { mutableStateOf(initialNovel?.status ?: "Berjalan") }
    var selectedColor by remember { mutableLongStateOf(initialNovel?.coverColorHex ?: NovelCoverColors.first()) }

    val genres = listOf("Romansa", "Fantasi", "Misteri", "Drama", "Sci-Fi", "Horor", "Sejarah")
    val statuses = listOf("Ide", "Berjalan", "Revisi", "Selesai")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialNovel == null) "Buat Novel Baru" else "Edit Detail Novel",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Novel") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("novel_title_input")
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Nama Pena / Penulis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Genre", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    genres.forEach { g ->
                        FilterChip(
                            selected = genre == g,
                            onClick = { genre = g },
                            label = { Text(g) }
                        )
                    }
                }
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Sinopsis Singkat") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetWordsText,
                    onValueChange = { input -> targetWordsText = input.filter { it.isDigit() } },
                    label = { Text("Target Total Kata") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Naskah", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statuses.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) }
                        )
                    }
                }
                Text("Warna Sampul", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NovelCoverColors.forEach { hex ->
                        val isChosen = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (isChosen) 3.dp else 1.dp,
                                    color = if (isChosen) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isChosen) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Dipilih",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = targetWordsText.toIntOrNull() ?: 40000
                    onConfirm(title.ifBlank { "Novel Tanpa Judul" }, author, genre, synopsis, target, status, selectedColor)
                },
                modifier = Modifier.testTag("save_novel_button")
            ) {
                Text(if (initialNovel == null) "Buat Novel" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun ChapterFormDialog(
    initialChapter: ChapterEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (title: String, summary: String, status: String) -> Unit
) {
    var title by remember { mutableStateOf(initialChapter?.title.orEmpty()) }
    var summary by remember { mutableStateOf(initialChapter?.summary.orEmpty()) }
    var status by remember { mutableStateOf(initialChapter?.status ?: "Draf") }
    val statuses = listOf("Ide", "Draf", "Revisi", "Final")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialChapter == null) "Tambah Bab Baru" else "Edit Info Bab",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Bab") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("chapter_title_input")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Ringkasan Adegan / Catatan Bab") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Bab", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    statuses.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, summary, status) },
                modifier = Modifier.testTag("save_chapter_dialog_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun NoteFormDialog(
    initialNote: StoryNoteEntity? = null,
    defaultCategory: NoteCategory = NoteCategory.KARAKTER,
    onDismiss: () -> Unit,
    onConfirm: (category: NoteCategory, title: String, subtitle: String, content: String, tags: String) -> Unit
) {
    var category by remember {
        mutableStateOf(
            initialNote?.let { NoteCategory.fromName(it.category) } ?: defaultCategory
        )
    }
    var title by remember { mutableStateOf(initialNote?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initialNote?.subtitle.orEmpty()) }
    var content by remember { mutableStateOf(initialNote?.contentText.orEmpty()) }
    var tags by remember { mutableStateOf(initialNote?.tags.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialNote == null) "Catatan Cerita Baru" else "Edit Catatan Cerita",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoteCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul / Nama") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("note_title_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Peran / Subjudul") },
                    placeholder = { Text(category.hint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Isi Catatan") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text("Tag (pisahkan koma)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        category,
                        title.ifBlank { "Catatan Tanpa Judul" },
                        subtitle,
                        content,
                        tags
                    )
                },
                modifier = Modifier.testTag("save_note_dialog_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text(title) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text("Hapus")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun PreviewDetailDialog(
    title: String,
    subtitle: String,
    bodyText: String,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = bodyText.ifBlank { "(Belum ada isi teks)" },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        },
        confirmButton = {
            Button(onClick = onEditClick) { Text("Edit") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorAiBottomSheet(
    aiState: AiUiState,
    novel: NovelEntity?,
    currentChapterText: String,
    onRunAction: (NovelAiAction, String) -> Unit,
    onInsertIntoEditor: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customInstruction by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Asisten Menulis Gemini",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Text(
                text = "Terhubung ke Gemini dengan konteks novel \"${novel?.title ?: "Aktif"}\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = customInstruction,
                onValueChange = { customInstruction = it },
                label = { Text("Arahan tambahan (opsional)") },
                placeholder = { Text("Misal: Buat suasana lebih tegang atau tambahkan konflik") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NovelAiAction.entries.forEach { action ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            val combined = buildString {
                                if (currentChapterText.isNotBlank()) {
                                    appendLine(currentChapterText.takeLast(1600))
                                }
                                if (customInstruction.isNotBlank()) {
                                    appendLine("\nInstruksi penulis: $customInstruction")
                                }
                            }
                            onRunAction(action, combined)
                        },
                        label = { Text(action.title) }
                    )
                }
            }

            when (aiState) {
                AiUiState.Idle -> Unit
                AiUiState.Loading -> {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text("Gemini sedang merangkai kata...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is AiUiState.Streaming, is AiUiState.Success -> {
                    val text = if (aiState is AiUiState.Streaming) aiState.text else (aiState as AiUiState.Success).text
                    val title = if (aiState is AiUiState.Streaming) aiState.actionTitle else (aiState as AiUiState.Success).actionTitle
                    val finished = aiState is AiUiState.Success

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (finished) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onInsertIntoEditor(text) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Sisipkan ke Naskah")
                                    }
                                    OutlinedButton(onClick = { onCopyText(text) }) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Salin",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                is AiUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

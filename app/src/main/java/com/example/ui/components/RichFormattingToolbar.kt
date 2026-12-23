package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.editor.FormatType
import com.example.editor.TextAlignmentMode

@Composable
fun RichFormattingToolbar(
    activeFormats: Set<FormatType>,
    alignment: TextAlignmentMode,
    canUndo: Boolean,
    canRedo: Boolean,
    onToggleFormat: (FormatType) -> Unit,
    onCycleAlignment: () -> Unit,
    onInsertBullet: () -> Unit,
    onInsertSceneBreak: () -> Unit,
    onInsertDialogueTemplate: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenAiAssist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            FormatIconButton(
                icon = Icons.AutoMirrored.Filled.Undo,
                contentDescription = "Urungkan",
                selected = false,
                enabled = canUndo,
                testTag = "toolbar_undo",
                onClick = onUndo
            )
            FormatIconButton(
                icon = Icons.AutoMirrored.Filled.Redo,
                contentDescription = "Ulangi",
                selected = false,
                enabled = canRedo,
                testTag = "toolbar_redo",
                onClick = onRedo
            )

            VerticalDivider(
                modifier = Modifier.height(22.dp).padding(horizontal = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            FormatIconButton(
                icon = Icons.Default.FormatBold,
                contentDescription = "Tebal",
                selected = FormatType.BOLD in activeFormats,
                testTag = "toolbar_bold",
                onClick = { onToggleFormat(FormatType.BOLD) }
            )
            FormatIconButton(
                icon = Icons.Default.FormatItalic,
                contentDescription = "Miring",
                selected = FormatType.ITALIC in activeFormats,
                testTag = "toolbar_italic",
                onClick = { onToggleFormat(FormatType.ITALIC) }
            )
            FormatIconButton(
                icon = Icons.Default.FormatUnderlined,
                contentDescription = "Garis Bawah",
                selected = FormatType.UNDERLINE in activeFormats,
                testTag = "toolbar_underline",
                onClick = { onToggleFormat(FormatType.UNDERLINE) }
            )
            FormatTextButton(
                label = "H1",
                contentDescription = "Judul Bab H1",
                selected = FormatType.HEADING_1 in activeFormats,
                testTag = "toolbar_h1",
                onClick = { onToggleFormat(FormatType.HEADING_1) }
            )
            FormatTextButton(
                label = "H2",
                contentDescription = "Subjudul H2",
                selected = FormatType.HEADING_2 in activeFormats,
                testTag = "toolbar_h2",
                onClick = { onToggleFormat(FormatType.HEADING_2) }
            )
            FormatIconButton(
                icon = Icons.Default.FormatQuote,
                contentDescription = "Gaya Kutipan",
                selected = FormatType.QUOTE in activeFormats,
                testTag = "toolbar_quote",
                onClick = { onToggleFormat(FormatType.QUOTE) }
            )

            VerticalDivider(
                modifier = Modifier.height(22.dp).padding(horizontal = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            val alignIcon = when (alignment) {
                TextAlignmentMode.LEFT -> Icons.AutoMirrored.Filled.FormatAlignLeft
                TextAlignmentMode.CENTER -> Icons.Default.FormatAlignCenter
                TextAlignmentMode.JUSTIFY -> Icons.Default.FormatAlignJustify
            }
            FormatIconButton(
                icon = alignIcon,
                contentDescription = "Perataan: ${alignment.label}",
                selected = alignment != TextAlignmentMode.LEFT,
                testTag = "toolbar_align",
                onClick = onCycleAlignment
            )
            FormatIconButton(
                icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                contentDescription = "Sisipkan Poin",
                selected = false,
                testTag = "toolbar_bullet",
                onClick = onInsertBullet
            )
            FormatIconButton(
                icon = Icons.Default.HorizontalRule,
                contentDescription = "Pembatas Adegan * * *",
                selected = false,
                testTag = "toolbar_scene_break",
                onClick = onInsertSceneBreak
            )
            FormatTextButton(
                label = "“ ”",
                contentDescription = "Sisipkan Dialog",
                selected = false,
                testTag = "toolbar_dialogue",
                onClick = onInsertDialogueTemplate
            )

            VerticalDivider(
                modifier = Modifier.height(22.dp).padding(horizontal = 4.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            FormatIconButton(
                icon = Icons.Default.Search,
                contentDescription = "Cari dan Ganti",
                selected = false,
                testTag = "toolbar_find",
                onClick = onToggleSearch
            )

            Surface(
                onClick = onOpenAiAssist,
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                border = hairlineBorder(alpha = 0.5f),
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .testTag("toolbar_ai_assist")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Asisten AI Gemini",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Gemini",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatIconButton(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        ),
        modifier = Modifier.testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun FormatTextButton(
    label: String,
    contentDescription: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else androidx.compose.ui.graphics.Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

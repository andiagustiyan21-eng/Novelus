package com.example.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

enum class FormatType {
    BOLD,
    ITALIC,
    UNDERLINE,
    HEADING_1,
    HEADING_2,
    QUOTE
}

enum class TextAlignmentMode(val label: String) {
    LEFT("Rata Kiri"),
    CENTER("Tengah"),
    JUSTIFY("Rata Kanan-Kiri");

    fun toTextAlign(): TextAlign = when (this) {
        LEFT -> TextAlign.Start
        CENTER -> TextAlign.Center
        JUSTIFY -> TextAlign.Justify
    }

    companion object {
        fun fromName(value: String): TextAlignmentMode =
            entries.firstOrNull { it.name == value } ?: LEFT
    }
}

data class FormatSpan(
    val start: Int,
    val end: Int,
    val type: FormatType
)

data class EditorSnapshot(
    val text: String,
    val spans: List<FormatSpan>
)

object RichTextCodec {
    fun serializeSpans(spans: List<FormatSpan>): String {
        val array = JSONArray()
        spans.forEach { span ->
            if (span.end > span.start) {
                val obj = JSONObject()
                obj.put("s", span.start)
                obj.put("e", span.end)
                obj.put("t", span.type.name)
                array.put(obj)
            }
        }
        return array.toString()
    }

    fun deserializeSpans(json: String): List<FormatSpan> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val start = obj.getInt("s")
                    val end = obj.getInt("e")
                    val typeName = obj.getString("t")
                    val type = FormatType.entries.firstOrNull { it.name == typeName }
                    if (type != null && end > start) {
                        add(FormatSpan(start, end, type))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun estimateReadingMinutes(wordCount: Int): Int {
        if (wordCount <= 0) return 0
        return ((wordCount + 199) / 200).coerceAtLeast(1)
    }

    /**
     * Adjusts formatting span offsets when text is edited so Word-style formatting
     * sticks accurately to existing text during typing, pasting, and deleting.
     */
    fun adjustSpansOnEdit(
        oldText: String,
        newText: String,
        oldSpans: List<FormatSpan>,
        activeTypingFormats: Set<FormatType>
    ): List<FormatSpan> {
        if (oldText == newText) return oldSpans

        var prefixLen = 0
        val minLen = minOf(oldText.length, newText.length)
        while (prefixLen < minLen && oldText[prefixLen] == newText[prefixLen]) {
            prefixLen++
        }

        var oldSuffixIdx = oldText.length
        var newSuffixIdx = newText.length
        while (
            oldSuffixIdx > prefixLen &&
            newSuffixIdx > prefixLen &&
            oldText[oldSuffixIdx - 1] == newText[newSuffixIdx - 1]
        ) {
            oldSuffixIdx--
            newSuffixIdx--
        }

        val changeStart = prefixLen
        val removedEnd = oldSuffixIdx
        val insertedEnd = newSuffixIdx
        val delta = insertedEnd - removedEnd

        val updated = mutableListOf<FormatSpan>()
        for (span in oldSpans) {
            when {
                span.end <= changeStart -> {
                    updated.add(span.coerceToLength(newText.length))
                }
                span.start >= removedEnd -> {
                    val shifted = span.copy(
                        start = span.start + delta,
                        end = span.end + delta
                    ).coerceToLength(newText.length)
                    if (shifted.end > shifted.start) updated.add(shifted)
                }
                else -> {
                    val newStart = if (span.start < changeStart) span.start else insertedEnd
                    val newEnd = if (span.end > removedEnd) span.end + delta else changeStart
                    // If insertion happens inside or right at the end of a span, expand it naturally
                    val adjustedEnd = if (delta > 0 && span.start <= changeStart && span.end >= removedEnd) {
                        span.end + delta
                    } else {
                        newEnd
                    }
                    val adjustedStart = if (delta > 0 && span.start <= changeStart && span.end >= removedEnd) {
                        span.start
                    } else {
                        newStart
                    }
                    if (adjustedEnd > adjustedStart) {
                        updated.add(
                            FormatSpan(adjustedStart, adjustedEnd, span.type)
                                .coerceToLength(newText.length)
                        )
                    }
                }
            }
        }

        // Apply active typing formats to newly inserted characters
        if (insertedEnd > changeStart && activeTypingFormats.isNotEmpty()) {
            for (format in activeTypingFormats) {
                updated.add(FormatSpan(changeStart, insertedEnd, format))
            }
        }

        return mergeOverlappingSpans(updated, newText.length)
    }

    fun toggleFormatOnSelection(
        spans: List<FormatSpan>,
        selStart: Int,
        selEnd: Int,
        type: FormatType,
        textLength: Int
    ): List<FormatSpan> {
        val start = minOf(selStart, selEnd).coerceIn(0, textLength)
        val end = maxOf(selStart, selEnd).coerceIn(0, textLength)
        if (start >= end) return spans

        val isFullyCovered = spans.any { it.type == type && it.start <= start && it.end >= end }
        val result = mutableListOf<FormatSpan>()

        if (isFullyCovered) {
            for (span in spans) {
                if (span.type != type || span.end <= start || span.start >= end) {
                    result.add(span)
                } else {
                    if (span.start < start) {
                        result.add(span.copy(end = start))
                    }
                    if (span.end > end) {
                        result.add(span.copy(start = end))
                    }
                }
            }
        } else {
            result.addAll(spans)
            result.add(FormatSpan(start, end, type))
        }

        return mergeOverlappingSpans(result, textLength)
    }

    fun activeFormatsAtSelection(
        spans: List<FormatSpan>,
        selStart: Int,
        selEnd: Int
    ): Set<FormatType> {
        val start = minOf(selStart, selEnd)
        val end = maxOf(selStart, selEnd)
        return if (start == end) {
            val probe = (start - 1).coerceAtLeast(0)
            spans.filter { probe >= it.start && probe < it.end }.map { it.type }.toSet()
        } else {
            FormatType.entries.filter { type ->
                spans.any { it.type == type && it.start <= start && it.end >= end }
            }.toSet()
        }
    }

    private fun FormatSpan.coerceToLength(length: Int): FormatSpan {
        val s = start.coerceIn(0, length)
        val e = end.coerceIn(0, length)
        return copy(start = s, end = e)
    }

    private fun mergeOverlappingSpans(spans: List<FormatSpan>, textLength: Int): List<FormatSpan> {
        val merged = mutableListOf<FormatSpan>()
        for (type in FormatType.entries) {
            val ofType = spans
                .asSequence()
                .filter { it.type == type }
                .map { it.coerceToLength(textLength) }
                .filter { it.end > it.start }
                .sortedBy { it.start }
                .toList()
            var current: FormatSpan? = null
            for (span in ofType) {
                current = if (current == null) {
                    span
                } else if (span.start <= current.end) {
                    current.copy(end = maxOf(current.end, span.end))
                } else {
                    merged.add(current)
                    span
                }
            }
            if (current != null) merged.add(current)
        }
        return merged
    }

    fun buildStyledAnnotatedString(
        text: String,
        spans: List<FormatSpan>,
        baseFontSize: TextUnit,
        accentColor: Color,
        quoteBgColor: Color,
        highlightQuery: String = "",
        highlightBgColor: Color = Color(0x55F59E0B)
    ): AnnotatedString {
        val builder = AnnotatedString.Builder(text)
        for (span in spans) {
            val s = span.start.coerceIn(0, text.length)
            val e = span.end.coerceIn(0, text.length)
            if (e <= s) continue
            val style = when (span.type) {
                FormatType.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
                FormatType.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
                FormatType.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
                FormatType.HEADING_1 -> SpanStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = (baseFontSize.value * 1.45f).sp,
                    color = accentColor
                )
                FormatType.HEADING_2 -> SpanStyle(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (baseFontSize.value * 1.22f).sp,
                    color = accentColor
                )
                FormatType.QUOTE -> SpanStyle(
                    fontStyle = FontStyle.Italic,
                    background = quoteBgColor
                )
            }
            builder.addStyle(style, s, e)
        }

        if (highlightQuery.isNotBlank()) {
            var index = text.indexOf(highlightQuery, ignoreCase = true)
            while (index >= 0) {
                val end = (index + highlightQuery.length).coerceAtMost(text.length)
                builder.addStyle(SpanStyle(background = highlightBgColor), index, end)
                index = text.indexOf(highlightQuery, startIndex = end, ignoreCase = true)
            }
        }
        return builder.toAnnotatedString()
    }
}

class RichTextVisualTransformation(
    private val spans: List<FormatSpan>,
    private val baseFontSize: TextUnit,
    private val accentColor: Color,
    private val quoteBgColor: Color,
    private val highlightQuery: String = ""
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val styled = RichTextCodec.buildStyledAnnotatedString(
            text = text.text,
            spans = spans,
            baseFontSize = baseFontSize,
            accentColor = accentColor,
            quoteBgColor = quoteBgColor,
            highlightQuery = highlightQuery
        )
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

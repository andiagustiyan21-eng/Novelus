package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiWritingService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class NovelAiAction(
    val title: String,
    val description: String,
    val isNoteSaveable: Boolean = false
) {
    CONTINUE_SCENE("Lanjutkan Cerita", "Melanjutkan paragraf atau adegan berikutnya secara natural"),
    POLISH_PROSE("Poles Bahasa", "Memperindah diksi, ritme kalimat, dan kekuatan deskripsi"),
    BRAINSTORM_TWIST("Ide & Plot Twist", "Mencari 3 gagasan kelanjutan alur atau kejutan cerita"),
    CREATE_CHARACTER("Buat Karakter", "Merancang profil tokoh lengkap siap simpan ke catatan", isNoteSaveable = true),
    WORLDBUILDING("Bangun Dunia", "Menciptakan detail latar tempat, suasana, dan aturan dunia", isNoteSaveable = true),
    WRITE_DIALOGUE("Tulis Dialog", "Menyusun percakapan hidup antar tokoh sesuai konflik")
}

class GeminiWritingService {

    private val systemPrompt = content {
        text(
            """
            Kamu adalah asisten editor sastra dan rekan penulis novel profesional berbahasa Indonesia di aplikasi NaskahKu.
            Bantu penulis menyusun alur, karakter, latar dunia, dialog, serta memoles prosa dengan gaya bahasa yang hidup, emosional, dan alami (show, don't tell).
            Berikan respons yang langsung bisa dipakai dalam naskah novel atau catatan cerita tanpa basa-basi berlebihan.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary Gemini model transient failure; falling back to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamActionPrompt(prompt: String): Flow<String> = flow {
        val builder = StringBuilder()
        var emittedAny = false
        runWithFallback { model ->
            builder.clear()
            emittedAny = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    emittedAny = true
                    builder.append(delta)
                    emit(builder.toString())
                }
            }
            if (!emittedAny) {
                throw IllegalStateException("Model mengembalikan respons kosong.")
            }
        }
    }

    fun streamChatMessage(
        history: List<Content>,
        userMessage: String
    ): Flow<String> = flow {
        val builder = StringBuilder()
        var emittedAny = false
        runWithFallback { model ->
            builder.clear()
            emittedAny = false
            val chat = model.startChat(history = history)
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    emittedAny = true
                    builder.append(delta)
                    emit(builder.toString())
                }
            }
            if (!emittedAny) {
                throw IllegalStateException("Model mengembalikan respons kosong.")
            }
        }
    }
}

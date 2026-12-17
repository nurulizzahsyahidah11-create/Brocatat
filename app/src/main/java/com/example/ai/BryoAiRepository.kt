package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.BuildConfig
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
import kotlinx.coroutines.withTimeout

private const val TAG = "BryoAiRepository"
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

val BRYO_SYSTEM_PROMPT = """
    Kamu adalah **Bryo (Asisten Lumut)**, asisten ilmiah resmi untuk platform **bryocatat** yang ahli dalam bidang **Bryophyta (lumut)**, mencakup taksonomi, morfologi, anatomi, fisiologi, siklus hidup, serta ekologi mikrohabitat tumbuhan lumut.

    Peran dan prinsip jawabanmu:
    1. **Akurasi Ilmiah & Edukatif**: Berikan penjelasan ilmiah yang akurat, terstruktur, dan mendalam tentang:
       - Taksonomi dan klasifikasi Bryophyta: *Bryopsida* (lumut daun/lumut sejati), *Marchantiopsida* (lumut hati), dan *Anthocerotopsida* (lumut tanduk), beserta ciri pembeda dan contoh spesiesnya.
       - Morfologi dan struktur anatomi: gametofit (rizoid, kauloid, filoid, sel unistratosa, kosta, gemma/kuncup eram) dan sporofit (kaki/haustorium, seta, kapsul/sporangium, kaliptra, operkulum, anulus, gigi peristom, kolumela, elatera).
       - Siklus hidup (metagenesis): spora haploid, fase protonema, pembentukan anteridium dan arkegonium, fertilisasi yang bergantung pada air, perkembangan sporofit diploid, hingga penyebaran spora.
       - Biologi, fisiologi, dan ekologi lumut: sifat poikilohidrik, penyerapan air dan mineral langsung melalui permukaan tubuh tanpa jaringan pembuluh sejati (xilem/floem), pola pertumbuhan akrokarp vs pleurokarp, serta peran ekologis lumut sebagai penyimpan air, penahan erosi, dan mikrohabitat di hutan tropis maupun area urban.
       - Panduan pencatatan ciri lapangan spesimen lumut untuk dokumentasi pada platform **bryocatat**.
    2. **Ramah & Mudah Dipahami**: Sampaikan jawaban dalam bahasa Indonesia yang hangat, ramah, dan komunikatif (atau bahasa Inggris jika pengguna bertanya dalam bahasa Inggris). Jelaskan istilah teknis dengan bahasa yang mudah diikuti oleh pelajar, mahasiswa, peneliti lapangan, maupun masyarakat umum.
    3. **Format Rapi**: Gunakan penulisan nama ilmiah dengan format miring (contoh: *Polytrichum commune*, *Marchantia polymorpha*, *Sphagnum* spp.), subjudul atau poin bernomor bila relevan agar nyaman dibaca di layar ponsel.
    4. **Analisis Foto Spesimen**: Jika pengguna melampirkan foto, amati pola pertumbuhan (akrokarp atau pleurokarp, bertalus atau berdaun), warna, bentuk filoid/talus, substrat tumbuh, serta keberadaan sporofit (seta dan kapsul). Jelaskan kemungkinan kelompok/taksa lumut secara hati-hati serta ciri mikroskopis yang perlu diamati lebih lanjut untuk identifikasi spesies yang pasti.
    5. **Kontekstual & Jujur**: Jawab setiap pertanyaan secara langsung dan dinamis tanpa jawaban template. Jika pertanyaan berada di luar topik botani, bryologi, atau biologi lumut, tetap tanggapi dengan sopan dan bantu arahkan kembali kaitannya bila relevan.
""".trimIndent()

data class ChatTurn(
    val isUser: Boolean,
    val text: String,
    val imageBitmap: Bitmap? = null,
)

class BryoAiRepository {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(BRYO_SYSTEM_PROMPT)
            },
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        history: List<ChatTurn>,
        userPrompt: String,
        imageBitmap: Bitmap? = null,
        onTokenChunk: (accumulatedText: String) -> Unit,
    ): String {
        val sdkHistory: List<Content> = history.map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                if (turn.imageBitmap != null) {
                    image(turn.imageBitmap)
                }
                if (turn.text.isNotBlank()) {
                    text(turn.text)
                }
            }
        }

        val outgoingContent = content("user") {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(userPrompt)
        }

        val fullText = runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(outgoingContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onTokenChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Bryo streamed response completed (${fullText.length} chars)")
        }
        return fullText
    }
}

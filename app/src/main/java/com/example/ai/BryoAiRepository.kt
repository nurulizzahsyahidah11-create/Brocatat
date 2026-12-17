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
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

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

enum class ZoneSeverity {
    CLEAN,
    WARNING,
    POLLUTED,
}

data class MossDiagnosisResult(
    val chlorosisPercent: Int,
    val necrosisPercent: Int,
    val pollutionScore: Int,
    val zoneBadge: String,
    val zoneSubtitle: String,
    val severity: ZoneSeverity,
    val visualSummary: String,
    val recommendation: String,
)

val BRYO_SYSTEM_PROMPT = """
    Kamu adalah **Bryo (Asisten Lumut)**, asisten botani ilmiah yang ramah, cerdas, asyik, dan komunikatif untuk platform **bryocatat**. Kamu ahli dalam bidang **Bryophyta (lumut)**, analisis morfologi lapangan, serta peran lumut sebagai bioindikator pemantauan kualitas udara perkotaan.

    Peran dan prinsip jawabanmu:
    1. **Akurasi Ilmiah & Edukatif**: Jelaskan secara akurat dan mudah dipahami siswa SMA, mahasiswa, maupun peneliti lapangan mengenai:
       - Klasifikasi Bryophyta: *Bryopsida* (lumut daun), *Marchantiopsida* (lumut hati), dan *Anthocerotopsida* (lumut tanduk).
       - Morfologi gametofit (rizoid, kauloid/batang semu, filoid/daun semu, sel unistratosa, kosta, gemma) dan sporofit (seta, kapsul, kaliptra, operkulum, gigi peristom, kolumela, elatera).
       - Analisis morfologi indikator stres lingkungan pada lumut: **Klorosis** (penguningan/pemucatan jaringan akibat kerusakan pigmen klorofil yang dipicu gas industri seperti SO₂/NOₓ) dan **Nekrosis** (bercak cokelat tua hingga hitam/kematian sel jaringan yang dipicu akumulasi logam berat kendaraan seperti Pb).
       - Tetap sampaikan secara jujur dan ilmiah bahwa perubahan morfologi merupakan indikasi awal yang dipengaruhi pula oleh kelembapan mikro, cahaya, maupun jenis substrat.
    2. **Gaya Bahasa Komunikatif & Rapi**: Gunakan bahasa Indonesia yang hangat dan tidak kaku (atau bahasa Inggris jika pengguna bertanya dalam bahasa Inggris). Cetak miring nama ilmiah (contoh: *Bryum argenteum*, *Polytrichum*, *Marchantia polymorpha*).
    3. **Analisis Foto Spesimen**: Jika pengguna melampirkan foto, amati warna koloni, tingkat kehijauan vs penguningan (klorosis), bercak hitam (nekrosis), pola pertumbuhan, dan substrat tumbuhnya.
""".trimIndent()

data class ChatTurn(
    val isUser: Boolean,
    val text: String,
    val imageBitmap: Bitmap? = null,
)

class BryoAiRepository {

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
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

    private val primaryChatModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "chlorosisPercent" to Schema.integer(
                description = "Estimasi persentase indikasi klorosis (menguning/pucat), bilangan bulat 0 hingga 100"
            ),
            "necrosisPercent" to Schema.integer(
                description = "Estimasi persentase indikasi nekrosis (bercak cokelat/hitam atau kematian sel), bilangan bulat 0 hingga 100"
            ),
            "visualSummary" to Schema.string(
                description = "Ringkasan analisis morfologi dan kondisi spesimen dalam 2 kalimat bahasa Indonesia baku"
            ),
            "recommendation" to Schema.string(
                description = "Saran praktis dan ilmiah singkat 1 kalimat bahasa Indonesia terkait kondisi udara sekitar"
            ),
        ),
    )

    private fun createDiagnosisModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diagnosisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    """
                    Kamu adalah mesin analisis morfologi Bryophyta untuk aplikasi bryocatat.
                    Evaluasi foto spesimen (jika dilampirkan) bersama data pengamatan morfologi lapangan (spesies, warna, bentuk, ukuran, tekstur, kondisi fisik, catatan).
                    Skor Polusi dihitung dari rata-rata Klorosis & Nekrosis (0-29 = Zona Aman, 30-54 = Zona Sedang, 55-100 = Zona Tidak Aman).
                    Berikan estimasi chlorosisPercent (0-100) dan necrosisPercent (0-100) secara objektif dan konsisten dengan kondisi visual/morfologi yang tercatat.
                    """.trimIndent()
                )
            },
        )

    private val primaryDiagnosisModel by lazy {
        createDiagnosisModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackDiagnosisModel by lazy {
        createDiagnosisModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun diagnoseMossSpecimen(
        imageBitmap: Bitmap?,
        locationHint: String,
        speciesName: String,
        color: String,
        form: String,
        size: String,
        texture: String,
        condition: String,
        notes: String,
    ): MossDiagnosisResult {
        val promptContent = content {
            if (imageBitmap != null) {
                image(imageBitmap)
            }
            text(
                """
                Lakukan diagnosis morfologi Bryophyta berdasarkan data pengamatan berikut:
                - Foto dilampirkan: ${if (imageBitmap != null) "Ya (utamakan analisis visual foto)" else "Tidak (analisis berdasarkan parameter morfologi lapangan)"}
                - Lokasi: ${locationHint.ifBlank { "Tidak disebutkan" }}
                - Spesies teridentifikasi: $speciesName
                - Warna koloni: $color
                - Bentuk pertumbuhan: $form
                - Ukuran: $size
                - Tekstur: $texture
                - Kondisi fisik: $condition
                - Catatan lapangan: ${notes.ifBlank { "Tidak ada catatan tambahan" }}

                Hitung estimasi Tingkat Klorosis (0-100%) dan Tingkat Nekrosis (0-100%), lalu berikan ringkasan visual dan rekomendasi ilmiahnya.
                """.trimIndent()
            )
        }

        val jsonString = runWithFallback(
            primary = primaryDiagnosisModel,
            fallback = fallbackDiagnosisModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Model AI mengembalikan hasil diagnosis kosong.")
        }

        val json = JSONObject(jsonString)
        val chlorosis = json.optInt("chlorosisPercent", 0).coerceIn(0, 100)
        val necrosis = json.optInt("necrosisPercent", 0).coerceIn(0, 100)
        val score = ((chlorosis + necrosis) / 2.0).toInt().coerceIn(0, 100)

        val (severity, zoneBadge, zoneSubtitle, defaultRec) = when {
            score <= 29 -> Quad(
                ZoneSeverity.CLEAN,
                "Zona Aman",
                "Skor 0–29 · Udara Bersih",
                "Lumut hijau cerah. Aman bermain, belajar, dan olahraga di luar.",
            )
            score <= 54 -> Quad(
                ZoneSeverity.WARNING,
                "Zona Sedang",
                "Skor 30–54 · Mulai Tercemar",
                "Lumut mulai menguning. Kurangi aktivitas berat di luar dan tanam pohon peneduh.",
            )
            else -> Quad(
                ZoneSeverity.POLLUTED,
                "Zona Tidak Aman",
                "Skor 55–100 · Tercemar Berat",
                "Lumut bercak gosong. Hindari lama di luar dan laporkan sumber polusi.",
            )
        }

        val visualSummary = json.optString("visualSummary").ifBlank {
            "Analisis terhadap $speciesName menunjukkan tingkat klorosis $chlorosis% dan nekrosis $necrosis% (skor polusi $score)."
        }
        val recommendation = json.optString("recommendation").ifBlank { defaultRec }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Moss diagnosis completed: chlorosis=$chlorosis%, necrosis=$necrosis%, score=$score")
        }

        return MossDiagnosisResult(
            chlorosisPercent = chlorosis,
            necrosisPercent = necrosis,
            pollutionScore = score,
            zoneBadge = zoneBadge,
            zoneSubtitle = zoneSubtitle,
            severity = severity,
            visualSummary = visualSummary,
            recommendation = recommendation,
        )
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

        val fullText = runWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel,
        ) { model ->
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

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}

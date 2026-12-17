package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BryoAiRepository
import com.example.ai.ChatTurn
import com.example.ai.MossDiagnosisResult
import com.example.data.ObservationCatalog
import com.example.data.ObservationRecord
import com.example.data.ObservationStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "BryoViewModel"

enum class BryoTab {
    HOME,
    OBSERVATION,
    MORPHOLOGY,
    CHAT,
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val imageBitmap: Bitmap? = null,
    val isStreaming: Boolean = false,
)

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data object Streaming : AiStreamState
    data class Error(val message: String) : AiStreamState
}

sealed interface DiagnosisUiState {
    data object Idle : DiagnosisUiState
    data object Analyzing : DiagnosisUiState
    data class Success(val result: MossDiagnosisResult) : DiagnosisUiState
    data class Error(val message: String) : DiagnosisUiState
}

data class LocationAverageStat(
    val location: String,
    val averageScore: Int,
    val count: Int,
)

data class BryoUiState(
    val activeTab: BryoTab = BryoTab.HOME,
    val observationImage: Bitmap? = null,
    val observationLocation: String = "",
    val observationTimestampMillis: Long = System.currentTimeMillis(),
    val selectedSpecies: String = ObservationCatalog.speciesList.first().name,
    val selectedColor: String = ObservationCatalog.colorOptions.first(),
    val selectedForm: String = ObservationCatalog.formOptions.first(),
    val selectedSize: String = ObservationCatalog.sizeOptions[1],
    val selectedTexture: String = ObservationCatalog.textureOptions.first(),
    val selectedCondition: String = ObservationCatalog.conditionOptions.first(),
    val observationNotes: String = "",
    val diagnosisState: DiagnosisUiState = DiagnosisUiState.Idle,
    val savedRecords: List<ObservationRecord> = emptyList(),
    val messages: List<ChatMessage> = emptyList(),
    val aiState: AiStreamState = AiStreamState.Idle,
    val pendingImage: Bitmap? = null,
    val lastFailedPrompt: String? = null,
    val lastFailedImage: Bitmap? = null,
) {
    val formattedObservationTime: String
        get() = formatTimestamp(observationTimestampMillis)

    val locationAverages: List<LocationAverageStat>
        get() = savedRecords
            .groupBy { it.location.trim().ifBlank { "Lokasi Tanpa Nama" } }
            .map { (loc, list) ->
                LocationAverageStat(
                    location = loc,
                    averageScore = list.map { it.pollutionScore }.average().toInt(),
                    count = list.size,
                )
            }
            .sortedByDescending { it.averageScore }
}

class BryoViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val aiRepository = BryoAiRepository()
    private val storage = ObservationStorage(application.applicationContext)

    private val _uiState = MutableStateFlow(BryoUiState())
    val uiState: StateFlow<BryoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = storage.loadRecords()
            _uiState.update { it.copy(savedRecords = loaded) }
        }
    }

    fun selectTab(tab: BryoTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setObservationImage(bitmap: Bitmap?) {
        _uiState.update {
            it.copy(
                observationImage = bitmap,
                diagnosisState = if (bitmap == null && it.diagnosisState is DiagnosisUiState.Error) {
                    DiagnosisUiState.Idle
                } else {
                    it.diagnosisState
                },
            )
        }
    }

    fun setObservationLocation(location: String) {
        _uiState.update { it.copy(observationLocation = location) }
    }

    fun setObservationTimestamp(timestampMillis: Long) {
        _uiState.update { it.copy(observationTimestampMillis = timestampMillis) }
    }

    fun setSelectedSpecies(species: String) {
        _uiState.update { it.copy(selectedSpecies = species) }
    }

    fun setSelectedColor(color: String) {
        _uiState.update { it.copy(selectedColor = color) }
    }

    fun setSelectedForm(form: String) {
        _uiState.update { it.copy(selectedForm = form) }
    }

    fun setSelectedSize(size: String) {
        _uiState.update { it.copy(selectedSize = size) }
    }

    fun setSelectedTexture(texture: String) {
        _uiState.update { it.copy(selectedTexture = texture) }
    }

    fun setSelectedCondition(condition: String) {
        _uiState.update { it.copy(selectedCondition = condition) }
    }

    fun setObservationNotes(notes: String) {
        _uiState.update { it.copy(observationNotes = notes) }
    }

    fun processMossDiagnosis() {
        val current = _uiState.value
        if (current.diagnosisState is DiagnosisUiState.Analyzing) {
            return
        }

        _uiState.update { it.copy(diagnosisState = DiagnosisUiState.Analyzing) }

        viewModelScope.launch {
            try {
                val result = aiRepository.diagnoseMossSpecimen(
                    imageBitmap = current.observationImage,
                    locationHint = current.observationLocation.trim(),
                    speciesName = current.selectedSpecies,
                    color = current.selectedColor,
                    form = current.selectedForm,
                    size = current.selectedSize,
                    texture = current.selectedTexture,
                    condition = current.selectedCondition,
                    notes = current.observationNotes.trim(),
                )

                val recordId = UUID.randomUUID().toString()
                val savedPhotoPath = current.observationImage?.let { bmp ->
                    storage.saveBitmap(recordId, bmp)
                }

                val cleanLocation = current.observationLocation.trim().ifBlank { "Lokasi Pengamatan" }
                val newRecord = ObservationRecord(
                    id = recordId,
                    location = cleanLocation,
                    timestampMillis = current.observationTimestampMillis,
                    formattedTime = formatTimestamp(current.observationTimestampMillis),
                    speciesName = current.selectedSpecies,
                    color = current.selectedColor,
                    form = current.selectedForm,
                    size = current.selectedSize,
                    texture = current.selectedTexture,
                    condition = current.selectedCondition,
                    notes = current.observationNotes.trim(),
                    chlorosisPercent = result.chlorosisPercent,
                    necrosisPercent = result.necrosisPercent,
                    pollutionScore = result.pollutionScore,
                    zoneLabel = result.zoneBadge,
                    severity = result.severity,
                    visualSummary = result.visualSummary,
                    recommendation = result.recommendation,
                    photoPath = savedPhotoPath,
                )

                val updatedRecords = (listOf(newRecord) + _uiState.value.savedRecords)
                    .sortedByDescending { it.timestampMillis }
                storage.saveAllRecords(updatedRecords)

                _uiState.update { state ->
                    state.copy(
                        diagnosisState = DiagnosisUiState.Success(result),
                        savedRecords = updatedRecords,
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Moss diagnosis timed out", e)
                _uiState.update {
                    it.copy(
                        diagnosisState = DiagnosisUiState.Error(
                            "Proses analisis melebihi batas waktu. Periksa koneksi internet lalu coba lagi."
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Moss diagnosis failed", e)
                _uiState.update {
                    it.copy(diagnosisState = DiagnosisUiState.Error(mapFriendlyAiError(e)))
                }
            }
        }
    }

    fun deleteObservationRecord(recordId: String) {
        viewModelScope.launch {
            val target = _uiState.value.savedRecords.find { it.id == recordId }
            storage.deletePhoto(target?.photoPath)
            val updated = _uiState.value.savedRecords.filterNot { it.id == recordId }
            storage.saveAllRecords(updated)
            _uiState.update { it.copy(savedRecords = updated) }
        }
    }

    fun clearAllRecords() {
        viewModelScope.launch {
            _uiState.value.savedRecords.forEach { storage.deletePhoto(it.photoPath) }
            storage.saveAllRecords(emptyList())
            _uiState.update { it.copy(savedRecords = emptyList()) }
        }
    }

    suspend fun loadRecordPhoto(photoPath: String): Bitmap? = storage.loadSavedBitmap(photoPath)

    fun setPendingImage(bitmap: Bitmap?) {
        _uiState.update { it.copy(pendingImage = bitmap) }
    }

    fun startNewChat() {
        _uiState.update {
            it.copy(
                messages = emptyList(),
                aiState = AiStreamState.Idle,
                pendingImage = null,
                lastFailedPrompt = null,
                lastFailedImage = null,
            )
        }
    }

    fun askBryoFromReference(prompt: String) {
        _uiState.update { it.copy(activeTab = BryoTab.CHAT) }
        sendMessage(prompt = prompt, attachedBitmap = null)
    }

    fun sendMessage(prompt: String, attachedBitmap: Bitmap? = _uiState.value.pendingImage) {
        val cleanedPrompt = prompt.trim().ifEmpty {
            if (attachedBitmap != null) {
                "Tolong identifikasi spesimen lumut (Bryophyta) pada foto ini, cek tanda klorosis maupun nekrosisnya, dan jelaskan morfologinya."
            } else {
                return
            }
        }

        if (_uiState.value.aiState is AiStreamState.Loading || _uiState.value.aiState is AiStreamState.Streaming) {
            return
        }

        val currentHistory = _uiState.value.messages
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .map { ChatTurn(isUser = it.isUser, text = it.text, imageBitmap = it.imageBitmap) }

        val userMsg = ChatMessage(
            isUser = true,
            text = cleanedPrompt,
            imageBitmap = attachedBitmap,
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val assistantPlaceholder = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true,
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + assistantPlaceholder,
                aiState = AiStreamState.Loading,
                pendingImage = null,
                lastFailedPrompt = null,
                lastFailedImage = null,
            )
        }

        executeStreamingInference(
            history = currentHistory,
            prompt = cleanedPrompt,
            imageBitmap = attachedBitmap,
            assistantMsgId = assistantMsgId,
        )
    }

    fun retryLastMessage() {
        val state = _uiState.value
        val prompt = state.lastFailedPrompt ?: return
        val image = state.lastFailedImage

        val cleanedMessages = state.messages.dropLastWhile { !it.isUser && it.text.isBlank() }
        val historyWithoutFailed = cleanedMessages
            .dropLast(1)
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .map { ChatTurn(isUser = it.isUser, text = it.text, imageBitmap = it.imageBitmap) }

        val assistantMsgId = UUID.randomUUID().toString()
        val assistantPlaceholder = ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true,
        )

        _uiState.update {
            it.copy(
                messages = cleanedMessages + assistantPlaceholder,
                aiState = AiStreamState.Loading,
                lastFailedPrompt = null,
                lastFailedImage = null,
            )
        }

        executeStreamingInference(
            history = historyWithoutFailed,
            prompt = prompt,
            imageBitmap = image,
            assistantMsgId = assistantMsgId,
        )
    }

    private fun executeStreamingInference(
        history: List<ChatTurn>,
        prompt: String,
        imageBitmap: Bitmap?,
        assistantMsgId: String,
    ) {
        viewModelScope.launch {
            try {
                val fullReply = aiRepository.streamReply(
                    history = history,
                    userPrompt = prompt,
                    imageBitmap = imageBitmap,
                ) { partialText ->
                    _uiState.update { state ->
                        val updatedMessages = state.messages.map { msg ->
                            if (msg.id == assistantMsgId) {
                                msg.copy(text = partialText, isStreaming = true)
                            } else {
                                msg
                            }
                        }
                        state.copy(
                            messages = updatedMessages,
                            aiState = AiStreamState.Streaming,
                        )
                    }
                }

                if (fullReply.isNotBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(text = fullReply, isStreaming = false)
                                } else {
                                    msg
                                }
                            },
                            aiState = AiStreamState.Idle,
                        )
                    }
                } else {
                    handleFailure(
                        assistantMsgId = assistantMsgId,
                        prompt = prompt,
                        imageBitmap = imageBitmap,
                        errorMessage = "Bryo tidak menerima respons teks dari model AI. Silakan coba lagi.",
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Streaming timed out after fallback attempt", e)
                handleFailure(
                    assistantMsgId = assistantMsgId,
                    prompt = prompt,
                    imageBitmap = imageBitmap,
                    errorMessage = "Koneksi ke asisten AI melebihi batas waktu. Periksa jaringan lalu coba lagi.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Bryo AI streaming failed", e)
                handleFailure(
                    assistantMsgId = assistantMsgId,
                    prompt = prompt,
                    imageBitmap = imageBitmap,
                    errorMessage = mapFriendlyAiError(e),
                )
            }
        }
    }

    private fun mapFriendlyAiError(e: Exception): String {
        val raw = e.localizedMessage.orEmpty()
        return when {
            "Default FirebaseApp is not initialized" in raw ->
                "Konfigurasi Firebase (app/google-services.json) belum terbawa di APK ini. Pastikan file tersebut ikut ter-push ke GitHub sebelum build APK."
            "app check" in raw.lowercase() || "403" in raw ->
                "Verifikasi App Check Firebase ditolak (HTTP 403). Jalankan melalui pratinjau AI Studio atau periksa pengaturan App Check proyek Firebase."
            "unknownhost" in raw.lowercase() || "unable to resolve host" in raw.lowercase() || "network" in raw.lowercase() ->
                "Tidak dapat terhubung ke server AI. Periksa koneksi internet Anda lalu coba lagi."
            raw.isNotBlank() -> raw
            else -> "Gagal terhubung ke layanan Gemini AI."
        }
    }

    private fun handleFailure(
        assistantMsgId: String,
        prompt: String,
        imageBitmap: Bitmap?,
        errorMessage: String,
    ) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.filterNot { it.id == assistantMsgId },
                aiState = AiStreamState.Error(errorMessage),
                lastFailedPrompt = prompt,
                lastFailedImage = imageBitmap,
            )
        }
    }
}

private fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy, HH.mm", Locale.getDefault())
    return sdf.format(Date(millis))
}

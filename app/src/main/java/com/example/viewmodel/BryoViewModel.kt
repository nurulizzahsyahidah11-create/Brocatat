package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.BryoAiRepository
import com.example.ai.ChatTurn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "BryoViewModel"

enum class BryoTab {
    WEB,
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

data class BryoUiState(
    val activeTab: BryoTab = BryoTab.WEB,
    val messages: List<ChatMessage> = emptyList(),
    val aiState: AiStreamState = AiStreamState.Idle,
    val pendingImage: Bitmap? = null,
    val lastFailedPrompt: String? = null,
    val lastFailedImage: Bitmap? = null,
)

class BryoViewModel(
    private val aiRepository: BryoAiRepository = BryoAiRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(BryoUiState())
    val uiState: StateFlow<BryoUiState> = _uiState.asStateFlow()

    fun selectTab(tab: BryoTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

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
                "Tolong identifikasi spesimen lumut (Bryophyta) pada foto ini, jelaskan ciri morfologi gametofit maupun sporofit yang terlihat, serta kemungkinan kelas atau taksanya."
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
                val friendly = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Gagal terhubung ke layanan Gemini AI."
                handleFailure(
                    assistantMsgId = assistantMsgId,
                    prompt = prompt,
                    imageBitmap = imageBitmap,
                    errorMessage = friendly,
                )
            }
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

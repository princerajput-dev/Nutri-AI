package com.example.nutri.ui.viewmodel

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nutri.AppContainer
import com.example.nutri.data.ai.AiChatMessage
import com.example.nutri.data.ai.AiResult
import com.example.nutri.data.ai.AiTabMode
import com.example.nutri.data.ai.AssistantRepository
import com.example.nutri.data.ai.CookingStyle
import com.example.nutri.data.ai.FoodScanResult
import com.example.nutri.data.ai.ImageCompressor
import com.example.nutri.data.ai.NutritionContextSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class AiUiState(
    val activeMode: AiTabMode = AiTabMode.ScanFood,
    val isLiveAiConfigured: Boolean = false,
    // Ask AI state
    val promptInput: String = "",
    val messages: List<AiChatMessage> = emptyList(),
    val isAsking: Boolean = false,
    // Scan Food state
    val cookingStyle: CookingStyle = CookingStyle.HomeCooked,
    val userNote: String = "",
    val fixResultInput: String = "",
    val selectedPreviewBitmap: Bitmap? = null,
    val selectedImageBytes: ByteArray? = null,
    val scanResult: FoodScanResult? = null,
    val isScanning: Boolean = false,
    val scanError: String? = null,
    val lastImageSizeKb: Int? = null
)

/**
 * ViewModel powering the AI tab's two modes:
 * 1. **Ask AI** — conversational nutrition Q&A grounded in real today's Room totals.
 * 2. **Scan Food** — multimodal food analysis with Indian cooking style calibration,
 *    follow-up chips, stateful `Fix Result` corrections, and Review-before-Save into Room.
 */
class AiViewModel(
    private val assistantRepository: AssistantRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {

    private val _state = MutableStateFlow(
        AiUiState(isLiveAiConfigured = assistantRepository.isLiveAiConfigured)
    )
    val state: StateFlow<AiUiState> = _state.asStateFlow()

    fun selectMode(mode: AiTabMode) {
        _state.update { it.copy(activeMode = mode) }
    }

    fun updatePromptInput(text: String) {
        _state.update { it.copy(promptInput = text) }
    }

    fun sendQuestion(nutritionContext: NutritionContextSnapshot?) {
        val prompt = _state.value.promptInput.trim()
        if (prompt.isEmpty() || _state.value.isAsking) return

        val userMessage = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt
        )
        _state.update {
            it.copy(
                promptInput = "",
                messages = it.messages + userMessage,
                isAsking = true
            )
        }

        viewModelScope.launch {
            val result = assistantRepository.askQuestion(
                prompt = prompt,
                nutritionContext = nutritionContext
            )
            val replyMessage = when (result) {
                is AiResult.Success -> AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = result.data
                )
                is AiResult.Error -> AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = result.message,
                    isError = true
                )
            }
            _state.update {
                it.copy(
                    messages = it.messages + replyMessage,
                    isAsking = false
                )
            }
        }
    }

    fun selectCookingStyle(style: CookingStyle) {
        _state.update { it.copy(cookingStyle = style) }
    }

    fun updateUserNote(note: String) {
        _state.update { it.copy(userNote = note) }
    }

    fun updateFixResultInput(text: String) {
        _state.update { it.copy(fixResultInput = text) }
    }

    fun onPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                imageCompressor.compressUri(uri)
            }.onSuccess { bytes ->
                _state.update {
                    it.copy(
                        selectedImageBytes = bytes,
                        lastImageSizeKb = (bytes.size / 1024).coerceAtLeast(1),
                        selectedPreviewBitmap = null,
                        scanResult = null,
                        scanError = null
                    )
                }
                analyzeSelectedPhoto()
            }.onFailure { error ->
                _state.update {
                    it.copy(scanError = error.message ?: "Could not load selected photo.")
                }
            }
        }
    }

    fun onCameraBitmapCaptured(bitmap: Bitmap) {
        viewModelScope.launch {
            runCatching {
                imageCompressor.compressBitmap(bitmap)
            }.onSuccess { bytes ->
                _state.update {
                    it.copy(
                        selectedPreviewBitmap = bitmap,
                        selectedImageBytes = bytes,
                        lastImageSizeKb = (bytes.size / 1024).coerceAtLeast(1),
                        scanResult = null,
                        scanError = null
                    )
                }
                analyzeSelectedPhoto()
            }.onFailure { error ->
                _state.update {
                    it.copy(scanError = error.message ?: "Could not process camera photo.")
                }
            }
        }
    }

    fun analyzeSelectedPhoto(fixCorrection: String? = null) {
        val current = _state.value
        val bytes = current.selectedImageBytes ?: run {
            _state.update { it.copy(scanError = "Take or pick a meal photo first.") }
            return
        }
        if (current.isScanning) return

        _state.update {
            it.copy(
                isScanning = true,
                scanError = null,
                fixResultInput = if (fixCorrection != null) "" else it.fixResultInput
            )
        }

        viewModelScope.launch {
            val result = assistantRepository.scanFood(
                imageBytes = bytes,
                cookingStyle = current.cookingStyle,
                userNote = current.userNote.takeIf { it.isNotBlank() },
                fixResult = fixCorrection?.trim()?.takeIf { it.isNotEmpty() },
                previousResult = if (fixCorrection != null) current.scanResult else null
            )
            when (result) {
                is AiResult.Success -> _state.update {
                    it.copy(
                        scanResult = result.data,
                        isScanning = false,
                        scanError = null
                    )
                }
                is AiResult.Error -> _state.update {
                    it.copy(
                        isScanning = false,
                        scanError = result.message
                    )
                }
            }
        }
    }

    fun applyFollowUpChip(chipText: String) {
        analyzeSelectedPhoto(fixCorrection = chipText)
    }

    fun submitFixCorrection() {
        val correction = _state.value.fixResultInput.trim()
        if (correction.isEmpty()) return
        analyzeSelectedPhoto(fixCorrection = correction)
    }

    fun clearScan() {
        _state.update {
            it.copy(
                selectedPreviewBitmap = null,
                selectedImageBytes = null,
                scanResult = null,
                scanError = null,
                fixResultInput = "",
                lastImageSizeKb = null
            )
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(AiViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return AiViewModel(
                        assistantRepository = container.assistantRepository,
                        imageCompressor = container.imageCompressor
                    ) as T
                }
            }
    }
}

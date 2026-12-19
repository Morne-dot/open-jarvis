package com.openjarvis.app.ui

import android.app.Application
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import com.openjarvis.app.R
import com.openjarvis.app.data.ChatMessage
import com.openjarvis.app.speech.SpeechInput
import com.openjarvis.app.speech.SpeechOutput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val input: String = "",
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val notice: String? = null,
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application
        get() = getApplication()

    private val _uiState = MutableStateFlow(
        ChatUiState(
            messages = listOf(
                ChatMessage(
                    id = 1L,
                    text = application.getString(R.string.welcome_message),
                    fromUser = false,
                ),
            ),
        ),
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val speechInput = SpeechInput(application)
    private val speechOutput = SpeechOutput(application).apply {
        onSpeakingChanged = { speaking -> _uiState.update { it.copy(isSpeaking = speaking) } }
    }

    private var nextId = 2L
    private var sessionActive = false

    fun onInputChange(text: String) {
        _uiState.update { it.copy(input = text) }
    }

    fun send() {
        val state = _uiState.value
        val text = state.input.trim()
        if (text.isEmpty() || state.isListening) return

        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage(nextId++, text, fromUser = true),
                input = "",
                notice = null,
            )
        }

        // Phase 1: no skills or research yet. Echo the input and speak a short reply.
        val reply = app.getString(R.string.reply_placeholder, text)
        _uiState.update {
            it.copy(messages = it.messages + ChatMessage(nextId++, reply, fromUser = false))
        }
        speechOutput.speak(reply)
    }

    fun startListening() {
        if (sessionActive) return
        if (!speechInput.isAvailable) {
            _uiState.update { it.copy(notice = app.getString(R.string.speech_unavailable)) }
            return
        }
        speechOutput.stop()
        sessionActive = true
        _uiState.update { it.copy(isListening = true, notice = null) }

        speechInput.start(
            onPartial = { text ->
                if (sessionActive) _uiState.update { it.copy(input = text) }
            },
            onResult = { text ->
                if (sessionActive) {
                    sessionActive = false
                    val trimmed = text.trim()
                    if (trimmed.isNotEmpty()) {
                        _uiState.update { it.copy(isListening = false, input = trimmed) }
                        send()
                    } else {
                        _uiState.update {
                            it.copy(isListening = false, notice = app.getString(R.string.speech_no_match))
                        }
                    }
                }
            },
            onError = { code ->
                if (sessionActive) {
                    sessionActive = false
                    _uiState.update {
                        it.copy(isListening = false, notice = app.getString(errorMessage(code)))
                    }
                }
            },
        )
    }

    fun stopListening() {
        if (!sessionActive) return
        speechInput.stop()
    }

    fun stopSpeaking() {
        speechOutput.stop()
    }

    fun onMicrophoneGranted() {
        _uiState.update { it.copy(notice = app.getString(R.string.mic_ready)) }
    }

    fun onMicrophoneDenied() {
        _uiState.update { it.copy(notice = app.getString(R.string.mic_denied)) }
    }

    override fun onCleared() {
        speechInput.destroy()
        speechOutput.destroy()
        super.onCleared()
    }

    private fun errorMessage(code: Int): Int = when (code) {
        SpeechRecognizer.ERROR_NO_MATCH,
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> R.string.speech_no_match
        SpeechRecognizer.ERROR_AUDIO -> R.string.speech_audio_error
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> R.string.speech_network_error
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> R.string.speech_permission_error
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> R.string.speech_busy
        else -> R.string.speech_failed
    }
}

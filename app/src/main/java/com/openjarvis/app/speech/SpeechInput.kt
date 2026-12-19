package com.openjarvis.app.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

/**
 * Wraps the phone's built-in speech to text engine.
 * Create it on the main thread.
 */
class SpeechInput(context: Context) {

    private val recognizer: SpeechRecognizer? =
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
        } else {
            null
        }

    private var onPartialResult: (String) -> Unit = {}
    private var onFinalResult: (String) -> Unit = {}
    private var onErrorCode: (Int) -> Unit = {}

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults?.firstResult().orEmpty()
            if (text.isNotBlank()) onPartialResult(text)
        }

        override fun onResults(results: Bundle?) {
            onFinalResult(results?.firstResult().orEmpty())
        }

        override fun onError(error: Int) {
            onErrorCode(error)
        }
    }

    val isAvailable: Boolean
        get() = recognizer != null

    fun start(
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (Int) -> Unit,
    ) {
        onPartialResult = onPartial
        onFinalResult = onResult
        onErrorCode = onError

        val engine = recognizer
        if (engine == null) {
            onError(SpeechRecognizer.ERROR_CLIENT)
            return
        }

        engine.setRecognitionListener(listener)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            engine.startListening(intent)
        } catch (e: SecurityException) {
            onError(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS)
        }
    }

    /** Ask the engine to finish and return its best result. */
    fun stop() {
        recognizer?.stopListening()
    }

    fun destroy() {
        recognizer?.destroy()
    }

    private fun Bundle.firstResult(): String? =
        getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
}

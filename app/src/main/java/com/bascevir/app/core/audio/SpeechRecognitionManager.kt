package com.bascevir.app.core.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

interface SpeechRecognitionController {
    fun startListening(
        bcp47Tag: String,
        preferOffline: Boolean,
        onPartialResult: (String) -> Unit,
        onRmsChanged: (Float) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    )

    fun stopListening()
    fun cancel()
    fun destroy()
}

class AndroidSpeechRecognitionManager(
    private val context: Context
) : SpeechRecognitionController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var lastPartialText: String = ""
    private var isSessionActive: Boolean = false

    override fun startListening(
        bcp47Tag: String,
        preferOffline: Boolean,
        onPartialResult: (String) -> Unit,
        onRmsChanged: (Float) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        runOnMain {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                onError("Bu cihazda konuşma tanıma servisi bulunamadı.")
                return@runOnMain
            }

            destroyInternal()
            lastPartialText = ""
            isSessionActive = true

            val sr = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = sr

            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit

                override fun onRmsChanged(rmsdB: Float) {
                    if (isSessionActive) {
                        onRmsChanged(rmsdB.coerceIn(0f, 12f))
                    }
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    if (!isSessionActive) return
                    isSessionActive = false
                    // Eger kullanici konustuysa ama son paket gelmeden timeout olduysa partial metni kurtar
                    if (lastPartialText.isNotBlank() &&
                        (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                            error == SpeechRecognizer.ERROR_NO_MATCH)
                    ) {
                        onFinalResult(lastPartialText.trim())
                        return
                    }
                    onError(mapErrorMessage(error, preferOffline))
                }

                override fun onResults(results: Bundle?) {
                    if (!isSessionActive) return
                    isSessionActive = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull()?.trim().orEmpty()
                    val finalText = best.ifBlank { lastPartialText.trim() }
                    if (finalText.isBlank()) {
                        onError("Ses anlaşılamadı, lütfen tekrar deneyin.")
                    } else {
                        onFinalResult(finalText)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    if (!isSessionActive) return
                    val matches =
                        partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull()?.trim().orEmpty()
                    if (text.isNotBlank()) {
                        lastPartialText = text
                        onPartialResult(text)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
                putExtra(
                    RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS,
                    1500L
                )
                if (preferOffline) {
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                }
            }

            try {
                sr.startListening(intent)
            } catch (e: Exception) {
                isSessionActive = false
                onError("Mikrofon başlatılamadı: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    override fun stopListening() {
        runOnMain {
            try {
                recognizer?.stopListening()
            } catch (_: Exception) {
                // Ignore if already stopped
            }
        }
    }

    override fun cancel() {
        runOnMain {
            isSessionActive = false
            lastPartialText = ""
            try {
                recognizer?.cancel()
            } catch (_: Exception) {
                // Ignore
            }
        }
    }

    override fun destroy() {
        runOnMain {
            destroyInternal()
        }
    }

    private fun destroyInternal() {
        isSessionActive = false
        lastPartialText = ""
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
            // Ignore cleanup errors
        } finally {
            recognizer = null
        }
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun mapErrorMessage(errorCode: Int, preferOffline: Boolean): String = when (errorCode) {
        SpeechRecognizer.ERROR_AUDIO -> "Ses kaydı sırasında bir hata oluştu."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mikrofon izni verilmedi."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            if (preferOffline) {
                "Offline ses tanıma paketi bu dil için cihazda yüklü olmayabilir."
            } else {
                "Ses tanıma için ağ bağlantısı kurulamadı."
            }

        SpeechRecognizer.ERROR_NO_MATCH -> "Konuşma anlaşılamadı, lütfen tekrar deneyin."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Ses tanıma servisi meşgul, tekrar deneyin."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Konuşma algılanamadı."
        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            "Seçili dil bu cihazın ses tanıma servisinde kullanılamıyor."

        else -> "Ses tanıma hatası (kod: $errorCode)."
    }
}

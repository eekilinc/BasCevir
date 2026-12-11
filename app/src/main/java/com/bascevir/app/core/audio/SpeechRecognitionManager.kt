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
    fun warmUp() {}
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
    private var isReadyForSpeech: Boolean = false
    private var pendingStopAfterReady: Boolean = false
    private var retryRunnable: Runnable? = null

    override fun warmUp() {
        runOnMain {
            if (recognizer == null && SpeechRecognizer.isRecognitionAvailable(context)) {
                runCatching {
                    recognizer = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                }
            }
        }
    }

    override fun startListening(
        bcp47Tag: String,
        preferOffline: Boolean,
        onPartialResult: (String) -> Unit,
        onRmsChanged: (Float) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        startListeningInternal(
            bcp47Tag = bcp47Tag,
            preferOffline = preferOffline,
            attempt = 0,
            onPartialResult = onPartialResult,
            onRmsChanged = onRmsChanged,
            onFinalResult = onFinalResult,
            onError = onError
        )
    }

    private fun startListeningInternal(
        bcp47Tag: String,
        preferOffline: Boolean,
        attempt: Int,
        onPartialResult: (String) -> Unit,
        onRmsChanged: (Float) -> Unit,
        onFinalResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        runOnMain {
            clearPendingRetry()

            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                onError("Bu cihazda konuşma tanıma servisi bulunamadı.")
                return@runOnMain
            }

            // Onceki aktif oturumu temizle; yeniden olusturma gerekirse temizle
            if (attempt > 0) {
                destroyInternal()
            } else {
                try {
                    recognizer?.cancel()
                } catch (_: Exception) {
                    destroyInternal()
                }
            }

            lastPartialText = ""
            isSessionActive = true
            isReadyForSpeech = false
            pendingStopAfterReady = false

            val sr = recognizer ?: SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
                .also { recognizer = it }

            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (!isSessionActive) return
                    isReadyForSpeech = true
                    if (pendingStopAfterReady) {
                        pendingStopAfterReady = false
                        // Kullanici cok erken biraktiysa kisa bir bekleme ile durdur
                        mainHandler.postDelayed({
                            if (isSessionActive) {
                                runCatching { recognizer?.stopListening() }
                            }
                        }, 180L)
                    }
                }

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

                    // Kullanici konustuysa ama final gelmeden timeout/no-match olduysa partial metni kurtar
                    if (lastPartialText.isNotBlank() &&
                        (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                            error == SpeechRecognizer.ERROR_NO_MATCH)
                    ) {
                        isSessionActive = false
                        onFinalResult(lastPartialText.trim())
                        return
                    }

                    // Ilk acilis (cold start) veya gecici servis hatasinda kullaniciya hata gostermeden 1 kez sessizce tekrar dene
                    val isColdStartTransientError = !isReadyForSpeech && (
                        error == SpeechRecognizer.ERROR_CLIENT ||
                            error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                            error == SpeechRecognizer.ERROR_AUDIO ||
                            error == ERROR_SERVER_DISCONNECTED
                        )

                    val isOfflineLanguageRetryable = preferOffline && (
                        error == ERROR_LANGUAGE_UNAVAILABLE ||
                            error == ERROR_LANGUAGE_NOT_SUPPORTED ||
                            error == SpeechRecognizer.ERROR_NETWORK ||
                            error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                        )

                    if (attempt == 0 && (isColdStartTransientError || isOfflineLanguageRetryable)) {
                        val nextPreferOffline = if (isOfflineLanguageRetryable) false else preferOffline
                        val runnable = Runnable {
                            if (isSessionActive) {
                                startListeningInternal(
                                    bcp47Tag = bcp47Tag,
                                    preferOffline = nextPreferOffline,
                                    attempt = 1,
                                    onPartialResult = onPartialResult,
                                    onRmsChanged = onRmsChanged,
                                    onFinalResult = onFinalResult,
                                    onError = onError
                                )
                            }
                        }
                        retryRunnable = runnable
                        mainHandler.postDelayed(runnable, 180L)
                        return
                    }

                    isSessionActive = false
                    // Hata alan recognizer instance'ini tazele ki bir sonraki basista temiz baslasin
                    destroyInternal()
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
                destroyInternal()
                onError("Mikrofon başlatılamadı: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    override fun stopListening() {
        runOnMain {
            if (!isSessionActive) return@runOnMain
            if (!isReadyForSpeech) {
                pendingStopAfterReady = true
                return@runOnMain
            }
            try {
                recognizer?.stopListening()
            } catch (_: Exception) {
                // Ignore if already stopped
            }
        }
    }

    override fun cancel() {
        runOnMain {
            clearPendingRetry()
            isSessionActive = false
            isReadyForSpeech = false
            pendingStopAfterReady = false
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
            clearPendingRetry()
            destroyInternal()
        }
    }

    private fun clearPendingRetry() {
        retryRunnable?.let { mainHandler.removeCallbacks(it) }
        retryRunnable = null
    }

    private fun destroyInternal() {
        isSessionActive = false
        isReadyForSpeech = false
        pendingStopAfterReady = false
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
        SpeechRecognizer.ERROR_CLIENT -> "Ses tanıma servisi hazırlanırken kesildi, lütfen tekrar deneyin."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Mikrofon izni verilmedi."
        SpeechRecognizer.ERROR_NETWORK,
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            if (preferOffline) {
                "Bu dil için cihazda offline ses tanıma paketi yüklü değil."
            } else {
                "Ses tanıma için ağ bağlantısı kurulamadı."
            }

        SpeechRecognizer.ERROR_NO_MATCH -> "Konuşma anlaşılamadı, lütfen tekrar deneyin."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Ses tanıma servisi meşgul, tekrar deneyin."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Konuşma algılanamadı."
        ERROR_SERVER_DISCONNECTED -> "Ses servisi bağlantısı yenileniyor, tekrar deneyin."
        ERROR_LANGUAGE_NOT_SUPPORTED,
        ERROR_LANGUAGE_UNAVAILABLE ->
            "Seçili dil bu cihazın ses tanıma servisinde kullanılamıyor."

        else -> "Ses tanıma hatası (kod: $errorCode)."
    }

    private companion object {
        const val ERROR_SERVER_DISCONNECTED = 11
        const val ERROR_LANGUAGE_NOT_SUPPORTED = 12
        const val ERROR_LANGUAGE_UNAVAILABLE = 13
    }
}

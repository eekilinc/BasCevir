package com.bascevir.app.core.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

interface TtsController {
    fun speak(
        text: String,
        bcp47Tag: String,
        utteranceId: String,
        speechRate: Float,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    )

    fun stop()
    fun shutdown()
}

class AndroidTtsManager(
    context: Context
) : TtsController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    @Volatile
    private var isInitialized = false

    private var activeUtteranceId: String? = null
    private var onStartCallback: (() -> Unit)? = null
    private var onDoneCallback: (() -> Unit)? = null
    private var onErrorCallback: ((String) -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isInitialized = status == TextToSpeech.SUCCESS
            if (isInitialized) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId == activeUtteranceId) {
                            mainHandler.post { onStartCallback?.invoke() }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == activeUtteranceId) {
                            activeUtteranceId = null
                            mainHandler.post { onDoneCallback?.invoke() }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId == activeUtteranceId) {
                            activeUtteranceId = null
                            mainHandler.post { onErrorCallback?.invoke("Seslendirme başarısız oldu.") }
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == activeUtteranceId) {
                            activeUtteranceId = null
                            mainHandler.post {
                                onErrorCallback?.invoke("Seslendirme hatası (kod: $errorCode).")
                            }
                        }
                    }
                })
            }
        }
    }

    override fun speak(
        text: String,
        bcp47Tag: String,
        utteranceId: String,
        speechRate: Float,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    ) {
        val engine = tts
        if (!isInitialized || engine == null) {
            onError("Seslendirme motoru henüz hazır değil.")
            return
        }

        val locale = Locale.forLanguageTag(bcp47Tag)
        val availability = engine.isLanguageAvailable(locale)
        if (availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            // Fallback to base language (e.g. en-US -> en)
            val baseLocale = Locale.forLanguageTag(bcp47Tag.substringBefore("-"))
            val baseAvailability = engine.isLanguageAvailable(baseLocale)
            if (baseAvailability == TextToSpeech.LANG_MISSING_DATA ||
                baseAvailability == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                onError("Bu dil için cihazda seslendirme (TTS) verisi bulunamadı.")
                return
            }
            engine.language = baseLocale
        } else {
            engine.language = locale
        }

        engine.setSpeechRate(speechRate.coerceIn(0.6f, 1.5f))
        activeUtteranceId = utteranceId
        onStartCallback = onStart
        onDoneCallback = onDone
        onErrorCallback = onError

        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            activeUtteranceId = null
            onError("Seslendirme başlatılamadı.")
        }
    }

    override fun stop() {
        activeUtteranceId = null
        onStartCallback = null
        onDoneCallback = null
        onErrorCallback = null
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore
        }
    }

    override fun shutdown() {
        stop()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignore
        } finally {
            tts = null
            isInitialized = false
        }
    }
}

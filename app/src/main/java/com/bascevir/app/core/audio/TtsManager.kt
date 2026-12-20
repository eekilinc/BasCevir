package com.bascevir.app.core.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.bascevir.app.feature.translator.domain.VoiceGender
import java.util.Locale

interface TtsController {
    fun speak(
        text: String,
        bcp47Tag: String,
        utteranceId: String,
        speechRate: Float,
        voiceGender: VoiceGender = VoiceGender.DEFAULT,
        preferOffline: Boolean = false,
        onStart: () -> Unit,
        onDone: () -> Unit,
        onError: (String) -> Unit
    )

    fun stop()
    fun shutdown()
    fun isLanguageDataAvailable(bcp47Tag: String): Boolean = false
}

data class VoiceDescriptor(
    val id: String,
    val localeTag: String,
    val isNetworkRequired: Boolean,
    val features: Set<String>
)

data class VoiceSelectionPlan(
    val selectedVoiceId: String?,
    val pitch: Float
)

/**
 * Android cihazlardaki TTS ses adlari ve ozelliklerine gore Kadin/Erkek ses secimi.
 * Eger dil icin yalnizca tek ses yukluyse dogal ton (pitch) ayari ile ayristirir.
 */
object VoiceGenderSelector {

    // Google TTS cihaz ici ve ag sesleri icin bilinen cinsiyet kodlari
    private val knownFemaleTokens = setOf(
        "female", "woman", "kadin",
        // Google TTS: TR, EN, DE, FR, ES, ZH, AR, RU, JA, KO, IT
        "ama", "cfs", "tpf", "sfg", "iob", "iog", "tpc", "fis", "gba", "gbc", "gbg",
        "deb", "nfh", "vlf", "eef", "tdf", "cpg", "jad", "kod", "itb"
    )

    private val knownMaleTokens = setOf(
        "male", "man", "erkek",
        // Google TTS: TR, EN, DE, FR, ES, ZH, AR, RU, JA, KO, IT
        "efu", "mfm", "tmc", "tpd", "iom", "iol", "sfb", "gbb", "gbd", "rjs",
        "dea", "deg", "vlm", "frb", "frd", "esd", "cfd", "cph", "jab", "koc", "itc"
    )

    fun selectVoice(
        availableVoices: List<VoiceDescriptor>,
        bcp47Tag: String,
        gender: VoiceGender,
        preferOffline: Boolean
    ): VoiceSelectionPlan {
        val targetLang = bcp47Tag.substringBefore("-").lowercase()
        val exactTag = bcp47Tag.lowercase()

        val languageMatches = availableVoices.filter { v ->
            val vTag = v.localeTag.lowercase()
            vTag == exactTag || vTag.substringBefore("-") == targetLang
        }

        // Exact locale eslesenleri ve offline tercihinde yerel sesleri one al
        val prioritized = languageMatches.sortedWith(
            compareBy<VoiceDescriptor>(
                { if (preferOffline && it.isNetworkRequired) 1 else 0 },
                { if (it.localeTag.lowercase() == exactTag) 0 else 1 },
                { if (it.isNetworkRequired) 1 else 0 },
                { it.id }
            )
        )

        if (gender == VoiceGender.DEFAULT || prioritized.isEmpty()) {
            val defaultVoice = prioritized.firstOrNull()
            return VoiceSelectionPlan(
                selectedVoiceId = defaultVoice?.id,
                pitch = 1.0f
            )
        }

        val matchingVoices = prioritized.filter { classifyGender(it) == gender }
        if (matchingVoices.isNotEmpty()) {
            // Gercek kadin/erkek sesi bulundu -> dogal pitch
            return VoiceSelectionPlan(
                selectedVoiceId = matchingVoices.first().id,
                pitch = 1.0f
            )
        }

        // Bilinen etiketle eslesmediyse ama birden fazla yerel ses varsa farkli bir ses sec + hafif pitch uygula
        val distinctCandidate = if (prioritized.size >= 2) {
            if (gender == VoiceGender.FEMALE) prioritized.first() else prioritized.last()
        } else {
            prioritized.first()
        }

        val fallbackPitch = when (gender) {
            VoiceGender.FEMALE -> 1.15f
            VoiceGender.MALE -> 0.80f
            VoiceGender.DEFAULT -> 1.0f
        }

        return VoiceSelectionPlan(
            selectedVoiceId = distinctCandidate.id,
            pitch = fallbackPitch
        )
    }

    internal fun classifyGender(descriptor: VoiceDescriptor): VoiceGender {
        val combined = buildString {
            append(descriptor.id.lowercase())
            append(' ')
            descriptor.features.forEach { append(it.lowercase()).append(' ') }
        }

        if (combined.contains("gender=female") || combined.contains("#female")) {
            return VoiceGender.FEMALE
        }
        if (combined.contains("gender=male") || combined.contains("#male")) {
            return VoiceGender.MALE
        }

        val tokens = combined.split('-', '_', '#', '=', ' ', '.', ':')
            .filter { it.isNotBlank() }
            .toSet()

        if (tokens.any { it in knownFemaleTokens }) return VoiceGender.FEMALE
        if (tokens.any { it in knownMaleTokens }) return VoiceGender.MALE
        return VoiceGender.DEFAULT
    }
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
        voiceGender: VoiceGender,
        preferOffline: Boolean,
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

        applyVoiceAndPitch(
            engine = engine,
            bcp47Tag = bcp47Tag,
            voiceGender = voiceGender,
            preferOffline = preferOffline
        )

        engine.setSpeechRate(speechRate.coerceIn(0.50f, 1.50f))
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

    private fun applyVoiceAndPitch(
        engine: TextToSpeech,
        bcp47Tag: String,
        voiceGender: VoiceGender,
        preferOffline: Boolean
    ) {
        val voices: Set<Voice> = runCatching { engine.voices }.getOrNull().orEmpty()
        val descriptors = voices.map { v ->
            VoiceDescriptor(
                id = v.name,
                localeTag = v.locale?.toLanguageTag().orEmpty(),
                isNetworkRequired = v.isNetworkConnectionRequired,
                features = v.features.orEmpty()
            )
        }

        val plan = VoiceGenderSelector.selectVoice(
            availableVoices = descriptors,
            bcp47Tag = bcp47Tag,
            gender = voiceGender,
            preferOffline = preferOffline
        )

        plan.selectedVoiceId?.let { id ->
            voices.firstOrNull { it.name == id }?.let { chosen ->
                runCatching { engine.voice = chosen }
            }
        }
        engine.setPitch(plan.pitch)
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

    override fun isLanguageDataAvailable(bcp47Tag: String): Boolean {
        val engine = tts
        if (!isInitialized || engine == null) return false
        val locale = Locale.forLanguageTag(bcp47Tag)
        val availability = runCatching { engine.isLanguageAvailable(locale) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (availability >= TextToSpeech.LANG_AVAILABLE) return true
        val baseLocale = Locale.forLanguageTag(bcp47Tag.substringBefore("-"))
        val baseAvailability = runCatching { engine.isLanguageAvailable(baseLocale) }
            .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        return baseAvailability >= TextToSpeech.LANG_AVAILABLE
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

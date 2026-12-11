package com.bascevir.app

import com.bascevir.app.core.audio.SpeechRecognitionController
import com.bascevir.app.core.audio.TtsController
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.data.local.UserPreferences
import com.bascevir.app.data.local.UserPreferencesStore
import com.bascevir.app.feature.translator.data.HybridTranslationCoordinator
import com.bascevir.app.feature.translator.data.OfflineModelManager
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationResult
import com.bascevir.app.feature.translator.domain.TranslationSource
import com.bascevir.app.feature.translator.domain.VoiceGender
import com.bascevir.app.feature.translator.ui.TranslatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TranslatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeSpeechController : SpeechRecognitionController {
        var lastBcp47: String? = null
        var onPartial: ((String) -> Unit)? = null
        var onFinal: ((String) -> Unit)? = null
        var stopCalled = 0
        var cancelCalled = 0

        override fun startListening(
            bcp47Tag: String,
            preferOffline: Boolean,
            onPartialResult: (String) -> Unit,
            onRmsChanged: (Float) -> Unit,
            onFinalResult: (String) -> Unit,
            onError: (String) -> Unit
        ) {
            lastBcp47 = bcp47Tag
            onPartial = onPartialResult
            onFinal = onFinalResult
        }

        override fun stopListening() {
            stopCalled++
        }

        override fun cancel() {
            cancelCalled++
        }

        override fun destroy() = Unit
    }

    private class FakeTtsController : TtsController {
        var spokenTexts = mutableListOf<String>()
        var lastSpeechRate: Float? = null
        var lastVoiceGender: VoiceGender? = null
        var stopCount = 0
        var lastOnDone: (() -> Unit)? = null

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
            spokenTexts.add(text)
            lastSpeechRate = speechRate
            lastVoiceGender = voiceGender
            lastOnDone = onDone
            onStart()
        }

        override fun stop() {
            stopCount++
        }

        override fun shutdown() = Unit
    }

    private class InMemoryPreferencesStore : UserPreferencesStore {
        private val state = MutableStateFlow(UserPreferences())
        override val preferencesFlow: Flow<UserPreferences> = state

        override suspend fun setLeftLanguage(id: String) {
            state.value = state.value.copy(leftLanguageId = id)
        }

        override suspend fun setRightLanguage(id: String) {
            state.value = state.value.copy(rightLanguageId = id)
        }

        override suspend fun setLanguagePair(leftId: String, rightId: String) {
            state.value = state.value.copy(leftLanguageId = leftId, rightLanguageId = rightId)
        }

        override suspend fun setTranslationMode(mode: TranslationMode) {
            state.value = state.value.copy(translationMode = mode)
        }

        override suspend fun setAutoSpeak(enabled: Boolean) {
            state.value = state.value.copy(autoSpeak = enabled)
        }

        override suspend fun setSpeechRate(rate: Float) {
            state.value = state.value.copy(speechRate = rate)
        }

        override suspend fun setVoiceGender(gender: VoiceGender) {
            state.value = state.value.copy(voiceGender = gender)
        }

        override suspend fun setGeminiApiKey(apiKey: String) {
            state.value = state.value.copy(geminiApiKey = apiKey)
        }

        override suspend fun setWifiOnlyDownload(wifiOnly: Boolean) {
            state.value = state.value.copy(wifiOnlyDownload = wifiOnly)
        }
    }

    private class FakeOfflineManager : OfflineModelManager {
        override suspend fun getDownloadedModelCodes(): Set<String> = setOf("tr", "en")
        override suspend fun downloadModel(mlKitCode: String, requireWifi: Boolean) = Result.success(Unit)
        override suspend fun deleteModel(mlKitCode: String) = Result.success(Unit)
    }

    private val echoEngine = object : TranslationEngine {
        override suspend fun translate(
            text: String,
            sourceLanguage: SupportedLanguage,
            targetLanguage: SupportedLanguage
        ): Result<TranslationResult> {
            return Result.success(
                TranslationResult(
                    translatedText = "TR($text)",
                    source = TranslationSource.OFFLINE
                )
            )
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        speech: FakeSpeechController = FakeSpeechController(),
        tts: FakeTtsController = FakeTtsController()
    ): TranslatorViewModel {
        val coordinator = HybridTranslationCoordinator(
            onlineEngine = echoEngine,
            offlineEngine = echoEngine,
            isOnlineProvider = { true },
            hasOnlineApiKeyProvider = { false }
        )
        return TranslatorViewModel(
            speechController = speech,
            ttsController = tts,
            coordinator = coordinator,
            offlineModelManager = FakeOfflineManager(),
            preferencesStore = InMemoryPreferencesStore(),
            isOnlineFlow = MutableStateFlow(true),
            buildConfigApiKey = ""
        )
    }

    @Test
    fun swapLanguagesSwapsLeftAndRight() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals(SupportedLanguages.Turkish, vm.uiState.value.leftLanguage)
        assertEquals(SupportedLanguages.EnglishUS, vm.uiState.value.rightLanguage)

        vm.swapLanguages()
        advanceUntilIdle()

        assertEquals(SupportedLanguages.EnglishUS, vm.uiState.value.leftLanguage)
        assertEquals(SupportedLanguages.Turkish, vm.uiState.value.rightLanguage)
    }

    @Test
    fun micPressTransitionsToListeningAndAutoSpeaksTranslatedMessage() = runTest {
        val speech = FakeSpeechController()
        val tts = FakeTtsController()
        val vm = createViewModel(speech, tts)
        advanceUntilIdle()

        vm.onMicPressStart(SpeakerSide.LEFT)
        assertTrue(vm.uiState.value.phase is SessionPhase.Listening)
        assertEquals("tr-TR", speech.lastBcp47)

        vm.markPushToTalkActive(SpeakerSide.LEFT)
        assertEquals(
            MicTriggerMode.PUSH_TO_TALK,
            (vm.uiState.value.phase as SessionPhase.Listening).triggerMode
        )

        speech.onFinal?.invoke("Merhaba")
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.messages.size)
        assertEquals("TR(Merhaba)", vm.uiState.value.messages.first().translatedText)
        assertEquals(listOf("TR(Merhaba)"), tts.spokenTexts)
        assertTrue(vm.uiState.value.phase is SessionPhase.Speaking)

        // Barge-in: TTS konusurken sag mikrofona basinca TTS durdurulur ve dinleme baslar
        vm.onMicPressStart(SpeakerSide.RIGHT)
        assertEquals(1, tts.stopCount)
        val listeningPhase = vm.uiState.value.phase as SessionPhase.Listening
        assertEquals(SpeakerSide.RIGHT, listeningPhase.side)
        assertEquals("en-US", speech.lastBcp47)
    }

    @Test
    fun slowSpeechRateAndVoiceGenderApplyToPreviewAndPersistence() = runTest {
        val tts = FakeTtsController()
        val vm = createViewModel(tts = tts)
        advanceUntilIdle()

        vm.setSpeechRate(0.55f)
        vm.setVoiceGender(VoiceGender.MALE)
        advanceUntilIdle()

        assertEquals(0.55f, vm.uiState.value.speechRate, 0.001f)
        assertEquals(VoiceGender.MALE, vm.uiState.value.voiceGender)

        vm.previewVoice()
        assertEquals(0.55f, tts.lastSpeechRate ?: 0f, 0.001f)
        assertEquals(VoiceGender.MALE, tts.lastVoiceGender)
        assertEquals(1, tts.spokenTexts.size)
    }
}

package com.bascevir.app

import com.bascevir.app.core.audio.SpeechRecognitionController
import com.bascevir.app.core.audio.TtsController
import com.bascevir.app.core.i18n.AppUiLanguage
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.update.AppUpdateService
import com.bascevir.app.core.update.ReleaseInfo
import com.bascevir.app.core.update.UpdateCheckState
import com.bascevir.app.data.local.ConversationHistoryStore
import com.bascevir.app.data.local.PhrasebookStore
import com.bascevir.app.data.local.UserPreferences
import com.bascevir.app.data.local.UserPreferencesStore
import com.bascevir.app.feature.translator.data.HybridTranslationCoordinator
import com.bascevir.app.feature.translator.data.OfflineModelManager
import com.bascevir.app.feature.translator.domain.AppThemeMode
import com.bascevir.app.feature.translator.domain.FavoritePhrase
import com.bascevir.app.feature.translator.domain.FontScaleOption
import com.bascevir.app.feature.translator.domain.LanguagePairShortcut
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationResult
import com.bascevir.app.feature.translator.domain.TranslationSource
import com.bascevir.app.feature.translator.domain.TranslationTone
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

        override suspend fun setRecentLanguagePairs(pairs: List<LanguagePairShortcut>) {
            state.value = state.value.copy(recentPairsRaw = UserPreferences.serializePairs(pairs))
        }

        override suspend fun setTranslationMode(mode: TranslationMode) {
            state.value = state.value.copy(translationMode = mode)
        }

        override suspend fun setTranslationTone(tone: TranslationTone) {
            state.value = state.value.copy(translationTone = tone)
        }

        override suspend fun setAppUiLanguage(language: AppUiLanguage) {
            state.value = state.value.copy(appUiLanguage = language)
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

        override suspend fun setThemeMode(mode: AppThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setFontScale(scale: FontScaleOption) {
            state.value = state.value.copy(fontScale = scale)
        }

        override suspend fun setHapticEnabled(enabled: Boolean) {
            state.value = state.value.copy(hapticEnabled = enabled)
        }

        override suspend fun setKeepScreenOnEnabled(enabled: Boolean) {
            state.value = state.value.copy(keepScreenOnEnabled = enabled)
        }

        override suspend fun setSaveHistoryEnabled(enabled: Boolean) {
            state.value = state.value.copy(saveHistoryEnabled = enabled)
        }

        override suspend fun setVolumeButtonPttEnabled(enabled: Boolean) {
            state.value = state.value.copy(volumeButtonPttEnabled = enabled)
        }

        override suspend fun setOnboardingCompleted(completed: Boolean) {
            state.value = state.value.copy(hasCompletedOnboarding = completed)
        }

        override suspend fun setGeminiApiKey(apiKey: String) {
            state.value = state.value.copy(geminiApiKey = apiKey)
        }

        override suspend fun setWifiOnlyDownload(wifiOnly: Boolean) {
            state.value = state.value.copy(wifiOnlyDownload = wifiOnly)
        }

        override suspend fun resetToDefaults() {
            val savedKey = state.value.geminiApiKey
            state.value = UserPreferences(geminiApiKey = savedKey)
        }
    }

    private class InMemoryHistoryStore(
        initial: List<TranslationMessage> = emptyList()
    ) : ConversationHistoryStore {
        var stored: List<TranslationMessage> = initial
        override suspend fun loadMessages(): List<TranslationMessage> = stored
        override suspend fun saveMessages(messages: List<TranslationMessage>) {
            stored = messages
        }

        override suspend fun clearMessages() {
            stored = emptyList()
        }
    }

    private class InMemoryPhrasebookStore : PhrasebookStore {
        var stored: List<FavoritePhrase> = emptyList()
        override suspend fun loadFavorites(): List<FavoritePhrase> = stored
        override suspend fun saveFavorites(phrases: List<FavoritePhrase>) {
            stored = phrases
        }
    }

    private class FakeOfflineManager : OfflineModelManager {
        override suspend fun getDownloadedModelCodes(): Set<String> = setOf("tr", "en")
        override suspend fun downloadModel(mlKitCode: String, requireWifi: Boolean) = Result.success(Unit)
        override suspend fun deleteModel(mlKitCode: String) = Result.success(Unit)
    }

    private class FakeUpdateService(
        var latestRelease: Result<ReleaseInfo> = Result.success(
            ReleaseInfo(
                tagName = "v0.4.0",
                versionName = "0.4.0",
                title = "BasÇevir v0.4.0",
                releaseNotes = "Premium Update",
                htmlUrl = "https://github.com/eekilinc/BasCevir/releases/tag/v0.4.0",
                apkDownloadUrl = "https://example.com/app.apk",
                apkSizeBytes = 1024L
            )
        ),
        var canInstall: Boolean = true
    ) : AppUpdateService {
        var launchedApkPath: String? = null
        var openedUnknownSources = false

        override suspend fun fetchLatestRelease(): Result<ReleaseInfo> = latestRelease

        override suspend fun downloadApk(
            release: ReleaseInfo,
            onProgress: (Float) -> Unit
        ): Result<String> {
            onProgress(0.5f)
            onProgress(1f)
            return Result.success("/cache/updates/BasCevir.apk")
        }

        override fun canRequestPackageInstalls(): Boolean = canInstall

        override fun openUnknownSourcesSettings() {
            openedUnknownSources = true
        }

        override fun launchApkInstaller(apkPath: String): Boolean {
            launchedApkPath = apkPath
            return true
        }
    }

    private val echoEngine = object : TranslationEngine {
        override suspend fun translate(
            text: String,
            sourceLanguage: SupportedLanguage,
            targetLanguage: SupportedLanguage,
            recentContext: List<TranslationMessage>,
            tone: TranslationTone
        ): Result<TranslationResult> {
            return Result.success(
                TranslationResult(
                    translatedText = "TR($text)",
                    transliteration = if (targetLanguage.bcp47Tag == "zh-CN") "Nǐ hǎo" else "",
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
        tts: FakeTtsController = FakeTtsController(),
        prefs: InMemoryPreferencesStore = InMemoryPreferencesStore(),
        history: InMemoryHistoryStore = InMemoryHistoryStore(),
        phrasebook: InMemoryPhrasebookStore = InMemoryPhrasebookStore(),
        updateService: FakeUpdateService = FakeUpdateService(),
        currentVersionName: String = "0.4.0"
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
            preferencesStore = prefs,
            historyStore = history,
            phrasebookStore = phrasebook,
            updateService = updateService,
            isOnlineFlow = MutableStateFlow(true),
            buildConfigApiKey = "",
            currentVersionName = currentVersionName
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
    fun micPressTransitionsToListeningAutoSpeaksAndPersistsHistory() = runTest {
        val speech = FakeSpeechController()
        val tts = FakeTtsController()
        val history = InMemoryHistoryStore()
        val vm = createViewModel(speech = speech, tts = tts, history = history)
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
        assertEquals(1, history.stored.size)
        assertEquals("TR(Merhaba)", vm.uiState.value.messages.first().translatedText)
        assertEquals(listOf("TR(Merhaba)"), tts.spokenTexts)
        assertTrue(vm.uiState.value.phase is SessionPhase.Speaking)

        vm.onMicPressStart(SpeakerSide.RIGHT)
        assertEquals(1, tts.stopCount)
        val listeningPhase = vm.uiState.value.phase as SessionPhase.Listening
        assertEquals(SpeakerSide.RIGHT, listeningPhase.side)
        assertEquals("en-US", speech.lastBcp47)
    }

    @Test
    fun favoriteEditRetranslateToneAndUiLanguageWorkProperly() = runTest {
        val phrasebook = InMemoryPhrasebookStore()
        val vm = createViewModel(phrasebook = phrasebook)
        advanceUntilIdle()

        vm.setTranslationTone(TranslationTone.FORMAL)
        vm.setAppUiLanguage(AppUiLanguage.EN)
        vm.translateTypedText(SpeakerSide.LEFT, "Selam")
        advanceUntilIdle()

        assertEquals(TranslationTone.FORMAL, vm.uiState.value.translationTone)
        assertEquals(AppUiLanguage.EN, vm.uiState.value.appUiLanguage)

        val msg = vm.uiState.value.messages.first()
        vm.toggleFavorite(msg)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.favorites.size)
        assertEquals(1, phrasebook.stored.size)
        assertTrue(vm.uiState.value.messages.first().isFavorite)

        vm.editAndRetranslateMessage(msg.id, "Günaydın")
        advanceUntilIdle()
        assertEquals("Günaydın", vm.uiState.value.messages.first().originalText)
        assertEquals("TR(Günaydın)", vm.uiState.value.messages.first().translatedText)
    }

    @Test
    fun inAppUpdateDetectsNewReleaseDownloadsAndTriggersInstaller() = runTest {
        val updater = FakeUpdateService()
        val vm = createViewModel(updateService = updater, currentVersionName = "0.3.2")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.updateState is UpdateCheckState.Available)

        vm.downloadAndInstallUpdate()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.updateState is UpdateCheckState.ReadyToInstall)
        assertEquals("/cache/updates/BasCevir.apk", updater.launchedApkPath)
    }

    @Test
    fun selectingOppositeActiveLanguageAutoSwapsAndBackgroundCancelsListening() = runTest {
        val speech = FakeSpeechController()
        val vm = createViewModel(speech = speech)
        advanceUntilIdle()

        vm.selectLanguage(SpeakerSide.LEFT, SupportedLanguages.EnglishUS)
        advanceUntilIdle()
        assertEquals(SupportedLanguages.EnglishUS, vm.uiState.value.leftLanguage)
        assertEquals(SupportedLanguages.Turkish, vm.uiState.value.rightLanguage)

        vm.onMicPressStart(SpeakerSide.LEFT)
        assertTrue(vm.uiState.value.phase is SessionPhase.Listening)
        vm.onAppBackgrounded()
        assertEquals(SessionPhase.Idle, vm.uiState.value.phase)
        assertEquals(1, speech.cancelCalled)
    }

    @Test
    fun customPhraseVolumePttRecentPairsExportAndBackupWork() = runTest {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.setVolumeButtonPttEnabled(true)
        assertTrue(vm.uiState.value.volumeButtonPttEnabled)

        vm.applyLanguagePairShortcut(LanguagePairShortcut("tr-TR", "zh-CN"))
        advanceUntilIdle()
        assertEquals(SupportedLanguages.ChineseSimplified, vm.uiState.value.rightLanguage)

        vm.addCustomPhrase(
            category = "Restoran",
            sourceLang = SupportedLanguages.Turkish,
            targetLang = SupportedLanguages.ChineseSimplified,
            originalText = "Su alabilir miyim?",
            manualTranslation = "请给我一杯水。"
        )
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.favorites.size)
        assertEquals("Restoran", vm.uiState.value.favorites.first().category)

        val backupJson = vm.buildBackupJson()
        assertTrue(backupJson.contains("BasCevir"))
        assertTrue(backupJson.contains("Su alabilir miyim?"))

        val exportTxt = vm.exportConversationAsText()
        assertTrue(exportTxt.contains("BasÇevir"))
    }
}

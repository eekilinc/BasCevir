package com.bascevir.app.feature.translator.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bascevir.app.core.audio.SpeechRecognitionController
import com.bascevir.app.core.audio.TtsController
import com.bascevir.app.core.i18n.AppUiLanguage
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.update.AppUpdateService
import com.bascevir.app.core.update.SemVerComparator
import com.bascevir.app.core.update.UpdateCheckState
import com.bascevir.app.data.local.ConversationHistoryStore
import com.bascevir.app.data.local.PhrasebookStore
import com.bascevir.app.data.local.UserPreferencesStore
import com.bascevir.app.feature.translator.data.HybridTranslationCoordinator
import com.bascevir.app.feature.translator.data.MissingOfflineModelException
import com.bascevir.app.feature.translator.data.OfflineModelManager
import com.bascevir.app.feature.translator.domain.AppThemeMode
import com.bascevir.app.feature.translator.domain.FavoritePhrase
import com.bascevir.app.feature.translator.domain.FontScaleOption
import com.bascevir.app.feature.translator.domain.LanguagePairShortcut
import com.bascevir.app.feature.translator.domain.MicTriggerMode
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationSource
import com.bascevir.app.feature.translator.domain.TranslationTone
import com.bascevir.app.feature.translator.domain.TranslatorUiState
import com.bascevir.app.feature.translator.domain.VoiceGender
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class TranslatorViewModel(
    private val speechController: SpeechRecognitionController,
    private val ttsController: TtsController,
    private val coordinator: HybridTranslationCoordinator,
    private val offlineModelManager: OfflineModelManager,
    private val preferencesStore: UserPreferencesStore,
    private val historyStore: ConversationHistoryStore,
    private val phrasebookStore: PhrasebookStore,
    private val updateService: AppUpdateService,
    private val isOnlineFlow: StateFlow<Boolean>,
    private val buildConfigApiKey: String,
    private val currentVersionName: String,
    private val selfUpdateEnabled: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TranslatorUiState(
            isOnline = isOnlineFlow.value,
            hasEffectiveOnlineKey = buildConfigApiKey.isNotBlank()
        )
    )
    val uiState: StateFlow<TranslatorUiState> = _uiState.asStateFlow()

    init {
        observeOnlineStatus()
        observePreferences()
        loadInitialHistory()
        loadInitialFavorites()
        refreshDownloadedModels()
        speechController.warmUp()
        if (selfUpdateEnabled && isOnlineFlow.value) {
            checkForUpdates(manual = false)
        }
    }

    private fun observeOnlineStatus() {
        viewModelScope.launch {
            isOnlineFlow.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesStore.preferencesFlow.collect { prefs ->
                val left = SupportedLanguages.findById(prefs.leftLanguageId)
                    ?: SupportedLanguages.Turkish
                val right = SupportedLanguages.findById(prefs.rightLanguageId)
                    ?: SupportedLanguages.EnglishUS
                val hasKey = prefs.geminiApiKey.isNotBlank() || buildConfigApiKey.isNotBlank()
                _uiState.update {
                    it.copy(
                        leftLanguage = left,
                        rightLanguage = right,
                        translationMode = prefs.translationMode,
                        translationTone = prefs.translationTone,
                        appUiLanguage = prefs.appUiLanguage,
                        autoSpeak = prefs.autoSpeak,
                        speechRate = prefs.speechRate,
                        voiceGender = prefs.voiceGender,
                        themeMode = prefs.themeMode,
                        fontScale = prefs.fontScale,
                        hapticEnabled = prefs.hapticEnabled,
                        keepScreenOnEnabled = prefs.keepScreenOnEnabled,
                        saveHistoryEnabled = prefs.saveHistoryEnabled,
                        volumeButtonPttEnabled = prefs.volumeButtonPttEnabled,
                        hasCompletedOnboarding = prefs.hasCompletedOnboarding,
                        recentLanguagePairs = prefs.recentLanguagePairs,
                        geminiApiKey = prefs.geminiApiKey,
                        hasEffectiveOnlineKey = hasKey,
                        wifiOnlyDownload = prefs.wifiOnlyDownload
                    )
                }
                refreshTtsAvailability()
            }
        }
    }

    fun refreshTtsAvailability() {
        val state = _uiState.value
        val map = mutableMapOf<String, Boolean>()
        listOf(state.leftLanguage, state.rightLanguage).forEach { lang ->
            map[lang.id] = ttsController.isLanguageDataAvailable(lang.bcp47Tag)
        }
        _uiState.update { it.copy(ttsLanguageAvailability = map) }
    }

    private fun loadInitialHistory() {
        viewModelScope.launch {
            val saved = historyStore.loadMessages()
            if (saved.isNotEmpty() && _uiState.value.messages.isEmpty()) {
                _uiState.update { it.copy(messages = saved) }
            }
        }
    }

    private fun loadInitialFavorites() {
        viewModelScope.launch {
            val saved = phrasebookStore.loadFavorites()
            _uiState.update { it.copy(favorites = saved) }
        }
    }

    private fun persistMessagesIfEnabled(messages: List<TranslationMessage>) {
        viewModelScope.launch {
            if (_uiState.value.saveHistoryEnabled) {
                historyStore.saveMessages(messages)
            }
        }
    }

    fun refreshDownloadedModels() {
        viewModelScope.launch {
            val downloaded = offlineModelManager.getDownloadedModelCodes()
            _uiState.update { it.copy(downloadedMlKitCodes = downloaded) }
        }
    }

    fun selectLanguage(side: SpeakerSide, language: SupportedLanguage) {
        val current = _uiState.value
        if (side == SpeakerSide.LEFT && language.id == current.rightLanguage.id) {
            swapLanguages()
            return
        }
        if (side == SpeakerSide.RIGHT && language.id == current.leftLanguage.id) {
            swapLanguages()
            return
        }
        val newLeft = if (side == SpeakerSide.LEFT) language else current.leftLanguage
        val newRight = if (side == SpeakerSide.RIGHT) language else current.rightLanguage
        viewModelScope.launch {
            _uiState.update { it.copy(leftLanguage = newLeft, rightLanguage = newRight) }
            preferencesStore.setLanguagePair(newLeft.id, newRight.id)
            recordRecentLanguagePair(newLeft.id, newRight.id)
            refreshTtsAvailability()
        }
    }

    fun applyLanguagePairShortcut(shortcut: LanguagePairShortcut) {
        val left = SupportedLanguages.findById(shortcut.leftLanguageId) ?: return
        val right = SupportedLanguages.findById(shortcut.rightLanguageId) ?: return
        if (left.id == right.id) return
        _uiState.update { it.copy(leftLanguage = left, rightLanguage = right) }
        viewModelScope.launch {
            preferencesStore.setLanguagePair(left.id, right.id)
            recordRecentLanguagePair(left.id, right.id)
            refreshTtsAvailability()
        }
    }

    private suspend fun recordRecentLanguagePair(leftId: String, rightId: String) {
        val newPair = LanguagePairShortcut(leftId, rightId)
        val current = _uiState.value.recentLanguagePairs
        val updated = (listOf(newPair) + current.filterNot {
            (it.leftLanguageId == leftId && it.rightLanguageId == rightId) ||
                (it.leftLanguageId == rightId && it.rightLanguageId == leftId)
        }).take(4)
        _uiState.update { it.copy(recentLanguagePairs = updated) }
        preferencesStore.setRecentLanguagePairs(updated)
    }

    fun swapLanguages() {
        val current = _uiState.value
        val newLeft = current.rightLanguage
        val newRight = current.leftLanguage
        _uiState.update {
            it.copy(leftLanguage = newLeft, rightLanguage = newRight)
        }
        viewModelScope.launch {
            preferencesStore.setLanguagePair(newLeft.id, newRight.id)
            refreshTtsAvailability()
        }
    }

    fun setTranslationMode(mode: TranslationMode) {
        _uiState.update { it.copy(translationMode = mode) }
        viewModelScope.launch { preferencesStore.setTranslationMode(mode) }
    }

    fun setTranslationTone(tone: TranslationTone) {
        _uiState.update { it.copy(translationTone = tone) }
        viewModelScope.launch { preferencesStore.setTranslationTone(tone) }
    }

    fun setAppUiLanguage(language: AppUiLanguage) {
        _uiState.update { it.copy(appUiLanguage = language) }
        viewModelScope.launch { preferencesStore.setAppUiLanguage(language) }
    }

    fun setAutoSpeak(enabled: Boolean) {
        _uiState.update { it.copy(autoSpeak = enabled) }
        viewModelScope.launch { preferencesStore.setAutoSpeak(enabled) }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.50f, 1.50f)
        _uiState.update { it.copy(speechRate = clamped) }
        viewModelScope.launch { preferencesStore.setSpeechRate(clamped) }
    }

    fun setVoiceGender(gender: VoiceGender) {
        _uiState.update { it.copy(voiceGender = gender) }
        viewModelScope.launch { preferencesStore.setVoiceGender(gender) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        viewModelScope.launch { preferencesStore.setThemeMode(mode) }
    }

    fun setFontScale(scale: FontScaleOption) {
        _uiState.update { it.copy(fontScale = scale) }
        viewModelScope.launch { preferencesStore.setFontScale(scale) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        _uiState.update { it.copy(hapticEnabled = enabled) }
        viewModelScope.launch { preferencesStore.setHapticEnabled(enabled) }
    }

    fun setKeepScreenOnEnabled(enabled: Boolean) {
        _uiState.update { it.copy(keepScreenOnEnabled = enabled) }
        viewModelScope.launch { preferencesStore.setKeepScreenOnEnabled(enabled) }
    }

    fun setSaveHistoryEnabled(enabled: Boolean) {
        _uiState.update { it.copy(saveHistoryEnabled = enabled) }
        viewModelScope.launch {
            preferencesStore.setSaveHistoryEnabled(enabled)
            if (enabled) {
                historyStore.saveMessages(_uiState.value.messages)
            } else {
                historyStore.clearMessages()
            }
        }
    }

    fun setVolumeButtonPttEnabled(enabled: Boolean) {
        _uiState.update { it.copy(volumeButtonPttEnabled = enabled) }
        viewModelScope.launch { preferencesStore.setVolumeButtonPttEnabled(enabled) }
    }

    fun completeOnboarding() {
        _uiState.update { it.copy(hasCompletedOnboarding = true) }
        viewModelScope.launch { preferencesStore.setOnboardingCompleted(true) }
    }

    fun showOnboardingAgain() {
        _uiState.update { it.copy(hasCompletedOnboarding = false) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun exportConversationAsText(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return buildString {
            appendLine("=== BasÇevir Sohbet Dökümü ===")
            _uiState.value.messages.forEach { msg ->
                val time = if (msg.timestampMillis > 0L) formatter.format(Date(msg.timestampMillis)) else ""
                appendLine("[$time] ${msg.sourceLanguage.displayName} → ${msg.targetLanguage.displayName}")
                appendLine("  ${msg.originalText}")
                appendLine("  → ${msg.translatedText}")
                if (msg.transliteration.isNotBlank()) {
                    appendLine("  (${msg.transliteration})")
                }
                appendLine()
            }
        }.trim()
    }

    fun addCustomPhrase(
        category: String,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        originalText: String,
        manualTranslation: String
    ) {
        val cleanedOrig = originalText.trim()
        if (cleanedOrig.isBlank()) return
        val cleanedManual = manualTranslation.trim()

        viewModelScope.launch {
            val (translated, translit) = if (cleanedManual.isNotBlank()) {
                cleanedManual to com.bascevir.app.core.model.TransliterationHelper
                    .transliterateOffline(cleanedManual, targetLang.bcp47Tag)
            } else {
                val res = coordinator.translate(
                    text = cleanedOrig,
                    sourceLanguage = sourceLang,
                    targetLanguage = targetLang,
                    mode = _uiState.value.translationMode,
                    tone = _uiState.value.translationTone
                )
                val data = res.getOrNull() ?: run {
                    _uiState.update {
                        it.copy(
                            phase = SessionPhase.Error(
                                res.exceptionOrNull()?.message ?: "İfade çevrilemedi."
                            )
                        )
                    }
                    return@launch
                }
                data.translatedText to data.transliteration
            }

            val newPhrase = FavoritePhrase(
                id = "fav_${UUID.randomUUID()}",
                category = category.ifBlank { "Genel" },
                sourceLanguageId = sourceLang.id,
                targetLanguageId = targetLang.id,
                originalText = cleanedOrig,
                translatedText = translated,
                transliteration = translit,
                isBuiltIn = false
            )
            val updated = listOf(newPhrase) + _uiState.value.favorites
            _uiState.update { it.copy(favorites = updated) }
            phrasebookStore.saveFavorites(updated)
        }
    }

    private fun escapeJson(value: String): String = buildString(value.length + 4) {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    fun buildBackupJson(): String {
        val state = _uiState.value
        val favItems = state.favorites.filterNot { it.isBuiltIn }.joinToString(",\n") { fav ->
            """    {
      "id": "${escapeJson(fav.id)}",
      "category": "${escapeJson(fav.category)}",
      "sourceLanguageId": "${escapeJson(fav.sourceLanguageId)}",
      "targetLanguageId": "${escapeJson(fav.targetLanguageId)}",
      "originalText": "${escapeJson(fav.originalText)}",
      "translatedText": "${escapeJson(fav.translatedText)}",
      "transliteration": "${escapeJson(fav.transliteration)}"
    }"""
        }
        val msgItems = state.messages.takeLast(200).joinToString(",\n") { msg ->
            """    {
      "id": "${escapeJson(msg.id)}",
      "side": "${msg.side.name}",
      "sourceLangId": "${escapeJson(msg.sourceLanguage.id)}",
      "targetLangId": "${escapeJson(msg.targetLanguage.id)}",
      "originalText": "${escapeJson(msg.originalText)}",
      "translatedText": "${escapeJson(msg.translatedText)}",
      "transliteration": "${escapeJson(msg.transliteration)}",
      "translationSource": "${msg.translationSource.name}",
      "timestampMillis": ${msg.timestampMillis},
      "isFavorite": ${msg.isFavorite}
    }"""
        }
        return """{
  "app": "BasCevir",
  "version": 1,
  "exportedAt": ${System.currentTimeMillis()},
  "settings": {
    "leftLanguageId": "${escapeJson(state.leftLanguage.id)}",
    "rightLanguageId": "${escapeJson(state.rightLanguage.id)}",
    "translationMode": "${state.translationMode.name}",
    "translationTone": "${state.translationTone.name}",
    "appUiLanguage": "${state.appUiLanguage.name}",
    "autoSpeak": ${state.autoSpeak},
    "speechRate": ${state.speechRate},
    "voiceGender": "${state.voiceGender.name}",
    "themeMode": "${state.themeMode.name}",
    "fontScale": "${state.fontScale.name}",
    "hapticEnabled": ${state.hapticEnabled},
    "keepScreenOnEnabled": ${state.keepScreenOnEnabled},
    "saveHistoryEnabled": ${state.saveHistoryEnabled},
    "volumeButtonPttEnabled": ${state.volumeButtonPttEnabled}
  },
  "favorites": [
$favItems
  ],
  "messages": [
$msgItems
  ]
}"""
    }

    suspend fun restoreFromBackupJson(jsonString: String): Result<Unit> = runCatching {
        val root = JSONObject(jsonString)
        if (root.optString("app") != "BasCevir") {
            throw IllegalArgumentException("Geçersiz BasÇevir yedek dosyası.")
        }

        root.optJSONObject("settings")?.let { s ->
            val leftId = s.optString("leftLanguageId", SupportedLanguages.Turkish.id)
            val rightId = s.optString("rightLanguageId", SupportedLanguages.EnglishUS.id)
            preferencesStore.setLanguagePair(leftId, rightId)
            runCatching { TranslationMode.valueOf(s.optString("translationMode")) }
                .getOrNull()?.let { preferencesStore.setTranslationMode(it) }
            runCatching { TranslationTone.valueOf(s.optString("translationTone")) }
                .getOrNull()?.let { preferencesStore.setTranslationTone(it) }
            runCatching { AppUiLanguage.valueOf(s.optString("appUiLanguage")) }
                .getOrNull()?.let { preferencesStore.setAppUiLanguage(it) }
            preferencesStore.setAutoSpeak(s.optBoolean("autoSpeak", true))
            preferencesStore.setSpeechRate(s.optDouble("speechRate", 1.0).toFloat())
            runCatching { VoiceGender.valueOf(s.optString("voiceGender")) }
                .getOrNull()?.let { preferencesStore.setVoiceGender(it) }
            runCatching { AppThemeMode.valueOf(s.optString("themeMode")) }
                .getOrNull()?.let { preferencesStore.setThemeMode(it) }
            runCatching { FontScaleOption.valueOf(s.optString("fontScale")) }
                .getOrNull()?.let { preferencesStore.setFontScale(it) }
            preferencesStore.setHapticEnabled(s.optBoolean("hapticEnabled", true))
            preferencesStore.setKeepScreenOnEnabled(s.optBoolean("keepScreenOnEnabled", true))
            preferencesStore.setSaveHistoryEnabled(s.optBoolean("saveHistoryEnabled", true))
            preferencesStore.setVolumeButtonPttEnabled(s.optBoolean("volumeButtonPttEnabled", false))
        }

        root.optJSONArray("favorites")?.let { arr ->
            val restoredFavs = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        FavoritePhrase(
                            id = o.optString("id", "fav_${UUID.randomUUID()}"),
                            category = o.optString("category", "Favori"),
                            sourceLanguageId = o.optString("sourceLanguageId", "tr-TR"),
                            targetLanguageId = o.optString("targetLanguageId", "en-US"),
                            originalText = o.optString("originalText"),
                            translatedText = o.optString("translatedText"),
                            transliteration = o.optString("transliteration", ""),
                            isBuiltIn = false
                        )
                    )
                }
            }
            _uiState.update { it.copy(favorites = restoredFavs) }
            phrasebookStore.saveFavorites(restoredFavs)
        }

        root.optJSONArray("messages")?.let { arr ->
            val restoredMessages = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        TranslationMessage(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            side = runCatching { SpeakerSide.valueOf(o.optString("side")) }
                                .getOrDefault(SpeakerSide.LEFT),
                            sourceLanguage = SupportedLanguages.findById(o.optString("sourceLangId"))
                                ?: SupportedLanguages.Turkish,
                            targetLanguage = SupportedLanguages.findById(o.optString("targetLangId"))
                                ?: SupportedLanguages.EnglishUS,
                            originalText = o.optString("originalText"),
                            translatedText = o.optString("translatedText"),
                            transliteration = o.optString("transliteration", ""),
                            translationSource = runCatching {
                                TranslationSource.valueOf(o.optString("translationSource"))
                            }.getOrDefault(TranslationSource.OFFLINE),
                            timestampMillis = o.optLong("timestampMillis", 0L),
                            isFavorite = o.optBoolean("isFavorite", false)
                        )
                    )
                }
            }
            _uiState.update { it.copy(messages = restoredMessages) }
            historyStore.saveMessages(restoredMessages)
        }
    }

    fun resetSettingsToDefaults() {
        viewModelScope.launch {
            preferencesStore.resetToDefaults()
        }
    }

    fun previewVoice() {
        val state = _uiState.value
        val previewLang = state.rightLanguage
        val sampleText = when (previewLang.bcp47Tag.substringBefore("-").lowercase()) {
            "tr" -> "Merhaba, seslendirme hızı ve ses tonu bu şekilde duyuluyor."
            "en" -> "Hello, this is how the voice speed and tone sound."
            "de" -> "Hallo, so klingen die Sprechgeschwindigkeit und die Stimme."
            "fr" -> "Bonjour, voici le rendu de la vitesse et de la voix."
            "es" -> "Hola, así suenan la velocidad y el tono de voz."
            "zh" -> "你好，这是当前的语速和声音效果。"
            "ar" -> "مرحبا، هكذا يبدو الصوت وسرعة القراءة."
            "ru" -> "Привет, вот так звучит голос и скорость речи."
            "ja" -> "こんにちは、現在の音声と読み上げ速度のテストです。"
            "ko" -> "안녕하세요, 현재 음성과 읽기 속도 테스트입니다."
            "it" -> "Ciao, ecco come suonano la voce e la velocità di lettura."
            else -> "Hello, this is a voice speed and gender preview."
        }

        val preferOffline = state.translationMode == TranslationMode.OFFLINE_ONLY || !state.isOnline
        ttsController.stop()
        ttsController.speak(
            text = sampleText,
            bcp47Tag = previewLang.bcp47Tag,
            utteranceId = "preview_${System.currentTimeMillis()}",
            speechRate = state.speechRate,
            voiceGender = state.voiceGender,
            preferOffline = preferOffline,
            onStart = {},
            onDone = {},
            onError = { errorMsg ->
                _uiState.update { it.copy(phase = SessionPhase.Error(errorMsg)) }
            }
        )
    }

    fun setGeminiApiKey(apiKey: String) {
        val trimmed = apiKey.trim()
        _uiState.update {
            it.copy(
                geminiApiKey = trimmed,
                hasEffectiveOnlineKey = trimmed.isNotBlank() || buildConfigApiKey.isNotBlank()
            )
        }
        viewModelScope.launch { preferencesStore.setGeminiApiKey(trimmed) }
    }

    fun setWifiOnlyDownload(wifiOnly: Boolean) {
        _uiState.update { it.copy(wifiOnlyDownload = wifiOnly) }
        viewModelScope.launch { preferencesStore.setWifiOnlyDownload(wifiOnly) }
    }

    fun toggleFaceToFaceMode() {
        _uiState.update { it.copy(faceToFaceMode = !it.faceToFaceMode) }
    }

    fun toggleHandsFreeMode() {
        val enabling = !_uiState.value.handsFreeMode
        _uiState.update { it.copy(handsFreeMode = enabling) }
        if (!enabling && _uiState.value.phase is SessionPhase.Listening) {
            cancelListening()
        }
    }

    fun clearMessages() {
        ttsController.stop()
        _uiState.update {
            it.copy(
                messages = emptyList(),
                phase = if (it.phase is SessionPhase.Speaking) SessionPhase.Idle else it.phase
            )
        }
        viewModelScope.launch { historyStore.clearMessages() }
    }

    fun deleteMessage(messageId: String) {
        val currentPhase = _uiState.value.phase
        if (currentPhase is SessionPhase.Speaking && currentPhase.messageId == messageId) {
            ttsController.stop()
        }
        val updatedMessages = _uiState.value.messages.filterNot { it.id == messageId }
        _uiState.update { state ->
            state.copy(
                messages = updatedMessages,
                phase = if (state.phase is SessionPhase.Speaking && state.phase.messageId == messageId) {
                    SessionPhase.Idle
                } else {
                    state.phase
                }
            )
        }
        persistMessagesIfEnabled(updatedMessages)
    }

    fun toggleFavorite(message: TranslationMessage) {
        val nowFavorite = !message.isFavorite
        val updatedMessages = _uiState.value.messages.map { msg ->
            if (msg.id == message.id) msg.copy(isFavorite = nowFavorite) else msg
        }

        val currentFavorites = _uiState.value.favorites
        val updatedFavorites = if (nowFavorite) {
            val alreadyExists = currentFavorites.any {
                it.originalText.equals(message.originalText, ignoreCase = true) &&
                    it.targetLanguageId == message.targetLanguage.id
            }
            if (alreadyExists) {
                currentFavorites
            } else {
                listOf(
                    FavoritePhrase(
                        id = "fav_${UUID.randomUUID()}",
                        category = if (_uiState.value.appUiLanguage == AppUiLanguage.TR) "Favori" else "Favorite",
                        sourceLanguageId = message.sourceLanguage.id,
                        targetLanguageId = message.targetLanguage.id,
                        originalText = message.originalText,
                        translatedText = message.translatedText,
                        transliteration = message.transliteration,
                        isBuiltIn = false
                    )
                ) + currentFavorites
            }
        } else {
            currentFavorites.filterNot {
                it.originalText.equals(message.originalText, ignoreCase = true) &&
                    it.targetLanguageId == message.targetLanguage.id
            }
        }

        _uiState.update {
            it.copy(
                messages = updatedMessages,
                favorites = updatedFavorites
            )
        }
        persistMessagesIfEnabled(updatedMessages)
        viewModelScope.launch { phrasebookStore.saveFavorites(updatedFavorites) }
    }

    fun deleteFavorite(favoriteId: String) {
        val updatedFavorites = _uiState.value.favorites.filterNot { it.id == favoriteId }
        _uiState.update { it.copy(favorites = updatedFavorites) }
        viewModelScope.launch { phrasebookStore.saveFavorites(updatedFavorites) }
    }

    fun speakFavorite(phrase: FavoritePhrase) {
        val targetLang = SupportedLanguages.findById(phrase.targetLanguageId)
            ?: _uiState.value.rightLanguage
        val state = _uiState.value
        val preferOffline = state.translationMode == TranslationMode.OFFLINE_ONLY || !state.isOnline

        ttsController.stop()
        _uiState.update { it.copy(phase = SessionPhase.Speaking(phrase.id)) }
        ttsController.speak(
            text = phrase.translatedText,
            bcp47Tag = targetLang.bcp47Tag,
            utteranceId = phrase.id,
            speechRate = state.speechRate,
            voiceGender = state.voiceGender,
            preferOffline = preferOffline,
            onStart = {
                _uiState.update { it.copy(phase = SessionPhase.Speaking(phrase.id)) }
            },
            onDone = {
                _uiState.update { current ->
                    if (current.phase is SessionPhase.Speaking && current.phase.messageId == phrase.id) {
                        current.copy(phase = SessionPhase.Idle)
                    } else {
                        current
                    }
                }
            },
            onError = { errorMsg ->
                _uiState.update { it.copy(phase = SessionPhase.Error(errorMsg)) }
            }
        )
    }

    fun addPhraseToConversation(phrase: FavoritePhrase, speakAfter: Boolean = true) {
        val sourceLang = SupportedLanguages.findById(phrase.sourceLanguageId)
            ?: _uiState.value.leftLanguage
        val targetLang = SupportedLanguages.findById(phrase.targetLanguageId)
            ?: _uiState.value.rightLanguage

        val message = TranslationMessage(
            id = UUID.randomUUID().toString(),
            side = SpeakerSide.LEFT,
            sourceLanguage = sourceLang,
            targetLanguage = targetLang,
            originalText = phrase.originalText,
            translatedText = phrase.translatedText,
            transliteration = phrase.transliteration,
            translationSource = TranslationSource.OFFLINE,
            timestampMillis = System.currentTimeMillis(),
            isFavorite = !phrase.isBuiltIn
        )
        val updatedList = _uiState.value.messages + message
        _uiState.update { it.copy(messages = updatedList, phase = SessionPhase.Idle) }
        persistMessagesIfEnabled(updatedList)
        if (speakAfter) {
            speakMessage(message, allowHandsFreeContinue = false)
        }
    }

    fun editAndRetranslateMessage(messageId: String, newOriginalText: String) {
        val cleaned = newOriginalText.trim()
        if (cleaned.isBlank()) return
        val existing = _uiState.value.messages.firstOrNull { it.id == messageId } ?: return

        ttsController.stop()
        speechController.cancel()

        _uiState.update {
            it.copy(phase = SessionPhase.Translating(side = existing.side, sourceText = cleaned))
        }

        viewModelScope.launch {
            val result = coordinator.translate(
                text = cleaned,
                sourceLanguage = existing.sourceLanguage,
                targetLanguage = existing.targetLanguage,
                mode = _uiState.value.translationMode,
                recentContext = _uiState.value.messages.filterNot { it.id == messageId }.takeLast(2),
                tone = _uiState.value.translationTone
            )

            result.fold(
                onSuccess = { translation ->
                    val updatedMsg = existing.copy(
                        originalText = cleaned,
                        translatedText = translation.translatedText,
                        transliteration = translation.transliteration,
                        translationSource = translation.source,
                        timestampMillis = System.currentTimeMillis()
                    )
                    val updatedList = _uiState.value.messages.map {
                        if (it.id == messageId) updatedMsg else it
                    }
                    _uiState.update { it.copy(messages = updatedList, phase = SessionPhase.Idle) }
                    persistMessagesIfEnabled(updatedList)
                    if (_uiState.value.autoSpeak) {
                        speakMessage(updatedMsg, allowHandsFreeContinue = false)
                    }
                },
                onFailure = { err ->
                    val missingCodes = (err as? MissingOfflineModelException)
                        ?.missingMlKitCodes
                        .orEmpty()
                    _uiState.update {
                        it.copy(
                            phase = SessionPhase.Error(
                                message = err.message ?: "Yeniden çeviri sırasında bir hata oluştu.",
                                missingModelCodes = missingCodes
                            )
                        )
                    }
                }
            )
        }
    }

    fun dismissError() {
        if (_uiState.value.phase is SessionPhase.Error) {
            _uiState.update { it.copy(phase = SessionPhase.Idle) }
        }
    }

    fun onMicPressStart(side: SpeakerSide) {
        val state = _uiState.value

        if (state.phase is SessionPhase.Speaking) {
            ttsController.stop()
        }

        if (state.phase is SessionPhase.Listening) {
            speechController.cancel()
        }

        val sourceLang = if (side == SpeakerSide.LEFT) state.leftLanguage else state.rightLanguage
        val preferOffline = state.translationMode == TranslationMode.OFFLINE_ONLY || !state.isOnline

        _uiState.update {
            it.copy(
                phase = SessionPhase.Listening(
                    side = side,
                    partialText = "",
                    rmsDb = 0f,
                    triggerMode = MicTriggerMode.TOGGLE
                )
            )
        }

        speechController.startListening(
            bcp47Tag = sourceLang.bcp47Tag,
            preferOffline = preferOffline,
            onPartialResult = { partial ->
                _uiState.update { current ->
                    val listening = current.phase as? SessionPhase.Listening
                    if (listening != null && listening.side == side) {
                        current.copy(phase = listening.copy(partialText = partial))
                    } else {
                        current
                    }
                }
            },
            onRmsChanged = { rms ->
                _uiState.update { current ->
                    val listening = current.phase as? SessionPhase.Listening
                    if (listening != null && listening.side == side) {
                        current.copy(phase = listening.copy(rmsDb = rms))
                    } else {
                        current
                    }
                }
            },
            onFinalResult = { finalText ->
                translateSpokenText(side = side, spokenText = finalText, fromVoice = true)
            },
            onError = { errorMsg ->
                _uiState.update { current ->
                    if (current.phase is SessionPhase.Listening) {
                        current.copy(phase = SessionPhase.Error(errorMsg))
                    } else {
                        current
                    }
                }
            }
        )
    }

    fun markPushToTalkActive(side: SpeakerSide) {
        _uiState.update { current ->
            val listening = current.phase as? SessionPhase.Listening
            if (listening != null && listening.side == side) {
                current.copy(phase = listening.copy(triggerMode = MicTriggerMode.PUSH_TO_TALK))
            } else {
                current
            }
        }
    }

    fun stopListeningAndTranslate(side: SpeakerSide) {
        val listening = _uiState.value.phase as? SessionPhase.Listening ?: return
        if (listening.side != side) return
        speechController.stopListening()
    }

    fun cancelListening() {
        speechController.cancel()
        if (_uiState.value.phase is SessionPhase.Listening) {
            _uiState.update { it.copy(phase = SessionPhase.Idle) }
        }
    }

    fun onAppBackgrounded() {
        if (_uiState.value.phase is SessionPhase.Listening) {
            cancelListening()
        }
    }

    fun translateTypedText(side: SpeakerSide, text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        ttsController.stop()
        speechController.cancel()
        translateSpokenText(side = side, spokenText = cleaned, fromVoice = false)
    }

    private fun translateSpokenText(side: SpeakerSide, spokenText: String, fromVoice: Boolean) {
        val state = _uiState.value
        val sourceLang = if (side == SpeakerSide.LEFT) state.leftLanguage else state.rightLanguage
        val targetLang = if (side == SpeakerSide.LEFT) state.rightLanguage else state.leftLanguage

        _uiState.update {
            it.copy(phase = SessionPhase.Translating(side = side, sourceText = spokenText))
        }

        viewModelScope.launch {
            val result = coordinator.translate(
                text = spokenText,
                sourceLanguage = sourceLang,
                targetLanguage = targetLang,
                mode = _uiState.value.translationMode,
                recentContext = _uiState.value.messages.takeLast(2),
                tone = _uiState.value.translationTone
            )

            result.fold(
                onSuccess = { translation ->
                    val message = TranslationMessage(
                        id = UUID.randomUUID().toString(),
                        side = side,
                        sourceLanguage = sourceLang,
                        targetLanguage = targetLang,
                        originalText = spokenText,
                        translatedText = translation.translatedText,
                        transliteration = translation.transliteration,
                        translationSource = translation.source,
                        timestampMillis = System.currentTimeMillis()
                    )
                    val updatedList = _uiState.value.messages + message
                    _uiState.update { current ->
                        current.copy(
                            messages = updatedList,
                            phase = SessionPhase.Idle
                        )
                    }
                    persistMessagesIfEnabled(updatedList)
                    if (_uiState.value.autoSpeak) {
                        speakMessage(
                            message = message,
                            allowHandsFreeContinue = fromVoice && _uiState.value.handsFreeMode
                        )
                    } else if (fromVoice && _uiState.value.handsFreeMode) {
                        scheduleOppositeSideListening(side)
                    }
                },
                onFailure = { err ->
                    val missingCodes = (err as? MissingOfflineModelException)
                        ?.missingMlKitCodes
                        .orEmpty()
                    _uiState.update { current ->
                        current.copy(
                            phase = SessionPhase.Error(
                                message = err.message ?: "Çeviri sırasında bir hata oluştu.",
                                missingModelCodes = missingCodes
                            )
                        )
                    }
                }
            )
        }
    }

    private fun scheduleOppositeSideListening(previousSide: SpeakerSide) {
        val nextSide = if (previousSide == SpeakerSide.LEFT) SpeakerSide.RIGHT else SpeakerSide.LEFT
        viewModelScope.launch {
            delay(350L)
            if (_uiState.value.handsFreeMode && _uiState.value.phase is SessionPhase.Idle) {
                onMicPressStart(nextSide)
            }
        }
    }

    fun speakMessage(
        message: TranslationMessage,
        allowHandsFreeContinue: Boolean = false
    ) {
        val currentPhase = _uiState.value.phase
        if (currentPhase is SessionPhase.Speaking && currentPhase.messageId == message.id) {
            ttsController.stop()
            _uiState.update { it.copy(phase = SessionPhase.Idle) }
            return
        }

        if (currentPhase is SessionPhase.Listening) {
            speechController.cancel()
        }

        val state = _uiState.value
        val preferOffline = state.translationMode == TranslationMode.OFFLINE_ONLY || !state.isOnline

        _uiState.update { it.copy(phase = SessionPhase.Speaking(message.id)) }
        ttsController.speak(
            text = message.translatedText,
            bcp47Tag = message.targetLanguage.bcp47Tag,
            utteranceId = message.id,
            speechRate = state.speechRate,
            voiceGender = state.voiceGender,
            preferOffline = preferOffline,
            onStart = {
                _uiState.update { it.copy(phase = SessionPhase.Speaking(message.id)) }
            },
            onDone = {
                _uiState.update { current ->
                    if (current.phase is SessionPhase.Speaking && current.phase.messageId == message.id) {
                        current.copy(phase = SessionPhase.Idle)
                    } else {
                        current
                    }
                }
                if (allowHandsFreeContinue && _uiState.value.handsFreeMode) {
                    scheduleOppositeSideListening(message.side)
                }
            },
            onError = { errorMsg ->
                _uiState.update { current ->
                    current.copy(phase = SessionPhase.Error(errorMsg))
                }
            }
        )
    }

    fun downloadOfflineModels(mlKitCodes: List<String>) {
        val requireWifi = _uiState.value.wifiOnlyDownload
        mlKitCodes.distinct().forEach { code ->
            if (code in _uiState.value.downloadingMlKitCodes) return@forEach
            viewModelScope.launch {
                _uiState.update {
                    it.copy(downloadingMlKitCodes = it.downloadingMlKitCodes + code)
                }
                val result = offlineModelManager.downloadModel(code, requireWifi = requireWifi)
                val updatedDownloaded = offlineModelManager.getDownloadedModelCodes()
                _uiState.update { current ->
                    val nextPhase = if (result.isFailure) {
                        SessionPhase.Error(
                            result.exceptionOrNull()?.message
                                ?: "Dil paketi indirilemedi (Wi-Fi bağlantınızı kontrol edin)."
                        )
                    } else if (current.phase is SessionPhase.Error &&
                        current.phase.missingModelCodes.all { it in updatedDownloaded }
                    ) {
                        SessionPhase.Idle
                    } else {
                        current.phase
                    }
                    current.copy(
                        downloadedMlKitCodes = updatedDownloaded,
                        downloadingMlKitCodes = current.downloadingMlKitCodes - code,
                        phase = nextPhase
                    )
                }
            }
        }
    }

    fun deleteOfflineModel(mlKitCode: String) {
        viewModelScope.launch {
            offlineModelManager.deleteModel(mlKitCode)
            refreshDownloadedModels()
        }
    }

    fun checkForUpdates(manual: Boolean = true) {
        if (!selfUpdateEnabled) return
        if (_uiState.value.updateState is UpdateCheckState.Checking ||
            _uiState.value.updateState is UpdateCheckState.Downloading
        ) {
            return
        }
        if (!_uiState.value.isOnline) {
            if (manual) {
                _uiState.update {
                    it.copy(updateState = UpdateCheckState.Error("Güncelleme kontrolü için internet bağlantısı gerekli."))
                }
            }
            return
        }

        if (manual) {
            _uiState.update { it.copy(updateState = UpdateCheckState.Checking) }
        }

        viewModelScope.launch {
            val result = updateService.fetchLatestRelease()
            result.fold(
                onSuccess = { release ->
                    val isNewer = SemVerComparator.isNewerVersion(
                        candidate = release.versionName,
                        current = currentVersionName
                    )
                    _uiState.update { current ->
                        current.copy(
                            updateState = if (isNewer) {
                                UpdateCheckState.Available(release)
                            } else if (manual) {
                                UpdateCheckState.UpToDate(currentVersionName)
                            } else {
                                UpdateCheckState.Idle
                            },
                            updateBannerDismissed = if (isNewer) false else current.updateBannerDismissed
                        )
                    }
                },
                onFailure = { err ->
                    if (manual) {
                        _uiState.update {
                            it.copy(
                                updateState = UpdateCheckState.Error(
                                    err.message ?: "Güncelleme kontrol edilemedi."
                                )
                            )
                        }
                    }
                }
            )
        }
    }

    fun downloadAndInstallUpdate() {
        val currentState = _uiState.value.updateState
        val release = when (currentState) {
            is UpdateCheckState.Available -> currentState.release
            is UpdateCheckState.ReadyToInstall -> {
                triggerInstall(currentState.apkPath)
                return
            }

            else -> return
        }

        _uiState.update {
            it.copy(updateState = UpdateCheckState.Downloading(release, progress = 0f))
        }

        viewModelScope.launch {
            val downloadResult = updateService.downloadApk(release) { progress ->
                _uiState.update { state ->
                    if (state.updateState is UpdateCheckState.Downloading) {
                        state.copy(updateState = UpdateCheckState.Downloading(release, progress))
                    } else {
                        state
                    }
                }
            }

            downloadResult.fold(
                onSuccess = { apkPath ->
                    _uiState.update {
                        it.copy(updateState = UpdateCheckState.ReadyToInstall(release, apkPath))
                    }
                    triggerInstall(apkPath)
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            updateState = UpdateCheckState.Error(
                                err.message ?: "APK indirilemedi."
                            )
                        )
                    }
                }
            )
        }
    }

    fun triggerInstall(apkPath: String) {
        if (!updateService.canRequestPackageInstalls()) {
            updateService.openUnknownSourcesSettings()
            return
        }
        val launched = updateService.launchApkInstaller(apkPath)
        if (!launched) {
            _uiState.update {
                it.copy(updateState = UpdateCheckState.Error("Kurulum penceresi açılamadı."))
            }
        }
    }

    fun dismissUpdateBanner() {
        _uiState.update { it.copy(updateBannerDismissed = true) }
    }

    override fun onCleared() {
        speechController.destroy()
        ttsController.shutdown()
        super.onCleared()
    }

    class Factory(
        private val speechController: SpeechRecognitionController,
        private val ttsController: TtsController,
        private val coordinator: HybridTranslationCoordinator,
        private val offlineModelManager: OfflineModelManager,
        private val preferencesStore: UserPreferencesStore,
        private val historyStore: ConversationHistoryStore,
        private val phrasebookStore: PhrasebookStore,
        private val updateService: AppUpdateService,
        private val isOnlineFlow: StateFlow<Boolean>,
        private val buildConfigApiKey: String,
        private val currentVersionName: String,
        private val selfUpdateEnabled: Boolean = true
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TranslatorViewModel(
                speechController = speechController,
                ttsController = ttsController,
                coordinator = coordinator,
                offlineModelManager = offlineModelManager,
                preferencesStore = preferencesStore,
                historyStore = historyStore,
                phrasebookStore = phrasebookStore,
                updateService = updateService,
                isOnlineFlow = isOnlineFlow,
                buildConfigApiKey = buildConfigApiKey,
                currentVersionName = currentVersionName,
                selfUpdateEnabled = selfUpdateEnabled
            ) as T
        }
    }
}

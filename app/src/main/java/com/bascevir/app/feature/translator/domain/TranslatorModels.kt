package com.bascevir.app.feature.translator.domain

import com.bascevir.app.core.i18n.AppUiLanguage
import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.core.update.UpdateCheckState

enum class SpeakerSide {
    LEFT,
    RIGHT
}

enum class MicTriggerMode {
    TOGGLE,
    PUSH_TO_TALK
}

enum class TranslationMode {
    AUTO,
    ONLINE_ONLY,
    OFFLINE_ONLY
}

enum class TranslationSource {
    ONLINE,
    OFFLINE
}

enum class TranslationTone(val trLabel: String, val enLabel: String, val promptInstruction: String) {
    CASUAL(
        "Samimi",
        "Casual",
        "Use a warm, friendly, informal everyday tone."
    ),
    NORMAL(
        "Doğal",
        "Natural",
        "Preserve natural conversational tone, idioms, and intent."
    ),
    FORMAL(
        "Resmi",
        "Formal",
        "Use a polite, respectful, formal tone suitable for business or strangers."
    )
}

enum class VoiceGender {
    DEFAULT,
    FEMALE,
    MALE
}

enum class AppThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

enum class FontScaleOption(val multiplier: Float, val label: String) {
    SMALL(0.90f, "Küçük"),
    NORMAL(1.00f, "Normal"),
    LARGE(1.18f, "Büyük")
}

data class TranslationMessage(
    val id: String,
    val side: SpeakerSide,
    val sourceLanguage: SupportedLanguage,
    val targetLanguage: SupportedLanguage,
    val originalText: String,
    val translatedText: String,
    val transliteration: String = "",
    val translationSource: TranslationSource,
    val timestampMillis: Long,
    val isFavorite: Boolean = false
)

data class FavoritePhrase(
    val id: String,
    val category: String,
    val sourceLanguageId: String,
    val targetLanguageId: String,
    val originalText: String,
    val translatedText: String,
    val transliteration: String = "",
    val isBuiltIn: Boolean = false
)

data class LanguagePairShortcut(
    val leftLanguageId: String,
    val rightLanguageId: String
)

sealed interface SessionPhase {
    data object Idle : SessionPhase
    data class Listening(
        val side: SpeakerSide,
        val partialText: String = "",
        val rmsDb: Float = 0f,
        val triggerMode: MicTriggerMode = MicTriggerMode.TOGGLE
    ) : SessionPhase

    data class Translating(
        val side: SpeakerSide,
        val sourceText: String
    ) : SessionPhase

    data class Speaking(val messageId: String) : SessionPhase
    data class Error(
        val message: String,
        val missingModelCodes: List<String> = emptyList()
    ) : SessionPhase
}

data class TranslatorUiState(
    val leftLanguage: SupportedLanguage = SupportedLanguages.Turkish,
    val rightLanguage: SupportedLanguage = SupportedLanguages.EnglishUS,
    val translationMode: TranslationMode = TranslationMode.AUTO,
    val translationTone: TranslationTone = TranslationTone.NORMAL,
    val appUiLanguage: AppUiLanguage = AppUiLanguage.TR,
    val isOnline: Boolean = true,
    val autoSpeak: Boolean = true,
    val speechRate: Float = 1.0f,
    val voiceGender: VoiceGender = VoiceGender.DEFAULT,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val hapticEnabled: Boolean = true,
    val keepScreenOnEnabled: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    val volumeButtonPttEnabled: Boolean = false,
    val hasCompletedOnboarding: Boolean = true,
    val recentLanguagePairs: List<LanguagePairShortcut> = listOf(
        LanguagePairShortcut("tr-TR", "en-US"),
        LanguagePairShortcut("tr-TR", "zh-CN")
    ),
    val faceToFaceMode: Boolean = false,
    val handsFreeMode: Boolean = false,
    val wifiOnlyDownload: Boolean = true,
    val geminiApiKey: String = "",
    val hasEffectiveOnlineKey: Boolean = false,
    val downloadedMlKitCodes: Set<String> = emptySet(),
    val downloadingMlKitCodes: Set<String> = emptySet(),
    val messages: List<TranslationMessage> = emptyList(),
    val favorites: List<FavoritePhrase> = emptyList(),
    val ttsLanguageAvailability: Map<String, Boolean> = emptyMap(),
    val searchQuery: String = "",
    val phase: SessionPhase = SessionPhase.Idle,
    val updateState: UpdateCheckState = UpdateCheckState.Idle,
    val updateBannerDismissed: Boolean = false
)

data class TranslationResult(
    val translatedText: String,
    val source: TranslationSource,
    val transliteration: String = ""
)

interface TranslationEngine {
    suspend fun translate(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        recentContext: List<TranslationMessage> = emptyList(),
        tone: TranslationTone = TranslationTone.NORMAL
    ): Result<TranslationResult>
}

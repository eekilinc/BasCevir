package com.bascevir.app.feature.translator.domain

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
    val translationSource: TranslationSource,
    val timestampMillis: Long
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
    val isOnline: Boolean = true,
    val autoSpeak: Boolean = true,
    val speechRate: Float = 1.0f,
    val voiceGender: VoiceGender = VoiceGender.DEFAULT,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val fontScale: FontScaleOption = FontScaleOption.NORMAL,
    val hapticEnabled: Boolean = true,
    val keepScreenOnEnabled: Boolean = true,
    val saveHistoryEnabled: Boolean = true,
    val faceToFaceMode: Boolean = false,
    val wifiOnlyDownload: Boolean = true,
    val geminiApiKey: String = "",
    val hasEffectiveOnlineKey: Boolean = false,
    val downloadedMlKitCodes: Set<String> = emptySet(),
    val downloadingMlKitCodes: Set<String> = emptySet(),
    val messages: List<TranslationMessage> = emptyList(),
    val phase: SessionPhase = SessionPhase.Idle,
    val updateState: UpdateCheckState = UpdateCheckState.Idle,
    val updateBannerDismissed: Boolean = false
)

data class TranslationResult(
    val translatedText: String,
    val source: TranslationSource
)

interface TranslationEngine {
    suspend fun translate(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        recentContext: List<TranslationMessage> = emptyList()
    ): Result<TranslationResult>
}

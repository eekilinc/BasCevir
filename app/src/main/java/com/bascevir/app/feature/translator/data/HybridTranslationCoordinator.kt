package com.bascevir.app.feature.translator.data

import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationResult

class HybridTranslationCoordinator(
    private val onlineEngine: TranslationEngine,
    private val offlineEngine: TranslationEngine,
    private val isOnlineProvider: () -> Boolean,
    private val hasOnlineApiKeyProvider: () -> Boolean
) {
    suspend fun translate(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        mode: TranslationMode,
        recentContext: List<TranslationMessage> = emptyList()
    ): Result<TranslationResult> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Çevrilecek metin boş."))
        }

        return when (mode) {
            TranslationMode.OFFLINE_ONLY -> {
                offlineEngine.translate(cleaned, sourceLanguage, targetLanguage, recentContext)
            }

            TranslationMode.ONLINE_ONLY -> {
                if (!isOnlineProvider()) {
                    Result.failure(
                        IllegalStateException(
                            "İnternet bağlantısı yok. Offline çeviri için modu Otomatik veya Offline yapın."
                        )
                    )
                } else {
                    onlineEngine.translate(cleaned, sourceLanguage, targetLanguage, recentContext)
                }
            }

            TranslationMode.AUTO -> {
                val canTryOnline = isOnlineProvider() && hasOnlineApiKeyProvider()
                if (canTryOnline) {
                    val onlineResult =
                        onlineEngine.translate(cleaned, sourceLanguage, targetLanguage, recentContext)
                    if (onlineResult.isSuccess) {
                        return onlineResult
                    }
                    // Online basarisiz olursa sessizce Offline ML Kit motoruna dus
                    val offlineFallback =
                        offlineEngine.translate(cleaned, sourceLanguage, targetLanguage, recentContext)
                    if (offlineFallback.isSuccess) {
                        return offlineFallback
                    }
                    // Ikisi de basarisizsa kullaniciya anlasilir hata ver
                    return offlineFallback
                } else {
                    offlineEngine.translate(cleaned, sourceLanguage, targetLanguage, recentContext)
                }
            }
        }
    }
}

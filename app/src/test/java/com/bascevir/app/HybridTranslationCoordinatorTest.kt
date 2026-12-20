package com.bascevir.app

import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.feature.translator.data.HybridTranslationCoordinator
import com.bascevir.app.feature.translator.data.MissingOfflineModelException
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.TranslationResult
import com.bascevir.app.feature.translator.domain.TranslationSource
import com.bascevir.app.feature.translator.domain.TranslationTone
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HybridTranslationCoordinatorTest {

    private class FakeEngine(
        private val result: Result<TranslationResult>
    ) : TranslationEngine {
        var callCount: Int = 0
            private set

        override suspend fun translate(
            text: String,
            sourceLanguage: SupportedLanguage,
            targetLanguage: SupportedLanguage,
            recentContext: List<TranslationMessage>,
            tone: TranslationTone
        ): Result<TranslationResult> {
            callCount++
            return result
        }
    }

    @Test
    fun autoModeUsesOnlineWhenConnectedAndHasApiKey() = runTest {
        val online = FakeEngine(Result.success(TranslationResult("Hello", TranslationSource.ONLINE)))
        val offline = FakeEngine(Result.success(TranslationResult("Hello offline", TranslationSource.OFFLINE)))
        val coordinator = HybridTranslationCoordinator(
            onlineEngine = online,
            offlineEngine = offline,
            isOnlineProvider = { true },
            hasOnlineApiKeyProvider = { true }
        )

        val res = coordinator.translate(
            text = "Merhaba",
            sourceLanguage = SupportedLanguages.Turkish,
            targetLanguage = SupportedLanguages.EnglishUS,
            mode = TranslationMode.AUTO
        )

        assertTrue(res.isSuccess)
        assertEquals("Hello", res.getOrThrow().translatedText)
        assertEquals(TranslationSource.ONLINE, res.getOrThrow().source)
        assertEquals(1, online.callCount)
        assertEquals(0, offline.callCount)
    }

    @Test
    fun autoModeFallsBackToOfflineWhenOnlineFails() = runTest {
        val online = FakeEngine(Result.failure(RuntimeException("Timeout")))
        val offline = FakeEngine(Result.success(TranslationResult("Hello offline", TranslationSource.OFFLINE)))
        val coordinator = HybridTranslationCoordinator(
            onlineEngine = online,
            offlineEngine = offline,
            isOnlineProvider = { true },
            hasOnlineApiKeyProvider = { true }
        )

        val res = coordinator.translate(
            text = "Merhaba",
            sourceLanguage = SupportedLanguages.Turkish,
            targetLanguage = SupportedLanguages.EnglishUS,
            mode = TranslationMode.AUTO
        )

        assertTrue(res.isSuccess)
        assertEquals("Hello offline", res.getOrThrow().translatedText)
        assertEquals(TranslationSource.OFFLINE, res.getOrThrow().source)
        assertEquals(1, online.callCount)
        assertEquals(1, offline.callCount)
    }

    @Test
    fun autoModeUsesOfflineDirectlyWhenNoNetwork() = runTest {
        val online = FakeEngine(Result.success(TranslationResult("Hello", TranslationSource.ONLINE)))
        val offline = FakeEngine(Result.success(TranslationResult("Hello offline", TranslationSource.OFFLINE)))
        val coordinator = HybridTranslationCoordinator(
            onlineEngine = online,
            offlineEngine = offline,
            isOnlineProvider = { false },
            hasOnlineApiKeyProvider = { true }
        )

        val res = coordinator.translate(
            text = "Merhaba",
            sourceLanguage = SupportedLanguages.Turkish,
            targetLanguage = SupportedLanguages.EnglishUS,
            mode = TranslationMode.AUTO
        )

        assertTrue(res.isSuccess)
        assertEquals(TranslationSource.OFFLINE, res.getOrThrow().source)
        assertEquals(0, online.callCount)
        assertEquals(1, offline.callCount)
    }

    @Test
    fun offlineOnlyNeverCallsOnlineAndSurfacesMissingModelError() = runTest {
        val online = FakeEngine(Result.success(TranslationResult("Hello", TranslationSource.ONLINE)))
        val offline = FakeEngine(
            Result.failure(MissingOfflineModelException(listOf("tr", "en"), "Model eksik"))
        )
        val coordinator = HybridTranslationCoordinator(
            onlineEngine = online,
            offlineEngine = offline,
            isOnlineProvider = { true },
            hasOnlineApiKeyProvider = { true }
        )

        val res = coordinator.translate(
            text = "Merhaba",
            sourceLanguage = SupportedLanguages.Turkish,
            targetLanguage = SupportedLanguages.EnglishUS,
            mode = TranslationMode.OFFLINE_ONLY
        )

        assertTrue(res.isFailure)
        assertTrue(res.exceptionOrNull() is MissingOfflineModelException)
        assertEquals(0, online.callCount)
        assertEquals(1, offline.callCount)
    }
}

package com.bascevir.app.feature.translator.data

import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.core.model.TransliterationHelper
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationResult
import com.bascevir.app.feature.translator.domain.TranslationSource
import com.bascevir.app.feature.translator.domain.TranslationTone
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MissingOfflineModelException(
    val missingMlKitCodes: List<String>,
    message: String
) : Exception(message)

interface OfflineModelManager {
    suspend fun getDownloadedModelCodes(): Set<String>
    suspend fun downloadModel(mlKitCode: String, requireWifi: Boolean): Result<Unit>
    suspend fun deleteModel(mlKitCode: String): Result<Unit>
}

class OfflineTranslationEngine : TranslationEngine, OfflineModelManager {

    private val modelManager: RemoteModelManager = RemoteModelManager.getInstance()

    override suspend fun getDownloadedModelCodes(): Set<String> = withContext(Dispatchers.IO) {
        runCatching {
            modelManager.getDownloadedModels(TranslateRemoteModel::class.java)
                .await()
                .map { it.language }
                .toSet()
        }.getOrDefault(emptySet())
    }

    override suspend fun downloadModel(mlKitCode: String, requireWifi: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val model = TranslateRemoteModel.Builder(mlKitCode).build()
                val conditions = DownloadConditions.Builder().apply {
                    if (requireWifi) requireWifi()
                }.build()
                modelManager.download(model, conditions).await()
                Unit
            }
        }

    override suspend fun deleteModel(mlKitCode: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val model = TranslateRemoteModel.Builder(mlKitCode).build()
                modelManager.deleteDownloadedModel(model).await()
                Unit
            }
        }

    override suspend fun translate(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        recentContext: List<TranslationMessage>,
        tone: TranslationTone
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        if (sourceLanguage.mlKitCode == targetLanguage.mlKitCode) {
            return@withContext Result.success(
                TranslationResult(translatedText = text, source = TranslationSource.OFFLINE)
            )
        }

        val downloaded = getDownloadedModelCodes()
        val missing = buildList {
            if (sourceLanguage.mlKitCode !in downloaded) add(sourceLanguage.mlKitCode)
            if (targetLanguage.mlKitCode !in downloaded) add(targetLanguage.mlKitCode)
        }

        if (missing.isNotEmpty()) {
            return@withContext Result.failure(
                MissingOfflineModelException(
                    missingMlKitCodes = missing,
                    message = "Offline çeviri için dil paketi indirilmeli (${sourceLanguage.displayName} / ${targetLanguage.displayName})."
                )
            )
        }

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceLanguage.mlKitCode)
            .setTargetLanguage(targetLanguage.mlKitCode)
            .build()

        val translator = Translation.getClient(options)
        try {
            val translated = translator.translate(text).await().trim()
            if (translated.isBlank()) {
                Result.failure(IllegalStateException("Offline çeviri boş sonuç döndürdü."))
            } else {
                val transliteration = TransliterationHelper.transliterateOffline(
                    text = translated,
                    bcp47Tag = targetLanguage.bcp47Tag
                )
                Result.success(
                    TranslationResult(
                        translatedText = translated,
                        transliteration = transliteration,
                        source = TranslationSource.OFFLINE
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            translator.close()
        }
    }
}

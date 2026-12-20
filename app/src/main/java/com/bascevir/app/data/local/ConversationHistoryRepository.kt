package com.bascevir.app.data.local

import android.content.Context
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.feature.translator.domain.SpeakerSide
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

interface ConversationHistoryStore {
    suspend fun loadMessages(): List<TranslationMessage>
    suspend fun saveMessages(messages: List<TranslationMessage>)
    suspend fun clearMessages()
}

class JsonConversationHistoryRepository(
    context: Context
) : ConversationHistoryStore {

    private val historyFile = File(context.filesDir, "conversation_history.json")

    override suspend fun loadMessages(): List<TranslationMessage> = withContext(Dispatchers.IO) {
        if (!historyFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = historyFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) return@runCatching emptyList()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val sourceLang = SupportedLanguages.findById(obj.optString("sourceLangId"))
                        ?: SupportedLanguages.Turkish
                    val targetLang = SupportedLanguages.findById(obj.optString("targetLangId"))
                        ?: SupportedLanguages.EnglishUS
                    val side = runCatching { SpeakerSide.valueOf(obj.optString("side")) }
                        .getOrDefault(SpeakerSide.LEFT)
                    val source = runCatching {
                        TranslationSource.valueOf(obj.optString("translationSource"))
                    }.getOrDefault(TranslationSource.OFFLINE)

                    add(
                        TranslationMessage(
                            id = obj.optString("id"),
                            side = side,
                            sourceLanguage = sourceLang,
                            targetLanguage = targetLang,
                            originalText = obj.optString("originalText"),
                            translatedText = obj.optString("translatedText"),
                            transliteration = obj.optString("transliteration", ""),
                            translationSource = source,
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                            isFavorite = obj.optBoolean("isFavorite", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    override suspend fun saveMessages(messages: List<TranslationMessage>) =
        withContext(Dispatchers.IO) {
            runCatching {
                val capped = messages.takeLast(MAX_STORED_MESSAGES)
                val array = JSONArray()
                capped.forEach { msg ->
                    array.put(
                        JSONObject().apply {
                            put("id", msg.id)
                            put("side", msg.side.name)
                            put("sourceLangId", msg.sourceLanguage.id)
                            put("targetLangId", msg.targetLanguage.id)
                            put("originalText", msg.originalText)
                            put("translatedText", msg.translatedText)
                            put("transliteration", msg.transliteration)
                            put("translationSource", msg.translationSource.name)
                            put("timestampMillis", msg.timestampMillis)
                            put("isFavorite", msg.isFavorite)
                        }
                    )
                }
                val tempFile = File(historyFile.parentFile, "${historyFile.name}.tmp")
                tempFile.writeText(array.toString(), Charsets.UTF_8)
                if (!tempFile.renameTo(historyFile)) {
                    historyFile.writeText(array.toString(), Charsets.UTF_8)
                    tempFile.delete()
                }
            }
            Unit
        }

    override suspend fun clearMessages() = withContext(Dispatchers.IO) {
        runCatching {
            if (historyFile.exists()) historyFile.delete()
        }
        Unit
    }

    private companion object {
        const val MAX_STORED_MESSAGES = 200
    }
}

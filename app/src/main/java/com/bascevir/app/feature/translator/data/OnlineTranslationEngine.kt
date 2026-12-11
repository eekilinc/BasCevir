package com.bascevir.app.feature.translator.data

import com.bascevir.app.core.model.SupportedLanguage
import com.bascevir.app.feature.translator.domain.TranslationEngine
import com.bascevir.app.feature.translator.domain.TranslationMessage
import com.bascevir.app.feature.translator.domain.TranslationResult
import com.bascevir.app.feature.translator.domain.TranslationSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MissingApiKeyException(message: String) : Exception(message)

class OnlineTranslationEngine(
    private val apiKeyProvider: () -> String,
    private val modelName: String = "gemini-2.5-flash-lite",
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(5, TimeUnit.SECONDS)
        .build()
) : TranslationEngine {

    fun hasApiKey(): Boolean = apiKeyProvider().isNotBlank()

    override suspend fun translate(
        text: String,
        sourceLanguage: SupportedLanguage,
        targetLanguage: SupportedLanguage,
        recentContext: List<TranslationMessage>
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val apiKey = apiKeyProvider().trim()
        if (apiKey.isBlank()) {
            return@withContext Result.failure(
                MissingApiKeyException(
                    "Online AI çeviri için Gemini API anahtarı tanımlı değil."
                )
            )
        }

        if (sourceLanguage.bcp47Tag == targetLanguage.bcp47Tag) {
            return@withContext Result.success(
                TranslationResult(translatedText = text, source = TranslationSource.ONLINE)
            )
        }

        val prompt = buildString {
            append("You are a real-time spoken conversation translator. ")
            append("Translate the user's spoken phrase from ")
            append("${sourceLanguage.displayName} (${sourceLanguage.bcp47Tag}) ")
            append("to ${targetLanguage.displayName} (${targetLanguage.bcp47Tag}). ")
            append("Preserve natural conversational tone, idioms, and intent. ")
            append("Output ONLY the translated text with no quotes, explanations, or markdown.\n")
            if (recentContext.isNotEmpty()) {
                append("\nRecent conversation context (for pronoun/topic resolution only):\n")
                recentContext.takeLast(2).forEach { msg ->
                    append("- ${msg.originalText} => ${msg.translatedText}\n")
                }
            }
            append("\nText to translate: ")
            append(text)
        }

        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.2)
                    put("maxOutputTokens", 512)
                }
            )
        }

        val url =
            "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException("Online çeviri API hatası (${response.code}).")
                }
                val translated = extractGeminiText(bodyString)
                if (translated.isBlank()) {
                    throw IllegalStateException("Online çeviri boş yanıt döndürdü.")
                }
                TranslationResult(
                    translatedText = translated,
                    source = TranslationSource.ONLINE
                )
            }
        }
    }

    private fun extractGeminiText(jsonBody: String): String {
        val root = JSONObject(jsonBody)
        val candidates = root.optJSONArray("candidates") ?: return ""
        if (candidates.length() == 0) return ""
        val content = candidates.getJSONObject(0).optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val partText = parts.getJSONObject(i).optString("text", "")
            sb.append(partText)
        }
        return sb.toString().trim()
    }

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}

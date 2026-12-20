package com.bascevir.app.data.local

import android.content.Context
import com.bascevir.app.feature.translator.domain.FavoritePhrase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

interface PhrasebookStore {
    suspend fun loadFavorites(): List<FavoritePhrase>
    suspend fun saveFavorites(phrases: List<FavoritePhrase>)
}

object BuiltInTravelPhrases {
    val all: List<FavoritePhrase> = listOf(
        // Cince - Turkce (Cin seyahati icin hazir)
        FavoritePhrase(
            id = "builtin_zh_1",
            category = "Genel",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Merhaba, İngilizce biliyor musunuz?",
            translatedText = "你好，你会说英语吗？",
            transliteration = "Nǐ hǎo, nǐ huì shuō Yīngyǔ ma?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_2",
            category = "Alışveriş",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Bu ne kadar?",
            translatedText = "这个多少钱？",
            transliteration = "Zhège duōshao qián?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_3",
            category = "Alışveriş",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Biraz indirim yapabilir misiniz?",
            translatedText = "可以便宜一点吗？",
            transliteration = "Kěyǐ piányi yīdiǎn ma?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_4",
            category = "Ulaşım",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Lütfen beni bu adrese götürün.",
            translatedText = "请带我去这个地址。",
            transliteration = "Qǐng dài wǒ qù zhège dìzhǐ.",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_5",
            category = "Restoran",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Acısız olsun lütfen.",
            translatedText = "请不要放辣。",
            transliteration = "Qǐng bùyào fàng là.",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_6",
            category = "Restoran",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Hesabı alabilir miyim?",
            translatedText = "请结账。",
            transliteration = "Qǐng jiézhàng.",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_7",
            category = "Genel",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Teşekkür ederim!",
            translatedText = "谢谢！",
            transliteration = "Xièxie!",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_zh_8",
            category = "Acil",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "zh-CN",
            originalText = "Lütfen bana yardım edin.",
            translatedText = "请帮帮我。",
            transliteration = "Qǐng bāngbāng wǒ.",
            isBuiltIn = true
        ),
        // Ingilizce - Turkce
        FavoritePhrase(
            id = "builtin_en_1",
            category = "Genel",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "en-US",
            originalText = "Affedersiniz, bana yardımcı olabilir misiniz?",
            translatedText = "Excuse me, could you help me?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_en_2",
            category = "Restoran",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "en-US",
            originalText = "Hesabı alabilir miyim lütfen?",
            translatedText = "Could I have the bill, please?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_en_3",
            category = "Ulaşım",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "en-US",
            originalText = "En yakın metro istasyonu nerede?",
            translatedText = "Where is the nearest subway station?",
            isBuiltIn = true
        ),
        FavoritePhrase(
            id = "builtin_en_4",
            category = "Otel",
            sourceLanguageId = "tr-TR",
            targetLanguageId = "en-US",
            originalText = "Rezervasyonum var.",
            translatedText = "I have a reservation.",
            isBuiltIn = true
        )
    )
}

class JsonPhrasebookRepository(
    context: Context
) : PhrasebookStore {

    private val favoritesFile = File(context.filesDir, "favorites.json")

    override suspend fun loadFavorites(): List<FavoritePhrase> = withContext(Dispatchers.IO) {
        if (!favoritesFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = favoritesFile.readText(Charsets.UTF_8)
            if (raw.isBlank()) return@runCatching emptyList()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        FavoritePhrase(
                            id = obj.optString("id"),
                            category = obj.optString("category", "Favori"),
                            sourceLanguageId = obj.optString("sourceLanguageId", "tr-TR"),
                            targetLanguageId = obj.optString("targetLanguageId", "en-US"),
                            originalText = obj.optString("originalText"),
                            translatedText = obj.optString("translatedText"),
                            transliteration = obj.optString("transliteration", ""),
                            isBuiltIn = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    override suspend fun saveFavorites(phrases: List<FavoritePhrase>) = withContext(Dispatchers.IO) {
        runCatching {
            val array = JSONArray()
            phrases.filterNot { it.isBuiltIn }.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("category", item.category)
                        put("sourceLanguageId", item.sourceLanguageId)
                        put("targetLanguageId", item.targetLanguageId)
                        put("originalText", item.originalText)
                        put("translatedText", item.translatedText)
                        put("transliteration", item.transliteration)
                    }
                )
            }
            val tmp = File(favoritesFile.parentFile, "${favoritesFile.name}.tmp")
            tmp.writeText(array.toString(), Charsets.UTF_8)
            if (!tmp.renameTo(favoritesFile)) {
                favoritesFile.writeText(array.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }
        Unit
    }
}

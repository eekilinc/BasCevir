package com.bascevir.app.core.model

import android.icu.text.Transliterator
import android.os.Build

/**
 * Latin alfabesi disindaki diller (Cince, Japonca, Korece, Arapca, Rusca) icin
 * cevrimdisi (Android ICU) ve cevrimici okunus/transliterasyon yardimcisi.
 */
object TransliterationHelper {

    private val nonLatinLangPrefixes = setOf("zh", "ja", "ko", "ar", "ru")

    fun needsTransliteration(bcp47Tag: String): Boolean {
        val lang = bcp47Tag.substringBefore("-").lowercase()
        return lang in nonLatinLangPrefixes
    }

    fun transliterateOffline(text: String, bcp47Tag: String): String {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return ""
        val lang = bcp47Tag.substringBefore("-").lowercase()
        if (lang !in nonLatinLangPrefixes) return ""
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return ""

        val transformId = when (lang) {
            "zh" -> "Han-Latin"
            "ja" -> "Any-Latin"
            "ko" -> "Hangul-Latin"
            "ar" -> "Arabic-Latin"
            "ru" -> "Cyrillic-Latin"
            else -> return ""
        }

        return runCatching {
            val transliterator = Transliterator.getInstance(transformId)
            val result = transliterator.transliterate(cleaned)
                .replace(Regex("\\s+"), " ")
                .trim()
            if (result.equals(cleaned, ignoreCase = true)) "" else result
        }.getOrDefault("")
    }
}

package com.bascevir.app.core.model

import com.google.mlkit.nl.translate.TranslateLanguage

data class SupportedLanguage(
    val id: String,
    val displayName: String,
    val regionLabel: String,
    val bcp47Tag: String,
    val mlKitCode: String
)

object SupportedLanguages {
    val Turkish = SupportedLanguage(
        id = "tr-TR",
        displayName = "Türkçe",
        regionLabel = "Türkiye",
        bcp47Tag = "tr-TR",
        mlKitCode = TranslateLanguage.TURKISH
    )
    val EnglishUS = SupportedLanguage(
        id = "en-US",
        displayName = "İngilizce",
        regionLabel = "ABD",
        bcp47Tag = "en-US",
        mlKitCode = TranslateLanguage.ENGLISH
    )
    val EnglishUK = SupportedLanguage(
        id = "en-GB",
        displayName = "İngilizce",
        regionLabel = "Birleşik Krallık",
        bcp47Tag = "en-GB",
        mlKitCode = TranslateLanguage.ENGLISH
    )
    val ChineseSimplified = SupportedLanguage(
        id = "zh-CN",
        displayName = "Çince",
        regionLabel = "Mandarin",
        bcp47Tag = "zh-CN",
        mlKitCode = TranslateLanguage.CHINESE
    )
    val German = SupportedLanguage(
        id = "de-DE",
        displayName = "Almanca",
        regionLabel = "Almanya",
        bcp47Tag = "de-DE",
        mlKitCode = TranslateLanguage.GERMAN
    )
    val French = SupportedLanguage(
        id = "fr-FR",
        displayName = "Fransızca",
        regionLabel = "Fransa",
        bcp47Tag = "fr-FR",
        mlKitCode = TranslateLanguage.FRENCH
    )
    val Spanish = SupportedLanguage(
        id = "es-ES",
        displayName = "İspanyolca",
        regionLabel = "İspanya",
        bcp47Tag = "es-ES",
        mlKitCode = TranslateLanguage.SPANISH
    )
    val Arabic = SupportedLanguage(
        id = "ar-SA",
        displayName = "Arapça",
        regionLabel = "Standart",
        bcp47Tag = "ar-SA",
        mlKitCode = TranslateLanguage.ARABIC
    )
    val Russian = SupportedLanguage(
        id = "ru-RU",
        displayName = "Rusça",
        regionLabel = "Rusya",
        bcp47Tag = "ru-RU",
        mlKitCode = TranslateLanguage.RUSSIAN
    )
    val Japanese = SupportedLanguage(
        id = "ja-JP",
        displayName = "Japonca",
        regionLabel = "Japonya",
        bcp47Tag = "ja-JP",
        mlKitCode = TranslateLanguage.JAPANESE
    )
    val Korean = SupportedLanguage(
        id = "ko-KR",
        displayName = "Korece",
        regionLabel = "Kore",
        bcp47Tag = "ko-KR",
        mlKitCode = TranslateLanguage.KOREAN
    )
    val Italian = SupportedLanguage(
        id = "it-IT",
        displayName = "İtalyanca",
        regionLabel = "İtalya",
        bcp47Tag = "it-IT",
        mlKitCode = TranslateLanguage.ITALIAN
    )

    val all: List<SupportedLanguage> = listOf(
        Turkish,
        EnglishUS,
        EnglishUK,
        ChineseSimplified,
        German,
        French,
        Spanish,
        Arabic,
        Russian,
        Japanese,
        Korean,
        Italian
    )

    fun findById(id: String): SupportedLanguage? = all.firstOrNull { it.id == id }
}

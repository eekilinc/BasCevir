package com.bascevir.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.feature.translator.domain.TranslationMode
import com.bascevir.app.feature.translator.domain.VoiceGender
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bascevir_preferences"
)

data class UserPreferences(
    val leftLanguageId: String = SupportedLanguages.Turkish.id,
    val rightLanguageId: String = SupportedLanguages.EnglishUS.id,
    val translationMode: TranslationMode = TranslationMode.AUTO,
    val autoSpeak: Boolean = true,
    val speechRate: Float = 1.0f,
    val voiceGender: VoiceGender = VoiceGender.DEFAULT,
    val geminiApiKey: String = "",
    val wifiOnlyDownload: Boolean = true
)

interface UserPreferencesStore {
    val preferencesFlow: Flow<UserPreferences>
    suspend fun setLeftLanguage(id: String)
    suspend fun setRightLanguage(id: String)
    suspend fun setLanguagePair(leftId: String, rightId: String)
    suspend fun setTranslationMode(mode: TranslationMode)
    suspend fun setAutoSpeak(enabled: Boolean)
    suspend fun setSpeechRate(rate: Float)
    suspend fun setVoiceGender(gender: VoiceGender)
    suspend fun setGeminiApiKey(apiKey: String)
    suspend fun setWifiOnlyDownload(wifiOnly: Boolean)
}

class UserPreferencesRepository(
    private val context: Context
) : UserPreferencesStore {

    private object Keys {
        val LEFT_LANGUAGE_ID = stringPreferencesKey("left_language_id")
        val RIGHT_LANGUAGE_ID = stringPreferencesKey("right_language_id")
        val TRANSLATION_MODE = stringPreferencesKey("translation_mode")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val WIFI_ONLY_DOWNLOAD = booleanPreferencesKey("wifi_only_download")
    }

    override val preferencesFlow: Flow<UserPreferences> =
        context.userPreferencesDataStore.data.map { prefs ->
            val modeName = prefs[Keys.TRANSLATION_MODE] ?: TranslationMode.AUTO.name
            val parsedMode = runCatching { TranslationMode.valueOf(modeName) }
                .getOrDefault(TranslationMode.AUTO)

            val genderName = prefs[Keys.VOICE_GENDER] ?: VoiceGender.DEFAULT.name
            val parsedGender = runCatching { VoiceGender.valueOf(genderName) }
                .getOrDefault(VoiceGender.DEFAULT)

            UserPreferences(
                leftLanguageId = prefs[Keys.LEFT_LANGUAGE_ID] ?: SupportedLanguages.Turkish.id,
                rightLanguageId = prefs[Keys.RIGHT_LANGUAGE_ID] ?: SupportedLanguages.EnglishUS.id,
                translationMode = parsedMode,
                autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
                speechRate = (prefs[Keys.SPEECH_RATE] ?: 1.0f).coerceIn(0.50f, 1.50f),
                voiceGender = parsedGender,
                geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
                wifiOnlyDownload = prefs[Keys.WIFI_ONLY_DOWNLOAD] ?: true
            )
        }

    override suspend fun setLeftLanguage(id: String) {
        context.userPreferencesDataStore.edit { it[Keys.LEFT_LANGUAGE_ID] = id }
    }

    override suspend fun setRightLanguage(id: String) {
        context.userPreferencesDataStore.edit { it[Keys.RIGHT_LANGUAGE_ID] = id }
    }

    override suspend fun setLanguagePair(leftId: String, rightId: String) {
        context.userPreferencesDataStore.edit {
            it[Keys.LEFT_LANGUAGE_ID] = leftId
            it[Keys.RIGHT_LANGUAGE_ID] = rightId
        }
    }

    override suspend fun setTranslationMode(mode: TranslationMode) {
        context.userPreferencesDataStore.edit { it[Keys.TRANSLATION_MODE] = mode.name }
    }

    override suspend fun setAutoSpeak(enabled: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    override suspend fun setSpeechRate(rate: Float) {
        context.userPreferencesDataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.50f, 1.50f) }
    }

    override suspend fun setVoiceGender(gender: VoiceGender) {
        context.userPreferencesDataStore.edit { it[Keys.VOICE_GENDER] = gender.name }
    }

    override suspend fun setGeminiApiKey(apiKey: String) {
        context.userPreferencesDataStore.edit { it[Keys.GEMINI_API_KEY] = apiKey.trim() }
    }

    override suspend fun setWifiOnlyDownload(wifiOnly: Boolean) {
        context.userPreferencesDataStore.edit { it[Keys.WIFI_ONLY_DOWNLOAD] = wifiOnly }
    }
}

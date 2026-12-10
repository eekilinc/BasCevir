package com.bascevir.app

import com.bascevir.app.core.model.SupportedLanguages
import com.bascevir.app.feature.translator.domain.SessionPhase
import com.bascevir.app.feature.translator.domain.TranslatorUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TranslatorModelsTest {
    @Test
    fun defaultUiStateUsesTurkishAndEnglishUS() {
        val state = TranslatorUiState()
        assertEquals(SupportedLanguages.Turkish, state.leftLanguage)
        assertEquals(SupportedLanguages.EnglishUS, state.rightLanguage)
        assertEquals(SessionPhase.Idle, state.phase)
    }

    @Test
    fun supportedLanguagesFindByIdReturnsMatch() {
        assertNotNull(SupportedLanguages.findById("tr-TR"))
        assertNotNull(SupportedLanguages.findById("zh-CN"))
    }
}

package com.bascevir.app

import com.bascevir.app.core.model.TransliterationHelper
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransliterationHelperTest {

    @Test
    fun detectsNonLatinScriptsCorrectly() {
        assertTrue(TransliterationHelper.needsTransliteration("zh-CN"))
        assertTrue(TransliterationHelper.needsTransliteration("ja-JP"))
        assertTrue(TransliterationHelper.needsTransliteration("ko-KR"))
        assertTrue(TransliterationHelper.needsTransliteration("ar-SA"))
        assertTrue(TransliterationHelper.needsTransliteration("ru-RU"))

        assertFalse(TransliterationHelper.needsTransliteration("tr-TR"))
        assertFalse(TransliterationHelper.needsTransliteration("en-US"))
        assertFalse(TransliterationHelper.needsTransliteration("de-DE"))
        assertFalse(TransliterationHelper.needsTransliteration("fr-FR"))
    }
}

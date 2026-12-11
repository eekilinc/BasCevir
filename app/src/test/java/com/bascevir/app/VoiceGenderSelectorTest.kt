package com.bascevir.app

import com.bascevir.app.core.audio.VoiceDescriptor
import com.bascevir.app.core.audio.VoiceGenderSelector
import com.bascevir.app.feature.translator.domain.VoiceGender
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceGenderSelectorTest {

    @Test
    fun selectsMatchingTurkishFemaleAndMaleLocalVoices() {
        val voices = listOf(
            VoiceDescriptor("tr-tr-x-ama-local", "tr-TR", isNetworkRequired = false, features = emptySet()),
            VoiceDescriptor("tr-tr-x-efu-local", "tr-TR", isNetworkRequired = false, features = emptySet()),
            VoiceDescriptor("tr-tr-x-ama-network", "tr-TR", isNetworkRequired = true, features = emptySet())
        )

        val femalePlan = VoiceGenderSelector.selectVoice(
            availableVoices = voices,
            bcp47Tag = "tr-TR",
            gender = VoiceGender.FEMALE,
            preferOffline = true
        )
        assertEquals("tr-tr-x-ama-local", femalePlan.selectedVoiceId)
        assertEquals(1.0f, femalePlan.pitch, 0.01f)

        val malePlan = VoiceGenderSelector.selectVoice(
            availableVoices = voices,
            bcp47Tag = "tr-TR",
            gender = VoiceGender.MALE,
            preferOffline = true
        )
        assertEquals("tr-tr-x-efu-local", malePlan.selectedVoiceId)
        assertEquals(1.0f, malePlan.pitch, 0.01f)
    }

    @Test
    fun appliesNaturalPitchFallbackWhenOnlySingleUnlabeledVoiceExists() {
        val voices = listOf(
            VoiceDescriptor("tr-tr-generic-v1", "tr-TR", isNetworkRequired = false, features = emptySet())
        )

        val malePlan = VoiceGenderSelector.selectVoice(
            availableVoices = voices,
            bcp47Tag = "tr-TR",
            gender = VoiceGender.MALE,
            preferOffline = false
        )
        val femalePlan = VoiceGenderSelector.selectVoice(
            availableVoices = voices,
            bcp47Tag = "tr-TR",
            gender = VoiceGender.FEMALE,
            preferOffline = false
        )

        assertTrue(malePlan.pitch < 0.90f)
        assertTrue(femalePlan.pitch > 1.05f)
    }
}

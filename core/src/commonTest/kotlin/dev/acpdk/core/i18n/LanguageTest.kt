package dev.acpdk.core.i18n

import kotlin.test.Test
import kotlin.test.assertEquals

class LanguageTest {
    @Test
    fun systemChoiceFollowsTheDeviceLanguage() {
        assertEquals(Language.Es, Language.of(LanguageChoice.System, "es"))
        assertEquals(Language.Es, Language.of(LanguageChoice.System, "ES-mx"))
        assertEquals(Language.En, Language.of(LanguageChoice.System, "en"))
    }

    @Test
    fun unsupportedDeviceLanguageFallsBackToEnglish() {
        assertEquals(Language.En, Language.of(LanguageChoice.System, "de"))
        assertEquals(Language.En, Language.of(LanguageChoice.System, ""))
    }

    @Test
    fun explicitChoiceWinsOverTheDevice() {
        assertEquals(Language.En, Language.of(LanguageChoice.English, "es"))
        assertEquals(Language.Es, Language.of(LanguageChoice.Spanish, "en"))
    }
}

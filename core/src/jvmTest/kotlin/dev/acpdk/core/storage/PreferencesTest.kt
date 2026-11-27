package dev.acpdk.core.storage

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class PreferencesTest {
    private enum class Size { Small, Large }

    private val key = PreferenceKey.of("size", Size.Small)

    private fun preferences() = Preferences.at(Files.createTempDirectory("prefs").resolve("test.preferences_pb").toString())

    @Test
    fun missingValueReadsAsDefault() =
        runTest {
            assertEquals(Size.Small, preferences().value(key).first())
        }

    @Test
    fun storedValueIsReadBack() =
        runTest {
            val preferences = preferences()
            preferences.set(key, Size.Large)
            assertEquals(Size.Large, preferences.value(key).first())
        }

    @Test
    fun unknownStoredValueReadsAsDefault() =
        runTest {
            val preferences = preferences()
            preferences.set(PreferenceKey("size", "", { it }, { it }), "Huge")
            assertEquals(Size.Small, preferences.value(key).first())
        }
}

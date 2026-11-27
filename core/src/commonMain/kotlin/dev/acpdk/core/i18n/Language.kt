package dev.acpdk.core.i18n

public enum class Language(public val tag: String, public val nativeName: String) {
    En("en", "English"),
    Es("es", "Español"),
    ;

    public companion object {
        public fun of(choice: LanguageChoice, systemTag: String): Language =
            when (choice) {
                LanguageChoice.English -> En
                LanguageChoice.Spanish -> Es
                LanguageChoice.System -> entries.firstOrNull { systemTag.lowercase().startsWith(it.tag) } ?: En
            }
    }
}

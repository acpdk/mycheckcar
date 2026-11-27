package dev.acpdk.core.shell

import dev.acpdk.core.i18n.LanguageChoice
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.kit.Tema

public object ShellPreferences {
    public val theme: PreferenceKey<Tema> = PreferenceKey.of("theme", Tema.Sistema)
    public val language: PreferenceKey<LanguageChoice> = PreferenceKey.of("language", LanguageChoice.System)
}

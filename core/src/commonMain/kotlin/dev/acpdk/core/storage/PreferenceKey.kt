package dev.acpdk.core.storage

public class PreferenceKey<T>(
    public val name: String,
    public val default: T,
    public val encode: (T) -> String,
    public val decode: (String) -> T?,
) {
    public companion object {
        public inline fun <reified E : Enum<E>> of(name: String, default: E): PreferenceKey<E> =
            PreferenceKey(name, default, { it.name }, { stored -> enumValues<E>().firstOrNull { it.name == stored } })
    }
}

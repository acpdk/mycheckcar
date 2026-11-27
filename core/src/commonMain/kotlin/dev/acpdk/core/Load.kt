package dev.acpdk.core

public sealed interface Load<out T> {
    public data object Loading : Load<Nothing>

    public data class Ready<out T>(val value: T) : Load<T>

    public data class Failed(val error: Throwable) : Load<Nothing>
}

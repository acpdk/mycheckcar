package dev.acpdk.backend.platform

public interface Passkeys {
    public val available: Boolean

    public suspend fun create(options: String): String

    public suspend fun get(options: String): String
}

public const val PASSKEY_FAILED: String = "/problems/passkey-failed"

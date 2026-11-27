package dev.acpdk.core.storage

public interface SecretStore {
    public suspend fun read(name: String): String?

    public suspend fun write(name: String, value: String)

    public suspend fun delete(name: String)
}

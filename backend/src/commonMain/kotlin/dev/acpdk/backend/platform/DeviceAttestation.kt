package dev.acpdk.backend.platform

public interface DeviceAttestation {
    public val platform: String

    public suspend fun prove(challenge: String): String?
}

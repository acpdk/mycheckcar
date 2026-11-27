package dev.acpdk.core.platform

public interface Sharing {
    public suspend fun share(fileName: String, mimeType: String, bytes: ByteArray)
}

package dev.acpdk.backend.push

import kotlinx.coroutines.flow.Flow

public interface PushPlatform {
    public val platform: String
    public val sandbox: Boolean
    public val refreshed: Flow<String>

    public suspend fun allowed(): Boolean

    public suspend fun ask(): Boolean

    public suspend fun token(): String?
}

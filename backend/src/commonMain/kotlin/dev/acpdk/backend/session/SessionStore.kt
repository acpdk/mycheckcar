package dev.acpdk.backend.session

import dev.acpdk.backend.api.Me
import dev.acpdk.core.storage.PreferenceKey
import dev.acpdk.core.storage.Preferences
import dev.acpdk.core.storage.SecretStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

public class SessionStore(private val secrets: SecretStore, private val preferences: Preferences) {
    private val lock = Mutex()
    private var cached: String? = null
    private var loaded = false

    public suspend fun token(): String? =
        lock.withLock {
            if (!loaded) {
                cached = secrets.read(TOKEN)
                loaded = true
            }
            cached
        }

    public suspend fun saveToken(token: String) {
        lock.withLock {
            secrets.write(TOKEN, token)
            cached = token
            loaded = true
        }
    }

    public suspend fun binding(ceremony: String): String? = secrets.read("$BINDING$ceremony")

    public suspend fun saveBinding(ceremony: String, value: String) {
        secrets.write("$BINDING$ceremony", value)
    }

    public suspend fun forgetBinding(ceremony: String) {
        secrets.delete("$BINDING$ceremony")
    }

    public suspend fun snapshot(): Me? =
        preferences.value(SNAPSHOT).first().takeIf { it.isNotEmpty() }?.let { stored ->
            runCatching { JSON.decodeFromString(Me.serializer(), stored) }.getOrNull()
        }

    public suspend fun saveSnapshot(me: Me) {
        preferences.set(SNAPSHOT, JSON.encodeToString(Me.serializer(), me))
    }

    public suspend fun clear() {
        lock.withLock {
            secrets.delete(TOKEN)
            cached = null
            loaded = true
        }
        preferences.set(SNAPSHOT, "")
    }

    private companion object {
        const val TOKEN = "session"
        const val BINDING = "binding."
        val SNAPSHOT = PreferenceKey("backend.me", "", { it }, { it })
        val JSON = Json { ignoreUnknownKeys = true }
    }
}

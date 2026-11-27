package com.example.app

import dev.acpdk.core.storage.SecretStore

class MemorySecrets : SecretStore {
    private val values = mutableMapOf<String, String>()

    override suspend fun read(name: String) = values[name]

    override suspend fun write(name: String, value: String) {
        values[name] = value
    }

    override suspend fun delete(name: String) {
        values.remove(name)
    }
}

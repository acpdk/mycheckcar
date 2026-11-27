package com.example.app

import dev.acpdk.core.storage.SecretStore
import io.ktor.client.engine.HttpClientEngine

public class Connection(
    public val origin: String,
    public val engine: HttpClientEngine,
    public val secrets: SecretStore,
)

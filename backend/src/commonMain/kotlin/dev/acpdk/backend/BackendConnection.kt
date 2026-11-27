package dev.acpdk.backend

import dev.acpdk.backend.platform.AuthBrowser
import dev.acpdk.backend.platform.DeviceAttestation
import dev.acpdk.backend.platform.Passkeys
import dev.acpdk.backend.push.PushPlatform
import dev.acpdk.core.platform.Sharing
import dev.acpdk.core.storage.SecretStore
import io.ktor.client.engine.HttpClientEngine

public class BackendConnection(
    public val origin: String,
    public val linksHost: String,
    public val engine: HttpClientEngine,
    public val secrets: SecretStore,
    public val passkeys: Passkeys,
    public val browser: AuthBrowser,
    public val sharing: Sharing,
    public val attestation: DeviceAttestation? = null,
    public val push: PushPlatform? = null,
    public val webBilling: () -> Boolean = { false },
    public val thirdPartySignIn: Boolean = true,
)

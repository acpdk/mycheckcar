package dev.acpdk.backend.push

import dev.acpdk.backend.api.Api
import dev.acpdk.backend.api.Registration
import dev.acpdk.net.Problem

public class Push internal constructor(private val api: Api, private val platform: PushPlatform) {
    internal val refreshed = platform.refreshed

    public suspend fun allowed(): Boolean = platform.allowed()

    public suspend fun enable(): Boolean {
        val granted = platform.ask()
        if (granted) sync()
        return granted
    }

    internal suspend fun sync() {
        if (!platform.allowed()) return
        platform.token()?.let { register(it) }
    }

    internal suspend fun register(token: String) {
        try {
            api.putPushDevice(Registration(platform.platform, platform.sandbox, token))
        } catch (ignored: Problem) {
            return
        }
    }

    public companion object {
        public const val EXPORT_READY: String = "privacy.export_ready"
        internal const val PRIVACY_PATH: String = "/settings/privacy"

        public fun link(linksHost: String, kind: String): String? =
            when (kind) {
                EXPORT_READY -> "https://$linksHost$PRIVACY_PATH"
                else -> null
            }
    }
}

package dev.acpdk.backend.platform

public interface AuthBrowser {
    public suspend fun open(url: String, callbackHost: String, callbackPath: String): String?
}

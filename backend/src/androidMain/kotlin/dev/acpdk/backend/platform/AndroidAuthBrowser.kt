package dev.acpdk.backend.platform

import android.app.Activity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import dev.acpdk.net.Problem

public class AndroidAuthBrowser(private val activity: () -> Activity?) : AuthBrowser {
    override suspend fun open(url: String, callbackHost: String, callbackPath: String): String? {
        val host = activity() ?: throw Problem(Problem.NETWORK, 0, "No activity to open the browser")
        CustomTabsIntent.Builder().setShowTitle(true).build().launchUrl(host, url.toUri())
        return null
    }
}

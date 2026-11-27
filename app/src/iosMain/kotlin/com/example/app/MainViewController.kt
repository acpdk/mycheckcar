package com.example.app

import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.acpdk.backend.BackendConnection
import dev.acpdk.backend.platform.IosAttestation
import dev.acpdk.backend.platform.IosAuthBrowser
import dev.acpdk.backend.platform.IosPasskeys
import dev.acpdk.backend.push.IosPush
import dev.acpdk.backend.push.Push
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.IosSharing
import dev.acpdk.core.storage.KeychainSecretStore
import dev.acpdk.core.storage.Preferences
import io.ktor.client.engine.darwin.Darwin
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIDevice
import platform.UIKit.UIViewController

private val graph: AppGraph by lazy { iosGraph() }

public fun mainViewController(): UIViewController = ComposeUIViewController { App(graph) }

public fun openLink(uri: String): Boolean = graph.openLink(uri)

public fun pushToken(token: NSData) {
    push.received(token)
}

public fun openNotification(kind: String): Boolean {
    val link = Push.link(info(NSBundle.mainBundle, LINKS_HOST).orEmpty(), kind)
    return link != null && openLink(link)
}

public fun storefront(countryCode: String) {
    currentStorefront = countryCode
}

private val push = IosPush()
private var currentStorefront: String? = null

private fun webBilling(): Boolean {
    val allowed = info(NSBundle.mainBundle, WEB_BILLING).orEmpty().split(',').map(String::trim).filter(String::isNotEmpty)
    return currentStorefront in allowed
}

private fun iosGraph(): AppGraph {
    val bundle = NSBundle.mainBundle
    val id = bundle.bundleIdentifier.orEmpty()
    val device = UIDevice.currentDevice
    val origin = info(bundle, BACKEND_ORIGIN)
    val connection =
        origin?.let {
            BackendConnection(
                it,
                info(bundle, LINKS_HOST).orEmpty(),
                Darwin.create(),
                KeychainSecretStore(id),
                IosPasskeys(),
                IosAuthBrowser(),
                IosSharing(),
                IosAttestation(),
                push,
                ::webBilling,
                thirdPartySignIn = false,
            )
        }
    return AppGraph(
        NativeSqliteDriver(AppDatabase.Schema, DATABASE),
        Preferences.at(supportDirectory() + "/" + PREFERENCES),
        AppInfo(id, info(bundle, "CFBundleShortVersionString").orEmpty(), "${device.systemName} ${device.systemVersion}; ${device.model}"),
        connection,
    )
}

private fun info(bundle: NSBundle, key: String): String? = (bundle.objectForInfoDictionaryKey(key) as? String)?.takeIf { it.isNotBlank() }

@OptIn(ExperimentalForeignApi::class)
private fun supportDirectory(): String {
    val files = NSFileManager.defaultManager
    val url: NSURL? = files.URLForDirectory(NSApplicationSupportDirectory, NSUserDomainMask, null, true, null)
    return requireNotNull(url?.path) { "Application Support is unavailable" }
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"
private const val BACKEND_ORIGIN = "BackendOrigin"
private const val LINKS_HOST = "AppLinksHost"
private const val WEB_BILLING = "WebBillingStorefronts"

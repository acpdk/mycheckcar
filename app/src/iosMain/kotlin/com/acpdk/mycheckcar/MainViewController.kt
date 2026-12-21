package com.acpdk.mycheckcar

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.IosSharing
import dev.acpdk.core.storage.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSBundle
import platform.Foundation.NSDate
import platform.Foundation.NSFileManager
import platform.Foundation.NSTimeZone
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask
import platform.Foundation.localTimeZone
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIDevice
import platform.UIKit.UIViewController
import platform.UserNotifications.UNUserNotificationCenter

private val graph: AppGraph by lazy { iosGraph() }

private val taps = NotificationTaps { graph.openLink(it) }

public fun mainViewController(): UIViewController {
    UNUserNotificationCenter.currentNotificationCenter().delegate = taps
    return ComposeUIViewController({ onFocusBehavior = OnFocusBehavior.DoNothing }) { App(graph) }
}

public fun openLink(uri: String): Boolean = graph.openLink(uri)

private fun iosGraph(): AppGraph {
    val bundle = NSBundle.mainBundle
    val id = bundle.bundleIdentifier.orEmpty()
    val device = UIDevice.currentDevice
    return AppGraph(
        NativeSqliteDriver(AppDatabase.Schema, DATABASE),
        Preferences.at(supportDirectory() + "/" + PREFERENCES),
        AppInfo(id, info(bundle, "CFBundleShortVersionString").orEmpty(), "${device.systemName} ${device.systemVersion}; ${device.model}"),
        IosSharing(),
        IosFiles(),
        IosNotifier(),
        ::today,
    )
}

private fun today(): Long {
    val now = NSDate()
    val local = now.timeIntervalSince1970.toLong() + NSTimeZone.localTimeZone.secondsFromGMTForDate(now)
    return local.floorDiv(SECONDS_PER_DAY)
}

private fun info(bundle: NSBundle, key: String): String? = (bundle.objectForInfoDictionaryKey(key) as? String)?.takeIf { it.isNotBlank() }

@OptIn(ExperimentalForeignApi::class)
private fun supportDirectory(): String {
    val files = NSFileManager.defaultManager
    val url: NSURL? = files.URLForDirectory(NSApplicationSupportDirectory, NSUserDomainMask, null, true, null)
    url?.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    return requireNotNull(url?.path) { "Application Support is unavailable" }
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"
private const val SECONDS_PER_DAY = 86_400L

package com.example.app

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.storage.Preferences
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSBundle
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIViewController

public fun mainViewController(): UIViewController = ComposeUIViewController { App(remember { iosGraph() }) }

private fun iosGraph(): AppGraph {
    val bundle = NSBundle.mainBundle
    return AppGraph(
        NativeSqliteDriver(AppDatabase.Schema, DATABASE),
        Preferences.at(supportDirectory() + "/" + PREFERENCES),
        AppInfo(bundle.bundleIdentifier.orEmpty(), bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""),
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun supportDirectory(): String {
    val files = NSFileManager.defaultManager
    val url: NSURL? = files.URLForDirectory(NSApplicationSupportDirectory, NSUserDomainMask, null, true, null)
    return requireNotNull(url?.path) { "Application Support is unavailable" }
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"

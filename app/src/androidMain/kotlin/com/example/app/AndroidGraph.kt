package com.example.app

import android.app.Activity
import android.content.Context
import android.os.Build
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.acpdk.backend.BackendConnection
import dev.acpdk.backend.platform.AndroidAuthBrowser
import dev.acpdk.backend.platform.AndroidPasskeys
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.AndroidSharing
import dev.acpdk.core.storage.KeystoreSecretStore
import dev.acpdk.core.storage.Preferences
import io.ktor.client.engine.okhttp.OkHttp

public fun androidGraph(context: Context, backendOrigin: String?, linksHost: String, activity: () -> Activity?): AppGraph {
    val app = context.applicationContext
    val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
    val connection =
        backendOrigin?.let {
            BackendConnection(
                it,
                linksHost,
                OkHttp.create(),
                KeystoreSecretStore(app),
                AndroidPasskeys(activity),
                AndroidAuthBrowser(activity),
                AndroidSharing(app, activity),
            )
        }
    return AppGraph(
        AndroidSqliteDriver(AppDatabase.Schema, app, DATABASE),
        Preferences.at(app.filesDir.resolve(PREFERENCES).absolutePath),
        AppInfo(app.packageName, version, "Android ${Build.VERSION.RELEASE}; ${Build.MODEL}"),
        connection,
    )
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"

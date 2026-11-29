package com.acpdk.mycheckcar

import android.app.Activity
import android.content.Context
import android.os.Build
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.acpdk.backend.BackendConnection
import dev.acpdk.backend.platform.AndroidAttestation
import dev.acpdk.backend.platform.AndroidAuthBrowser
import dev.acpdk.backend.platform.AndroidPasskeys
import dev.acpdk.backend.push.AndroidPush
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.AndroidSharing
import dev.acpdk.core.storage.KeystoreSecretStore
import dev.acpdk.core.storage.Preferences
import io.ktor.client.engine.okhttp.OkHttp

public fun androidGraph(context: Context, settings: AndroidSettings, activity: () -> Activity?): AppGraph {
    val backendOrigin = settings.backendOrigin.ifBlank { null }
    val linksHost = settings.linksHost
    val cloudProject = settings.project
    val firebase = settings.firebase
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
                cloudProject?.let { AndroidAttestation(app, it) },
                firebase?.let { AndroidPush(app, it, activity) },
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

package com.example.app

import android.content.Context
import android.os.Build
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.storage.KeystoreSecretStore
import dev.acpdk.core.storage.Preferences
import io.ktor.client.engine.okhttp.OkHttp

public fun androidGraph(context: Context, backendOrigin: String?): AppGraph {
    val app = context.applicationContext
    val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
    return AppGraph(
        AndroidSqliteDriver(AppDatabase.Schema, app, DATABASE),
        Preferences.at(app.filesDir.resolve(PREFERENCES).absolutePath),
        AppInfo(app.packageName, version, "Android ${Build.VERSION.RELEASE}; ${Build.MODEL}"),
        backendOrigin?.let { Connection(it, OkHttp.create(), KeystoreSecretStore(app)) },
    )
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"

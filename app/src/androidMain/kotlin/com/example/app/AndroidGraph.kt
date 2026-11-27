package com.example.app

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.acpdk.core.AppInfo
import dev.acpdk.core.storage.Preferences

public fun androidGraph(context: Context): AppGraph {
    val app = context.applicationContext
    val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
    return AppGraph(
        AndroidSqliteDriver(AppDatabase.Schema, app, DATABASE),
        Preferences.at(app.filesDir.resolve(PREFERENCES).absolutePath),
        AppInfo(app.packageName, version),
    )
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"

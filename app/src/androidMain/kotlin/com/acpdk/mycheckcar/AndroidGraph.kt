package com.acpdk.mycheckcar

import android.app.Activity
import android.content.Context
import android.os.Build
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.acpdk.mycheckcar.reminders.Notifier
import dev.acpdk.core.AppInfo
import dev.acpdk.core.platform.AndroidSharing
import dev.acpdk.core.storage.Preferences
import java.time.LocalDate

public fun androidGraph(context: Context, activity: () -> Activity?, notifier: Notifier): AppGraph {
    val app = context.applicationContext
    val version = app.packageManager.getPackageInfo(app.packageName, 0).versionName.orEmpty()
    return AppGraph(
        AndroidSqliteDriver(AppDatabase.Schema, app, DATABASE),
        Preferences.at(app.filesDir.resolve(PREFERENCES).absolutePath),
        AppInfo(app.packageName, version, "Android ${Build.VERSION.RELEASE}; ${Build.MODEL}"),
        AndroidSharing(app, activity),
        AndroidFiles(app, activity),
        notifier,
        ProductConfig.COMMUNITY_URL.takeIf { it.isNotEmpty() }?.let(::AndroidCommunityApi),
    ) { LocalDate.now().toEpochDay() }
}

private const val DATABASE = "app.db"
private const val PREFERENCES = "app.preferences_pb"
